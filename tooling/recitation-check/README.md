# Recitation timing checks

They check that a recitation's ayah timings match its audio. A misaligned set lights the wrong ayah, cuts «استمع» short and makes next and previous land mid-ayah, however exactly the player follows it.

macOS only: they decode with `afconvert`. Python standard library only.

| Script | What it checks |
|---|---|
| `check_function.py SURAH FOLDER` | The live `recitation` function's answer: does each ayah end fall on a pause in the audio, and does the last end match the file's length? |
| `check_qul.py SURAH FOLDER QUL_DIR` | QUL's download (`surah.json`, `segments.json`). The same checks, plus whether the long pauses sit at ayah boundaries. |
| `pause_distance.py SURAH FOLDER QUL_DIR` | How far each long pause is from the nearest boundary. Aligned timings put pauses on a boundary, or seconds away for a وقف inside a long ayah; misaligned ones are off by a few hundred ms. |

The results that chose QUL's timings: [docs/research/recitation-timings.md](../../docs/research/recitation-timings.md).
