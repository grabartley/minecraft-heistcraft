import math
import os
import struct
import sys
import wave

import soundfile

RATE = 44100
LENGTH = 1.7
HORN = 1.35


def pitch(seconds):
    rise = min(seconds / 0.22, 1.0)
    fall = max((seconds - 1.05) / 0.3, 0.0)
    return 196.0 + 196.0 * rise - 60.0 * fall


def main(target):
    samples = []
    phase = low = 0.0
    for index in range(int(RATE * LENGTH)):
        seconds = index / RATE
        phase = (phase + pitch(seconds) / RATE) % 1.0
        saw = 2.0 * phase - 1.0
        fifth = 2.0 * ((phase * 1.5) % 1.0) - 1.0
        raw = math.tanh(2.6 * (saw + 0.45 * fifth))
        low += 0.16 * (raw - low)
        attack = min(seconds / 0.02, 1.0)
        release = max(0.0, min((HORN - seconds) / 0.08, 1.0))
        samples.append(low * attack * release * 0.8)
    with wave.open(target + ".wav", "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(RATE)
        out.writeframes(b"".join(struct.pack("<h", int(s * 32767)) for s in samples))
    data, rate = soundfile.read(target + ".wav")
    soundfile.write(target, data, rate, format="OGG", subtype="VORBIS")
    os.remove(target + ".wav")


main(sys.argv[1])
