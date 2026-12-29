"""Run one complete test session with an exclusive local Android emulator."""

import errno
import os
from pathlib import Path
import shutil
import socket
import subprocess
import sys
import time


PORTS = (5560, 5562)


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


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=20).strip()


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
        "image.sysdir.1=system-images/android-35/google_apis/x86_64/\n",
        encoding="utf8")
    return home


def start(port, serial, avd):
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not sdk:
        sdk = Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"
    binary = shutil.which("emulator") or Path(sdk) / "emulator" / "emulator.exe"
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
    return subprocess.Popen(
        [binary, "-avd", avd, "-port", str(port), "-read-only",
         "-no-snapshot", "-no-window", "-no-audio", "-no-boot-anim"],
        env=dict(os.environ, ANDROID_AVD_HOME=str(profile(avd))),
        stdin=subprocess.DEVNULL, stdout=sys.stderr,
    )


def run(command):
    port, lock = reserve()
    with lock:
        serial = f"emulator-{port}"
        print(f"Starting {serial}", flush=True)
        avd = f"Sprachgarten_35_{port}"
        process = start(port, serial, avd)
        try:
            deadline = time.monotonic() + 600
            while process.poll() is None:
                if time.monotonic() >= deadline:
                    raise TimeoutError(serial)
                if f"{serial}\tdevice" in adb("devices").splitlines():
                    if adb("-s", serial, "emu", "avd", "name").splitlines()[0] != avd:
                        raise RuntimeError(f"Unexpected AVD on {serial}")
                    if adb("-s", serial, "shell", "getprop", "sys.boot_completed") == "1":
                        print(f"Ready: {serial}", flush=True)
                        return subprocess.call(command, env=dict(os.environ, ANDROID_SERIAL=serial))
                time.sleep(2)
            raise RuntimeError(f"Emulator exited with {process.returncode}")
        finally:
            if process.poll() is None:
                try:
                    if adb("-s", serial, "emu", "avd", "name").splitlines()[0] == avd:
                        adb("-s", serial, "emu", "kill")
                    process.wait(timeout=20)
                except (subprocess.SubprocessError, IndexError):
                    process.terminate()
                    process.wait(timeout=20)


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit("Usage: python tools/emulator/pool.py COMMAND [ARG ...]")
    sys.exit(run(sys.argv[1:]))
