"""Run one complete test session with an exclusive local Android emulator."""

import errno
import hashlib
import os
from pathlib import Path
import shutil
import socket
import subprocess
import sys
import time


PORTS = (5560, 5562)
SYSTEM_IMAGE = Path("system-images", "android-35", "google_apis", "x86_64")
SNAPSHOT = "golden"
# Raise to discard all saved snapshots, e.g. after changing how they are made.
SNAPSHOT_FORMAT = "1"
KEY_FILE = "sprachgarten-snapshot.key"
# Set in the guest before saving: only a loaded snapshot has it.
MARKER = "debug.sprachgarten.snapshot"
SETTLE = 20


def bind_process_tree():
    """Keep the non-inheritable job handle open for the wrapper's lifetime."""
    import ctypes as c
    from ctypes.wintypes import DWORD, HANDLE

    class BasicLimits(c.Structure):
        _fields_ = [
            ("times", c.c_longlong * 2), ("flags", DWORD),
            ("working_set", c.c_size_t * 2), ("process_count", DWORD),
            ("affinity", c.c_size_t), ("priority", DWORD), ("scheduling", DWORD),
        ]

    class ExtendedLimits(c.Structure):
        _fields_ = [
            ("basic", BasicLimits), ("io", c.c_ulonglong * 6),
            ("memory", c.c_size_t * 4),
        ]

    kernel = c.WinDLL("kernel32", use_last_error=True)
    kernel.CreateJobObjectW.restype = HANDLE
    kernel.SetInformationJobObject.argtypes = [HANDLE, c.c_int, c.c_void_p, DWORD]
    kernel.AssignProcessToJobObject.argtypes = [HANDLE, HANDLE]
    job = kernel.CreateJobObjectW(None, None)
    limits = ExtendedLimits()
    limits.basic.flags = 0x2000  # JOB_OBJECT_LIMIT_KILL_ON_JOB_CLOSE
    # Assign ourselves before spawning anything, so even grandchildren are covered.
    if not (job and kernel.SetInformationJobObject(job, 9, c.byref(limits), c.sizeof(limits))
            and kernel.AssignProcessToJobObject(job, HANDLE(-1))):
        raise c.WinError(c.get_last_error())


def reserve(ports=PORTS, interval=2):
    waiting = False
    while True:
        for port in ports:
            lock = socket.socket()
            if hasattr(socket, "SO_EXCLUSIVEADDRUSE"):
                lock.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
            try:
                lock.bind(("127.0.0.1", 20000 + port))
            except OSError as error:
                lock.close()
                if error.errno not in (errno.EADDRINUSE, 10013, 10048):
                    raise
            else:
                return port, lock
        if not waiting:
            print("Both emulators busy. Waiting...", flush=True)
            waiting = True
        time.sleep(interval)


def adb(*args, timeout=20):
    return subprocess.check_output(["adb", *args], text=True, timeout=timeout).strip()


def tools():
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not sdk:
        sdk = Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"
    binary = shutil.which("emulator") or Path(sdk) / "emulator" / "emulator.exe"
    return Path(binary), Path(sdk) / SYSTEM_IMAGE


def profile(avd):
    home = Path(os.environ["LOCALAPPDATA"]) / "Sprachgarten" / "avd"
    data = home / (avd + ".avd")
    data.mkdir(parents=True, exist_ok=True)
    (home / (avd + ".ini")).write_text(
        f"avd.ini.encoding=UTF-8\npath={data}\ntarget=android-35\n", encoding="utf8")
    (data / "config.ini").write_text(
        f"AvdId={avd}\navd.ini.displayname={avd}\n"
        "abi.type=x86_64\nhw.cpu.arch=x86_64\nhw.cpu.ncore=2\n"
        "hw.device.name=pixel_8\nhw.lcd.width=1080\nhw.lcd.height=2400\n"
        "hw.lcd.density=420\nhw.ramSize=2048\nhw.keyboard=yes\n"
        "hw.gpu.enabled=yes\nhw.gpu.mode=auto\ntag.id=google_apis\n"
        f"image.sysdir.1={SYSTEM_IMAGE.as_posix()}/\n",
        encoding="utf8")
    return home


def snapshot_key(binary, image, config):
    """Identify everything a saved snapshot depends on."""
    parts = [SNAPSHOT_FORMAT, config.read_text(encoding="utf8")]
    for path in (binary, image / "source.properties", image / "system.img"):
        stat = path.stat()
        parts.append(f"{path.name}:{stat.st_size}:{stat.st_mtime_ns}")
    return hashlib.sha256("\n".join(parts).encode()).hexdigest()


def has_snapshot(data, key):
    stamp = data / KEY_FILE
    return (stamp.is_file() and stamp.read_text(encoding="utf8") == key
            and (data / "snapshots" / SNAPSHOT / "snapshot.pb").is_file())


