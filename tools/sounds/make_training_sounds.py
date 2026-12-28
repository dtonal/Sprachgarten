"""Synthesizes the five training cues (SG-108) from plain sine partials.

No samples or third-party material are involved: every sound is computed here, so the
output can be published with the app. The result is deterministic, running the script
again reproduces the files byte for byte.

    python tools/sounds/make_training_sounds.py            # writes app/src/main/assets/training/
    python tools/sounds/make_training_sounds.py --out DIR  # writes elsewhere, e.g. to listen first
"""

import argparse
import math
import struct
import wave
from pathlib import Path

RATE = 44100
PEAK = 0.8  # about -2 dBFS; TrainingSounds plays at 35 % volume on top

# Inharmonic partials (ratio, gain, decay factor) give a small glass bell.
BELL = [(1.0, 1.0, 1.0), (2.0, 0.45, 1.6), (2.76, 0.25, 2.3), (5.4, 0.08, 3.5)]
# Nearly pure tone with a soft octave, for the neutral and the low cue.
SOFT = [(1.0, 1.0, 1.0), (2.0, 0.18, 1.4), (3.0, 0.06, 2.0)]


def note(name: str) -> float:
    """Frequency of a note such as 'C5' or 'F#4' (A4 = 440 Hz)."""
    steps = {"C": -9, "D": -7, "E": -5, "F": -4, "G": -2, "A": 0, "B": 2}
    pitch, octave = name[:-1], int(name[-1])
    semitones = steps[pitch[0]] + (1 if pitch.endswith("#") else 0) + 12 * (octave - 4)
    return 440.0 * 2 ** (semitones / 12)


def tone(
    buffer: list[float],
    start: float,
    freq: float,
    length: float,
    gain: float,
    partials,
    decay: float,
    attack: float = 0.004,
    glide: float = 1.0,
) -> None:
    """Mixes one note into [buffer]; [glide] is the frequency factor reached at the end."""
    first = int(start * RATE)
    count = int(length * RATE)
    phases = [0.0] * len(partials)
    for i in range(count):
        t = i / RATE
        index = first + i
        if index >= len(buffer):
            break
        current = freq * glide ** (t / length)
        envelope = min(1.0, t / attack)
        release = min(1.0, (length - t) / 0.03)  # always end on silence, no click
        value = 0.0
        for k, (ratio, weight, speed) in enumerate(partials):
            phases[k] += 2 * math.pi * current * ratio / RATE
            value += weight * math.exp(-t * decay * speed) * math.sin(phases[k])
        buffer[index] += gain * envelope * release * value


def silence(seconds: float) -> list[float]:
    return [0.0] * int(seconds * RATE)


def sprout() -> list[float]:
    """Correct answer: bright rising bell, two quick notes."""
    out = silence(0.55)
    tone(out, 0.00, note("E6"), 0.30, 0.7, BELL, 9.0)
    tone(out, 0.07, note("B6"), 0.48, 0.8, BELL, 7.0)
    return out


def glow() -> list[float]:
    """Near miss: soft neutral tone, slow attack, no direction."""
    out = silence(0.45)
    tone(out, 0.00, note("A5"), 0.45, 0.8, SOFT, 6.0, attack=0.05)
    return out


def shake() -> list[float]:
    """Wrong answer: soft low tone sinking a little."""
    out = silence(0.42)
    tone(out, 0.00, note("A3"), 0.42, 0.9, SOFT, 5.5, attack=0.02, glide=0.94)
    return out


def bloom() -> list[float]:
    """Fifth correct answer in a row: rolled C major triad that rings together."""
    out = silence(0.95)
    for i, name in enumerate(["C6", "E6", "G6", "C7"]):
        start = i * 0.06
        tone(out, start, note(name), 0.95 - start, 0.55, BELL, 3.2)
    return out


def finish() -> list[float]:
    """Regular end of a session: short own melody ending on a chord."""
    out = silence(1.35)
    melody = [("G5", 0.00), ("C6", 0.13), ("E6", 0.26), ("D6", 0.39)]
    for name, start in melody:
        tone(out, start, note(name), 0.28, 0.55, BELL, 8.0)
    for name in ["C6", "E6", "G6"]:
        tone(out, 0.55, note(name), 0.80, 0.45, BELL, 2.8)
    return out


CUES = {"sprout": sprout, "glow": glow, "shake": shake, "bloom": bloom, "finish": finish}


def write(path: Path, samples: list[float]) -> None:
    loudest = max(abs(s) for s in samples)
    scale = PEAK / loudest * 32767
    frames = b"".join(struct.pack("<h", round(s * scale)) for s in samples)
    with wave.open(str(path), "wb") as file:
        file.setnchannels(1)
        file.setsampwidth(2)
        file.setframerate(RATE)
        file.writeframes(frames)


def main() -> None:
    default = Path(__file__).resolve().parents[2] / "app" / "src" / "main" / "assets" / "training"
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--out", type=Path, default=default)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    for name, build in CUES.items():
        target = args.out / f"{name}.wav"
        write(target, build())
        print(f"{target.name}: {target.stat().st_size // 1024} KiB")


if __name__ == "__main__":
    main()
