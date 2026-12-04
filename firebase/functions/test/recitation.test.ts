import assert from "node:assert/strict";
import { test } from "node:test";
import {
  ALI_JABER,
  PRELIVE,
  ProxyError,
  RateLimiter,
  TokenCache,
  chapterRecitation,
} from "../src/recitation.ts";

/** A fake Quran Foundation: answers tokens and chapter files, and records what was asked. */
function quranFoundation(statuses: number[] = []) {
  const calls: { url: string; headers: Record<string, string>; body?: string }[] = [];
  let tokenCount = 0;
  const fetcher = (async (input: string | URL | Request, init?: RequestInit) => {
    const url = String(input);
    calls.push({ url, headers: (init?.headers ?? {}) as Record<string, string>, body: init?.body as string });
    if (url.endsWith("/oauth2/token")) {
      tokenCount++;
      return Response.json({ access_token: `token-${tokenCount}`, expires_in: 3600 });
    }
    const status = statuses.shift() ?? 200;
    if (status !== 200) return new Response("{}", { status, headers: { "Retry-After": "1" } });
    return Response.json({
      audio_file: {
        audio_url: "https://download.quranicaudio.com/qdc/ali_jaber/1.mp3",
        duration: -1,
        timestamps: [
          { verse_key: "1:1", timestamp_from: 0, timestamp_to: 6493, duration: -6493, segments: [[1, 0, 630], [2, 650, 1570]] },
          { verse_key: "1:2", timestamp_from: 6493, timestamp_to: 12000, segments: [[1, 6493, 7000], [0]] },
        ],
      },
    });
  }) as typeof fetch;
  return { fetcher, calls, tokens: () => tokenCount };
}

const noWait = async () => {};

test("a surah's recitation comes with its ayahs and words, the secret only in the token request", async () => {
  const qf = quranFoundation();
  const tokens = new TokenCache("id", "secret", PRELIVE, qf.fetcher);
  const recitation = await chapterRecitation({ tokens, env: PRELIVE, fetcher: qf.fetcher }, ALI_JABER, 1);
  assert.equal(recitation.audioUrl, "https://download.quranicaudio.com/qdc/ali_jaber/1.mp3");
  assert.deepEqual(recitation.ayahs[0], { key: "1:1", from: 0, to: 6493, words: [[1, 0, 630], [2, 650, 1570]] });
  assert.deepEqual(recitation.ayahs[1].words, [[1, 6493, 7000]], "a malformed segment is dropped");

  const [token, content] = qf.calls;
  assert.equal(token.url, "https://prelive-oauth2.quran.foundation/oauth2/token");
  assert.equal(token.headers.Authorization, `Basic ${Buffer.from("id:secret").toString("base64")}`);
  assert.match(token.body ?? "", /grant_type=client_credentials/);
  assert.equal(
    content.url,
    "https://apis-prelive.quran.foundation/content/api/v4/chapter_recitations/158/1?segments=true",
  );
  assert.equal(content.headers["x-auth-token"], "token-1");
  assert.equal(content.headers["x-client-id"], "id");
  assert.ok(!JSON.stringify(content.headers).includes("secret"), "the secret never goes to the content API");
});

test("timings made for the very same file replace Quran Foundation's; for another file they are not used", async () => {
  const qf = quranFoundation();
  const tokens = new TokenCache("id", "secret", PRELIVE, qf.fetcher);
  const corrected = {
    "1": { audioUrl: "https://download.quranicaudio.com/qdc/ali_jaber/1.mp3", ayahs: [[5884, 13407], [13407, 21520]] as [number, number][] },
  };
  const fixed = await chapterRecitation({ tokens, env: PRELIVE, fetcher: qf.fetcher, corrected }, ALI_JABER, 1);
  assert.deepEqual(fixed.ayahs, [
    { key: "1:1", from: 5884, to: 13407, words: [] },
    { key: "1:2", from: 13407, to: 21520, words: [] },
  ]);
  const other = { "1": { ...corrected["1"], audioUrl: "https://elsewhere/1.mp3" } };
  const kept = await chapterRecitation({ tokens, env: PRELIVE, fetcher: qf.fetcher, corrected: other }, ALI_JABER, 1);
  assert.equal(kept.ayahs[0].from, 0, "Quran Foundation's timings when the file differs");
});

test("the token is kept for its hour and renewed after a 401", async () => {
  const qf = quranFoundation([200, 401, 200]);
  let now = 0;
  const tokens = new TokenCache("id", "secret", PRELIVE, qf.fetcher, "content", () => now);
  const deps = { tokens, env: PRELIVE, fetcher: qf.fetcher, sleep: noWait };
  await chapterRecitation(deps, ALI_JABER, 1);
  await chapterRecitation(deps, ALI_JABER, 2);
  assert.equal(qf.tokens(), 2, "one token, then a new one after the 401");
  now = 3_600_000;
  await chapterRecitation(deps, ALI_JABER, 1);
  assert.equal(qf.tokens(), 3, "renewed once it has expired");
});

test("a 429 waits and retries once; other failures are passed on without detail", async () => {
  const qf = quranFoundation([429, 200]);
  const waits: number[] = [];
  const tokens = new TokenCache("id", "secret", PRELIVE, qf.fetcher);
  const deps = { tokens, env: PRELIVE, fetcher: qf.fetcher, sleep: async (ms: number) => void waits.push(ms) };
  await chapterRecitation(deps, ALI_JABER, 1);
  assert.deepEqual(waits, [1000]);

  const down = quranFoundation([503]);
  const failing = { tokens: new TokenCache("id", "secret", PRELIVE, down.fetcher), env: PRELIVE, fetcher: down.fetcher };
  await assert.rejects(chapterRecitation(failing, ALI_JABER, 1), (e: ProxyError) => e.status === 502);
});

test("only the allowed reciter and real surahs are served", async () => {
  const qf = quranFoundation();
  const deps = { tokens: new TokenCache("id", "secret", PRELIVE, qf.fetcher), env: PRELIVE, fetcher: qf.fetcher };
  await assert.rejects(chapterRecitation(deps, 7, 1), (e: ProxyError) => e.status === 403);
  await assert.rejects(chapterRecitation(deps, ALI_JABER, 0), (e: ProxyError) => e.status === 400);
  await assert.rejects(chapterRecitation(deps, ALI_JABER, 115), (e: ProxyError) => e.status === 400);
  assert.equal(qf.calls.length, 0, "nothing is fetched for a refused request");
});

test("each caller is limited within the window", () => {
  let now = 0;
  const limiter = new RateLimiter(2, 60_000, () => now);
  assert.ok(limiter.allow("a"));
  assert.ok(limiter.allow("a"));
  assert.ok(!limiter.allow("a"), "the third in a minute is refused");
  assert.ok(limiter.allow("b"), "another caller is not affected");
  now = 60_001;
  assert.ok(limiter.allow("a"), "the window moves on");
});
