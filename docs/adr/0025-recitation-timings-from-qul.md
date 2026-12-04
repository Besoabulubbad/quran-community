# 0025 — علي جابر's ayah timings from QUL, not Quran Foundation

- **Status:** accepted
- **Date:** 2026-12-04
- **Deciders:** Mohammad Abu Lubad ("Keep علي جابر via QUL timings"), Claude
- **Tags:** audio, data, licensing
- **Amends:** [0007](0007-recitation-audio-quran-foundation.md) (where the timings come from; the audio still comes through Quran Foundation's API)

## Context

Quran Foundation's production timings for علي جابر don't match the audio files its own API returns. Only 2 of 9 sampled surahs matched; in الفاتحة the timings end at 44 s while the file lasts 63 s. Listening was therefore wrong in most surahs: the lit ayah drifted, «استمع» stopped early, and next and previous landed mid-ayah.

QUL's «Abdullah Ali Jabir (2)» timings are for the same files, and checked against the audio of all 114 surahs they are aligned. The method and results are in `docs/research/recitation-timings.md`.

## Decision

- **Timings:** the `recitation` function serves QUL's ayah timings (`firebase/functions/src/timings/ali-jaber.json`, built from QUL's download by `scripts/import-qul-timings.ts`), **only when QUL's file URL equals the one Quran Foundation returns**. Otherwise it keeps Quran Foundation's.
- **Audio:** it still comes from Quran Foundation's API, as ADR 0007 requires.
- **Words:** none are given, so the reader follows the ayah, not the word.
- **Licence:** QUL lists it as "not yet confirmed". `THIRD_PARTY.md` records it, and the owner asks QUL to confirm we may use the timings in this free, open-source app. If QUL says no, the fallback is whole-surah playback without the highlight.

## Consequences

- Good: the lit ayah, «استمع», next and previous match what is recited (tested live in the app on الفاتحة).
- Neutral: about 110 KB of timings in the function; a corrected QUL release is applied with the import script and a redeploy.
- Bad: no playing-word marking for this reciter.
