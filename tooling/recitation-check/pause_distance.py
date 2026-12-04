import sys, json, wave, struct, math, subprocess, urllib.request, os
surah, folder, qul = int(sys.argv[1]), sys.argv[2], sys.argv[3]
segs = json.load(open(os.path.join(qul, "segments.json")))
ayahs = [segs["%d:%d" % (surah, a)] for a in range(1, 300) if "%d:%d" % (surah, a) in segs]
bounds = [a["timestamp_to"] for a in ayahs[:-1]]
mp3 = os.path.join(folder, "d%03d.mp3" % surah); wav = mp3[:-4] + ".wav"
urllib.request.urlretrieve("https://download.quranicaudio.com/quran/ali_jaber//%03d.mp3" % surah, mp3)
subprocess.run(["afconvert", "-f", "WAVE", "-d", "LEI16@1000", "-c", "1", mp3, wav], check=True, capture_output=True)
w = wave.open(wav); n = w.getnframes(); rate = w.getframerate()
data = struct.unpack("<%dh" % n, w.readframes(n)); win = rate // 20
energy = [math.sqrt(sum(x * x for x in data[i:i + win]) / win) for i in range(0, n - win, win)]
thr = sorted(energy)[int(len(energy) * 0.98)] * 0.05
pauses = []; start = None
for i, q in enumerate([e < thr for e in energy] + [False]):
    if q and start is None: start = i
    elif not q and start is not None:
        if (i - start) * 50 >= 700: pauses.append((start * 50, i * 50))
        start = None
first, last = ayahs[0]["timestamp_from"], ayahs[-1]["timestamp_to"]
dist = []
for a, b in pauses:
    if a < first + 300 or b > last - 300: continue
    d = min((0 if a <= x <= b else min(abs(x - a), abs(x - b))) for x in bounds)
    dist.append(d)
inside = sum(1 for d in dist if d == 0)
far = sorted(d for d in dist if d > 0)
print("%3d: %d long pauses; %d contain a boundary; others are %s ms from one" % (surah, len(dist), inside, far), flush=True)
os.remove(mp3); os.remove(wav)
