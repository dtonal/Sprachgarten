import os
import subprocess
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

import pool


class PoolTest(unittest.TestCase):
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

    @patch.dict(os.environ, ANDROID_HOME="test-sdk")
    def test_foreign_device_is_never_stopped(self):
        with patch.object(pool, "adb", side_effect=["emulator-5560\tdevice", "Other"]) as adb:
            with self.assertRaises(RuntimeError):
                pool.start(5560, "emulator-5560", "Sprachgarten_35_5560")
            self.assertEqual(adb.call_count, 2)

    def test_failed_command_releases_slot_and_stops_device(self):
        with patch.object(pool, "reserve") as reserve, patch.object(pool, "start") as start, \
                patch.object(pool, "adb") as adb, patch.object(subprocess, "call") as call:
            lock = reserve.return_value
            reserve.return_value = (5562, lock)
            start.return_value.poll.return_value = None
            name = "Sprachgarten_35_5562"
            adb.side_effect = ["emulator-5562\tdevice", name, "1", name, "OK"]
            call.return_value = 7
            self.assertEqual(pool.run(["check"]), 7)
            self.assertEqual(call.call_args.kwargs["env"]["ANDROID_SERIAL"], "emulator-5562")
            adb.assert_called_with("-s", "emulator-5562", "emu", "kill")
            lock.__exit__.assert_called_once()


if __name__ == "__main__":
    unittest.main()
