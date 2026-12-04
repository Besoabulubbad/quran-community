/**
 * Builds src/timings/ali-jaber.json from QUL's "Abdullah Ali Jabir (2)" recitation (qul.tarteel.ai, resource 404):
 * per surah, its audio file and each ayah's [from, to] in ms. QUL's timings match the files Quran Foundation serves
 * (checked against the audio, docs/research/recitation-timings.md); Quran Foundation's own timings for this reciter do
 * not. Run with the folder QUL's download unpacked to:
 *
 *   node --experimental-strip-types scripts/import-qul-timings.ts ~/Downloads/surah-recitation-abdullah-ali-jabir
 */
import { readFileSync, writeFileSync } from "node:fs";
import { join } from "node:path";

const folder = process.argv[2];
if (!folder) throw new Error("Give the folder of QUL's download (surah.json, segments.json).");
const surahs = JSON.parse(readFileSync(join(folder, "surah.json"), "utf8")) as Record<string, { audio_url: string }>;
const segments = JSON.parse(readFileSync(join(folder, "segments.json"), "utf8")) as Record<
  string,
  { timestamp_from: number; timestamp_to: number }
>;

const out: Record<string, { audioUrl: string; ayahs: [number, number][] }> = {};
for (let surah = 1; surah <= 114; surah++) {
  const ayahs: [number, number][] = [];
  for (let ayah = 1; segments[`${surah}:${ayah}`] !== undefined; ayah++) {
    const t = segments[`${surah}:${ayah}`];
    ayahs.push([t.timestamp_from, t.timestamp_to]);
  }
  out[surah] = { audioUrl: surahs[surah].audio_url, ayahs };
}
const total = Object.values(out).reduce((n, s) => n + s.ayahs.length, 0);
if (total !== 6236) throw new Error(`expected 6236 ayahs, got ${total}`);
writeFileSync(new URL("../src/timings/ali-jaber.json", import.meta.url), JSON.stringify(out));
console.log(`wrote ${total} ayahs for 114 surahs`);