def stop_stale(serial, avd):
    if any(line.startswith(serial + "\t") for line in adb("devices").splitlines()):
        if adb("-s", serial, "emu", "avd", "name").splitlines()[0] != avd:
            raise RuntimeError(f"Foreign device on {serial}")
        # A previous owner may have been forcibly stopped.
        adb("-s", serial, "emu", "kill")
        for _ in range(30):
            time.sleep(1)
            if serial not in adb("devices"):
                break
        else:
            raise TimeoutError(serial)


def launch(binary, home, avd, port, options):
    return subprocess.Popen(
        [binary, "-avd", avd, "-port", str(port), *options,
         "-no-window", "-no-audio", "-no-boot-anim"],
        env=dict(os.environ, ANDROID_AVD_HOME=str(home)),
        stdin=subprocess.DEVNULL, stdout=sys.stderr,
    )


def wait_ready(process, serial, avd):
    deadline = time.monotonic() + 600
    while process.poll() is None:
        if time.monotonic() >= deadline:
            raise TimeoutError(serial)
        if f"{serial}\tdevice" in adb("devices").splitlines():
            if adb("-s", serial, "emu", "avd", "name").splitlines()[0] != avd:
                raise RuntimeError(f"Unexpected AVD on {serial}")
            if adb("-s", serial, "shell", "getprop", "sys.boot_completed") == "1":
                return
        time.sleep(1)
    raise RuntimeError(f"Emulator exited with {process.returncode}")


def shutdown(process, serial, avd):
    if process.poll() is None:
        try:
            if adb("-s", serial, "emu", "avd", "name").splitlines()[0] == avd:
                adb("-s", serial, "emu", "kill")
            process.wait(timeout=60)
        except (subprocess.SubprocessError, IndexError):
            process.terminate()
            process.wait(timeout=20)


def create_snapshot(binary, home, avd, port, serial, key):
    """Cold boot once with a writable profile and save the clean state."""
    data = home / (avd + ".avd")
    (data / KEY_FILE).unlink(missing_ok=True)
    print(f"Creating snapshot for {serial} (one-time cold boot)", flush=True)
    process = launch(binary, home, avd, port,
                     ["-wipe-data", "-no-snapshot-load", "-no-snapshot-save"])
    try:
        wait_ready(process, serial, avd)
        # Let post-boot work calm down, so every session starts from a quiet system.
        time.sleep(SETTLE)
        adb("-s", serial, "shell", "setprop", MARKER, key[:16])
        result = adb("-s", serial, "emu", "avd", "snapshot", "save", SNAPSHOT, timeout=300)
        if result.splitlines()[-1:] != ["OK"]:
            raise RuntimeError(f"Snapshot save failed on {serial}: {result}")
    finally:
        shutdown(process, serial, avd)
    (data / KEY_FILE).write_text(key, encoding="utf8")


def sync_clock(serial):
    """A loaded snapshot starts with the clock of the moment it was saved."""
    stamp = time.strftime("%m%d%H%M%Y.%S", time.gmtime())
    try:
        adb("-s", serial, "shell", f"su 0 date -u {stamp}")
    except subprocess.SubprocessError:
        print(f"Warning: could not set the clock on {serial}", flush=True)


def run(command):
    port, lock = reserve()
    with lock:
        serial = f"emulator-{port}"
        avd = f"Sprachgarten_35_{port}"
        stop_stale(serial, avd)
        binary, image = tools()
        home = profile(avd)
        data = home / (avd + ".avd")
        key = snapshot_key(binary, image, data / "config.ini")
        snapshot = has_snapshot(data, key)
        if not snapshot:
            try:
                create_snapshot(binary, home, avd, port, serial, key)
                snapshot = True
            except (OSError, RuntimeError, subprocess.SubprocessError) as error:
                print(f"Snapshot creation failed on {serial} ({error}), cold boot", flush=True)
        print(f"Starting {serial}", flush=True)
        options = ["-snapshot", SNAPSHOT, "-no-snapshot-save"] if snapshot else ["-no-snapshot"]
        process = launch(binary, home, avd, port, ["-read-only", *options])
        try:
            wait_ready(process, serial, avd)
            if snapshot and adb("-s", serial, "shell", "getprop", MARKER) != key[:16]:
                # The emulator fell back to a cold boot; rebuild next time.
                print(f"Snapshot not loaded on {serial}, will be recreated", flush=True)
                (data / KEY_FILE).unlink(missing_ok=True)
            sync_clock(serial)
            print(f"Ready: {serial}", flush=True)
            return subprocess.call(command, env=dict(os.environ, ANDROID_SERIAL=serial))
        finally:
            shutdown(process, serial, avd)


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit("Usage: python tools/emulator/pool.py COMMAND [ARG ...]")
    # The shared adb server must outlive this job.
    adb("start-server")
    bind_process_tree()
    sys.exit(run(sys.argv[1:]))
