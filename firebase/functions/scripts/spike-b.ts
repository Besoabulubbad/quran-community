/**
 * Spike B (docs/plan.md): run once on the owner's machine with the Quran Foundation credentials. It prints whether
 * علي جابر's surah files for 1 and 2 come with per-word `segments` (prelive or production, whichever the credentials
 * are for). Nothing is written; the secret stays in
 * this shell. Run from firebase/functions:
 *
 *   read -s QF_CLIENT_ID; read -s QF_CLIENT_SECRET; export QF_CLIENT_ID QF_CLIENT_SECRET
 *   node --experimental-strip-types scripts/spike-b.ts
 */
import { ALI_JABER, PRELIVE, PRODUCTION, TokenCache, chapterRecitation } from "../src/recitation.ts";

const id = process.env.QF_CLIENT_ID;
const secret = process.env.QF_CLIENT_SECRET;
if (!id || !secret) {
  console.error("Set QF_CLIENT_ID and QF_CLIENT_SECRET first (read -s, see the top of this file).");
  process.exit(1);
}

// Credentials work in one environment only (a prelive token fails on production), so both are tried.
const environments = { prelive: PRELIVE, production: PRODUCTION };
let worked = false;
for (const [name, env] of Object.entries(environments)) {
  for (const scope of ["content", "content.audio.read"]) {
    if (worked) break;
    const tokens = new TokenCache(id, secret, env, fetch, scope);
    try {
      for (const surah of [1, 2]) {
        const r = await chapterRecitation({ tokens, env, fetcher: fetch }, ALI_JABER, surah);
        const withWords = r.ayahs.filter((a) => a.words.length > 0).length;
        console.log(
          `${name}, scope ${scope}: surah ${surah}: ${r.ayahs.length} ayahs timed, ${withWords} with word segments, ` +
            `last ayah ends at ${r.ayahs.at(-1)?.to} ms, file ${r.audioUrl}`,
        );
      }
      console.log(`Works on ${name} with scope "${scope}". Paste these lines back (they hold no secret).`);
      worked = true;
    } catch (error) {
      console.log(`${name}, scope ${scope}: ${(error as Error).message}`);
    }
  }
}
if (!worked) console.log("Nothing worked. Paste these lines back (they hold no secret).");
