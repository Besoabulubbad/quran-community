/**
 * Spike B (docs/plan.md): run once on the owner's machine with the Quran Foundation credentials. It prints whether
 * علي جابر's surah files for 1 and 2 (prelive) come with per-word `segments`. Nothing is written; the secret stays in
 * this shell. Run from firebase/functions:
 *
 *   read -s QF_CLIENT_ID; read -s QF_CLIENT_SECRET; export QF_CLIENT_ID QF_CLIENT_SECRET
 *   node --experimental-strip-types scripts/spike-b.ts
 */
import { ALI_JABER, PRELIVE, TokenCache, chapterRecitation } from "../src/recitation.ts";

const id = process.env.QF_CLIENT_ID;
const secret = process.env.QF_CLIENT_SECRET;
if (!id || !secret) {
  console.error("Set QF_CLIENT_ID and QF_CLIENT_SECRET first (read -s, see the top of this file).");
  process.exit(1);
}

for (const scope of ["content", "content.audio.read"]) {
  const tokens = new TokenCache(id, secret, PRELIVE, fetch, scope);
  try {
    for (const surah of [1, 2]) {
      const r = await chapterRecitation({ tokens, env: PRELIVE, fetcher: fetch }, ALI_JABER, surah);
      const withWords = r.ayahs.filter((a) => a.words.length > 0).length;
      console.log(
        `scope ${scope}: surah ${surah}: ${r.ayahs.length} ayahs timed, ${withWords} with word segments, ` +
          `last ayah ends at ${r.ayahs.at(-1)?.to} ms, file ${r.audioUrl}`,
      );
    }
    console.log(`Works with scope "${scope}". Paste these lines back (they hold no secret).`);
    break;
  } catch (error) {
    console.log(`scope ${scope}: ${(error as Error).message}`);
  }
}
