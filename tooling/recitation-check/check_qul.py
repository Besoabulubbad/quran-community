"""Check QUL's علي جابر timings against the audio, surah by surah: each ayah boundary must fall on a pause."""
import sys, json, wave, struct, math, subprocess, urllib.request, os
surah, folder, qul = int(sys.argv[1]), sys.argv[2], sys.argv[3]
surahs = json.load(open(os.path.join(qul, "surah.json")))
segs = json.load(open(os.path.join(qul, "segments.json")))
url = surahs[str(surah)]["audio_url"]
ayahs = [segs["%d:%d" % (surah, a)] for a in range(1, 300) if "%d:%d" % (surah, a) in segs]
mp3 = os.path.join(folder, "q%03d.mp3" % surah); wav = mp3[:-4] + ".wav"
urllib.request.urlretrieve(url, mp3)
subprocess.run(["afconvert", "-f", "WAVE", "-d", "LEI16@1000", "-c", "1", mp3, wav], check=True, capture_output=True)
w = wave.open(wav); rate = w.getframerate(); n = w.getnframes()
data = struct.unpack("<%dh" % n, w.readframes(n)); win = rate // 20
energy = [math.sqrt(sum(x * x for x in data[i:i + win]) / win) for i in range(0, n - win, win)]
thr = sorted(energy)[int(len(energy) * 0.98)] * 0.05
quiet = [e < thr for e in energy]
def near_pause(ms, slack=500):
    a, b = max(0, (ms - slack) // 50), min(len(quiet) - 1, (ms + slack) // 50)
    return any(quiet[a:b + 1])
bounds = [a["timestamp_to"] for a in ayahs[:-1]]
# Long pauses (>= 700 ms) inside the recited span: each should sit at an ayah boundary if the timings are aligned.
pauses = []; start = None
for i, q in enumerate(quiet + [False]):
    if q and start is None: start = i
    elif not q and start is not None:
        if (i - start) * 50 >= 700: pauses.append(((start * 50) + (i * 50)) // 2)
        start = None
first, last = ayahs[0]["timestamp_from"], ayahs[-1]["timestamp_to"]
inner = [m for m in pauses if first + 500 < m < last - 500]
at_bound = sum(1 for m in inner if any(abs(m - b) <= 900 for b in bounds))
ok = sum(near_pause(b) for b in bounds)
dur = n / rate; end = ayahs[-1]["timestamp_to"] / 1000
precision = at_bound / len(inner) if inner else 1.0
good = dur - end > -1 and dur - end < 15 and precision >= 0.85
print("%3d %s file %7.1fs end %7.1fs | %3d/%3d boundaries on a pause | long pauses at a boundary %3d/%3d" % (surah, "OK " if good else "BAD", dur, end, ok, len(bounds), at_bound, len(inner)), flush=True)
os.remove(mp3); os.remove(wav)
