import os
import subprocess
import sys
import tempfile
import time
import unittest
from pathlib import Path
from unittest.mock import call, patch

import pool


class PoolTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.binary = self.root / "emulator.exe"
        self.image = self.root / "image"
        self.image.mkdir()
        for path in (self.binary, self.image / "source.properties", self.image / "system.img"):
            path.write_text("v1")
        self.config = self.root / "config.ini"
        self.config.write_text("hw.ramSize=2048")

    @unittest.skipUnless(sys.platform == "win32", "Windows job objects")
    def test_killing_owner_stops_active_child(self):
        child = "import time; print('active', flush=True); time.sleep(20)"
        owner = (
            "import pool, subprocess, sys; pool.bind_process_tree(); "
            "port, lock = pool.reserve((15833,)); "
            f"subprocess.call([sys.executable, '-c', {child!r}])"
        )
        with subprocess.Popen(
            [sys.executable, "-B", "-c", owner], cwd=Path(__file__).parent,
            stdout=subprocess.PIPE, text=True,
        ) as process:
            try:
                self.assertEqual(process.stdout.readline().strip(), "active")
            finally:
                process.kill()
            # The child holds the pipe open until its exit.
            process.communicate(timeout=5)

    def test_wait_and_recover_after_process_exit(self):
        # Separate processes, private test ports, no SDK required.
        code = (
            "import pool; port, lock = pool.reserve((15831,15832), .05); "
            "print(port, flush=True); input()"
        )
        def launch():
            child = subprocess.Popen(
                [sys.executable, "-B", "-c", code], cwd=Path(__file__).parent,
                stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True)
            self.addCleanup(child.communicate)
            self.addCleanup(child.kill)
            return child

        first = launch()
        self.assertEqual(first.stdout.readline().strip(), "15831")
        second = launch()
        self.assertEqual(second.stdout.readline().strip(), "15832")
        third = launch()
        self.assertIn("Waiting", third.stdout.readline())
        second.kill()
        second.wait(timeout=5)
        output, _ = third.communicate("\n", timeout=10)
        self.assertEqual(output.strip(), "15832")

    def test_foreign_device_is_never_stopped(self):
        with patch.object(pool, "adb", side_effect=["emulator-5560\tdevice", "Other"]) as adb:
            with self.assertRaises(RuntimeError):
                pool.stop_stale("emulator-5560", "Sprachgarten_35_5560")
            self.assertEqual(adb.call_count, 2)

    def test_snapshot_key_follows_profile_emulator_and_image(self):
        key = pool.snapshot_key(self.binary, self.image, self.config)
        self.assertEqual(key, pool.snapshot_key(self.binary, self.image, self.config))
        for path in (self.config, self.binary, self.image / "system.img"):
            path.write_text("v22")
            changed = pool.snapshot_key(self.binary, self.image, self.config)
            self.assertNotEqual(changed, key)
            key = changed

    def test_snapshot_needs_matching_key_and_saved_state(self):
        self.assertFalse(pool.has_snapshot(self.root, "k"))
        (self.root / pool.KEY_FILE).write_text("k")
        self.assertFalse(pool.has_snapshot(self.root, "k"))
        saved = self.root / "snapshots" / pool.SNAPSHOT
        saved.mkdir(parents=True)
        (saved / "snapshot.pb").write_text("")
        self.assertTrue(pool.has_snapshot(self.root, "k"))
        self.assertFalse(pool.has_snapshot(self.root, "other"))

    def test_clock_is_set_to_host_utc(self):
        with patch.object(pool, "adb") as adb, patch.object(pool.time, "gmtime",
                return_value=time.struct_time((2026, 12, 29, 9, 5, 7, 1, 363, 0))):
            pool.sync_clock("emulator-5560")
        adb.assert_called_once_with("-s", "emulator-5560", "shell", "su 0 date -u 122909052026.07")

    def run_session(self, has_snapshot, loaded=True, create_error=None):
        name = "Sprachgarten_35_5562"
        data = self.root / (name + ".avd")
        data.mkdir()
        (data / pool.KEY_FILE).write_text("old")
        with patch.object(pool, "reserve") as reserve, \
                patch.object(pool, "stop_stale"), \
                patch.object(pool, "tools", return_value=(self.binary, self.image)), \
                patch.object(pool, "profile", return_value=self.root), \
                patch.object(pool, "snapshot_key", return_value="key"), \
                patch.object(pool, "has_snapshot", return_value=has_snapshot), \
                patch.object(pool, "create_snapshot", side_effect=create_error) as create, \
                patch.object(pool, "launch") as launch, \
                patch.object(pool, "wait_ready") as ready, \
                patch.object(pool, "sync_clock") as clock, \
                patch.object(pool, "adb") as adb, \
                patch.object(subprocess, "call", return_value=7) as command:
            lock = reserve.return_value
            reserve.return_value = (5562, lock)
            process = launch.return_value
            process.poll.return_value = None
            adb.side_effect = ([] if create_error else ["key" if loaded else ""]) + [name, "OK"]
            self.assertEqual(pool.run(["check"]), 7)
            options = launch.call_args.args[4]
            self.assertIn("-read-only", options)
            if create_error:
                self.assertIn("-no-snapshot", options)
            else:
                self.assertIn(pool.SNAPSHOT, options)
                adb.assert_any_call("-s", "emulator-5562", "shell", "getprop", pool.MARKER)
            ready.assert_called_once_with(process, "emulator-5562", name)
            clock.assert_called_once_with("emulator-5562")
            self.assertEqual(command.call_args.kwargs["env"]["ANDROID_SERIAL"], "emulator-5562")
            adb.assert_called_with("-s", "emulator-5562", "emu", "kill")
            lock.__exit__.assert_called_once()
            return create, data

    def test_session_starts_from_existing_snapshot_and_stops_device(self):
        create, data = self.run_session(has_snapshot=True)
        create.assert_not_called()
        self.assertTrue((data / pool.KEY_FILE).exists())

    def test_missing_snapshot_is_created_first(self):
        create, _ = self.run_session(has_snapshot=False)
        create.assert_called_once_with(
            self.binary, self.root, "Sprachgarten_35_5562", 5562, "emulator-5562", "key")

    def test_failed_load_keeps_session_and_forces_rebuild(self):
        _, data = self.run_session(has_snapshot=True, loaded=False)
        self.assertFalse((data / pool.KEY_FILE).exists())

    def test_failed_creation_falls_back_to_cold_boot(self):
        create, _ = self.run_session(has_snapshot=False, create_error=RuntimeError("full disk"))
        create.assert_called_once()

    def test_create_snapshot_saves_and_writes_key_last(self):
        name = "Sprachgarten_35_5560"
        data = self.root / (name + ".avd")
        data.mkdir()
        (data / pool.KEY_FILE).write_text("old")
        with patch.object(pool, "launch") as launch, patch.object(pool, "wait_ready"), \
                patch.object(pool, "SETTLE", 0), patch.object(pool, "shutdown") as shutdown, \
                patch.object(pool, "adb", return_value="OK") as adb:
            pool.create_snapshot(self.binary, self.root, name, 5560, "emulator-5560", "new")
        self.assertNotIn("-read-only", launch.call_args.args[4])
        self.assertIn("-wipe-data", launch.call_args.args[4])
        self.assertEqual(adb.call_args_list, [
            call("-s", "emulator-5560", "shell", "setprop", pool.MARKER, "new"),
            call("-s", "emulator-5560", "emu", "avd", "snapshot", "save", pool.SNAPSHOT,
                 timeout=300),
        ])
        shutdown.assert_called_once()
        self.assertEqual((data / pool.KEY_FILE).read_text(), "new")

    def test_failed_save_leaves_no_key(self):
        name = "Sprachgarten_35_5560"
        data = self.root / (name + ".avd")
        data.mkdir()
        (data / pool.KEY_FILE).write_text("old")
        with patch.object(pool, "launch"), patch.object(pool, "wait_ready"), \
                patch.object(pool, "SETTLE", 0), patch.object(pool, "shutdown") as shutdown, \
                patch.object(pool, "adb", return_value="KO: no space"):
            with self.assertRaises(RuntimeError):
                pool.create_snapshot(self.binary, self.root, name, 5560, "emulator-5560", "new")
        shutdown.assert_called_once()
        self.assertFalse((data / pool.KEY_FILE).exists())

if __name__ == "__main__":
    unittest.main()
