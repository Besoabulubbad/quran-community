# علي جابر's recitation timings (2026-12-04)

## Problem

The owner found that listening misbehaved: the lit ayah drifted from the audio, «استمع» stopped early, and next and previous landed mid-ayah.

Quran Foundation's production timings for علي جابر (chapter reciter 158) **do not match the files the same API returns** (`download.quranicaudio.com/quran/ali_jaber/NNN.mp3`). The two disagree on length:

| Surah | File | Quran Foundation's timings end at |
|---|---|---|
| الفاتحة | 63.0 s | 44.4 s |
| يس | 773.8 s | 789.0 s |

The ayah ends don't fall on the audio's pauses either:

| Surah | Ayah ends on a pause |
|---|---|
| الفاتحة | 2 of 6 |
| يس | 29 of 82 |
| الملك | 14 of 29 |
| النبأ | 17 of 39 |
| الناس | 2 of 5 |

Of 9 surahs sampled, only 2 matched. The timings evidently belong to another recording, which is presumably why quran.com marks this reciter «تجريبي».

## QUL's timings

QUL's «Abdullah Ali Jabir (2)» (resource 404, downloaded by the owner) points to the same file URLs. Its ayah timings are contiguous, with no word segments.

Checked against the audio of all 114 surahs (`tooling/recitation-check`):

- **64 surahs pass outright:** the ayah ends fall on pauses and the length matches the file.
- **The long surahs** that failed the length test (5, 10, 17, 18, 35, 40, 46, 48 and 54) have every boundary, or all but one or two, on a pause. Their audio simply runs 3–5 s past the last ayah.
- **The short surahs (juz عمّ)** often have no pause between ayahs, because the reciter joins them (وصل). There, the long pauses were checked instead, and they sit at ayah boundaries (82: 6 of 6, 86: 5 of 5, 91: 8 of 8).
- **The few ambiguous surahs** were checked pause by pause. In 101 and 104, every pause holds an ayah end. In 7, 53, 73, 74, 85 and 90, the long pauses without a boundary are 3–50 s from one: وقف inside long ayahs, not misalignment.

After the function switched to QUL's timings, the live answers line up with the audio:

| Surah | Ayah ends on a pause |
|---|---|
| الفاتحة | 6 of 6 |
| الملك | 29 of 29 |
| الإخلاص | 3 of 3 |
| الناس | 5 of 5 |
| يس | 75 of 82 |

## Live test in the app (emulator, الفاتحة)

- The lit ayah was sampled 18 times through the surah, against the engine's position: **0 wrong**.
- «استمع» on 1:4 starts at 26,640 ms (the timing says 26,630) and stops by itself at 31,301 ms, the ayah's end. Playing again repeats it.
- «من هنا» on 1:2 starts at 13,416 ms (13,407).
- Next lands on 1:3 at 21,528 ms (21,520) and on 1:4 at 26,640 ms. Previous lands back on 1:3.
- Stop works, and so does playing again after a stop.

## Consequences

- **The function serves QUL's timings** in place of Quran Foundation's, only when QUL's file is the same file returned (ADR 0025).
- **Only the playing ayah is followed.** QUL gives no word timings for this recording, and Quran Foundation's do not match it.
