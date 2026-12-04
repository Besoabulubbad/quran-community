"""For one surah: decode its audio, find pauses, and score how many ayah ends fall inside (or within 400 ms of) a pause."""
import sys, json, wave, struct, math, subprocess, urllib.request, os
surah, folder = int(sys.argv[1]), sys.argv[2]
req = urllib.request.Request(
    "https://us-central1-quran-community-380a5.cloudfunctions.net/recitation",
    data=json.dumps({"data": {"surah": surah}}).encode(), headers={"Content-Type": "application/json"})
r = json.load(urllib.request.urlopen(req, timeout=120))["result"]
mp3 = os.path.join(folder, "%03d.mp3" % surah); wav = mp3[:-4] + ".wav"
if not os.path.exists(mp3): urllib.request.urlretrieve(r["audioUrl"], mp3)
subprocess.run(["afconvert", "-f", "WAVE", "-d", "LEI16@8000", "-c", "1", mp3, wav], check=True)
w = wave.open(wav); rate = w.getframerate(); n = w.getnframes()
data = struct.unpack("<%dh" % n, w.readframes(n)); win = rate // 20
energy = [math.sqrt(sum(x * x for x in data[i:i + win]) / win) for i in range(0, n - win, win)]
thr = sorted(energy)[int(len(energy) * 0.98)] * 0.05
quiet = [e < thr for e in energy]
def near_pause(ms, slack=400):
    a, b = max(0, (ms - slack) // 50), min(len(quiet) - 1, (ms + slack) // 50)
    return any(quiet[a:b + 1])
ayahs = r["ayahs"]
ends_ok = sum(near_pause(a["to"]) for a in ayahs[:-1])
dur = n / rate
print("surah %3d: file %.1f s, timings end %.1f s, %d/%d ayah ends on a pause%s" % (
    surah, dur, ayahs[-1]["to"] / 1000, ends_ok, len(ayahs) - 1,
    "" if abs(dur - ayahs[-1]["to"] / 1000) < 3 and ends_ok >= 0.8 * (len(ayahs) - 1) else "   <-- MISMATCH"))
os.remove(wav)
