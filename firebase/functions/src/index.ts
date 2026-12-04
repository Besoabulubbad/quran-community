/**
 * Cloud Functions (ADR 0005, 0007). `recitation`: a surah's recitation by علي جابر with its timings, through Quran
 * Foundation's Content API. The client credentials are Secret Manager secrets, read only here; the app never sees
 * them. Deployed in Phase 7/8 once the owner has created the project and set the secrets:
 *   firebase functions:secrets:set QF_CLIENT_ID
 *   firebase functions:secrets:set QF_CLIENT_SECRET
 * The region is chosen with the project in Phase 7 (default until then).
 */
import { HttpsError, onCall } from "firebase-functions/v2/https";
import { defineSecret, defineString } from "firebase-functions/params";
import {
  ALI_JABER,
  PRODUCTION,
  ProxyError,
  RateLimiter,
  TokenCache,
  chapterRecitation,
} from "./recitation.js";

const clientId = defineSecret("QF_CLIENT_ID");
const clientSecret = defineSecret("QF_CLIENT_SECRET");
/** `content`, or the granular `content.audio.read` for newer Quran Foundation apps. */
const scope = defineString("QF_SCOPE", { default: "content" });

let tokens: TokenCache | undefined;
const limiter = new RateLimiter(60, 60_000);

export const recitation = onCall(
  { secrets: [clientId, clientSecret], maxInstances: 5, timeoutSeconds: 30 },
  async (request) => {
    const caller = request.auth?.uid ?? request.rawRequest.ip ?? "anonymous";
    if (!limiter.allow(caller)) throw new HttpsError("resource-exhausted", "too many requests");
    const surah = Number((request.data as { surah?: unknown } | undefined)?.surah);
    tokens ??= new TokenCache(clientId.value(), clientSecret.value(), PRODUCTION, fetch, scope.value());
    try {
      return await chapterRecitation({ tokens, env: PRODUCTION, fetcher: fetch }, ALI_JABER, surah);
    } catch (error) {
      if (error instanceof ProxyError) {
        const code = error.status === 400 ? "invalid-argument" : error.status === 404 ? "not-found" : "unavailable";
        throw new HttpsError(code, error.message);
      }
      throw new HttpsError("internal", "recitation failed");
    }
  },
);
