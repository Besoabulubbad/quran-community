# Search rules

The exact rules of the Quran search (design v8 `design/SEARCH-ENGINE.md`, ADR 0022). The engine (`core:quran` `QuranSearch`) implements them, and an independent oracle in the tests implements them again, separately, from this file. The two must agree on every query in the exhaustive suites. **If a rule here changes, both change in the same PR, and the golden numbers are recomputed.**

Where SEARCH-ENGINE.md is silent or contradicts itself, this file decides. Each such point is marked **(decided here)** and is listed in `docs/design-requests.md` for the designer.

## 1. The text searched

- **The matching text is Tanzil simple** (`core/quran/sources/quran-simple.txt`), split into words on spaces.
  - Pause marks (ۖ ۗ ۘ ۙ ۚ ۛ ۜ and the rest of U+06D6–U+06ED) and ۞ are not words.
  - In the first ayah of every surah except الفاتحة and التوبة, the leading basmala (4 words) is not part of the ayah.
  - These are the **content words**. Word ranges count them, 1-based (as `QuranText.words`).
- The **Mushaf words** are the printed page's words. A content word maps to the Mushaf word it is written in through `MushafAlignment` (يا / ويا / ها joined to the next word, «يا ابن أم», 37:130, 72:16). That mapping is proven on all 6,236 ayahs by `MushafAlignmentTest`.
- **Roots and lemmas** come from QUL morphology (`word-root.db`, `word-lemma.db`, ADR 0012). They are attached to Mushaf words, and through `MushafAlignment` to every content word of that Mushaf word. Three lemma links in the source point at ayah-end markers (13:5:26, 2:275:46, 4:176:51); they are ignored.

## 2. Normalisation (text and query, the same way)

`N(word)`:
1. Remove every combining mark (Unicode category Mn: tashkeel, shadda, sukun, the small alif U+0670, the small waw and ya), the tatweel ـ, and U+06D6–U+06ED.
2. أ إ آ ٱ become ا. ى and ئ become ي. ة becomes ه. ؤ becomes و. A standalone ء is removed.
3. Spaces are collapsed; Arabic-Indic and Latin digits are treated as the same.

**The small alif is optional (decided here).** SEARCH-ENGINE §2 turns it into ا. But the simple text writes it in 3,330 places that people type without an alif: «على» (428), «ذلك» (280), «هذا» (190), «الرحمن» (157), «أولئك» (133), «لكن» (112), «إله» (73). Turning it into ا would make all of those unfindable as typed. So each text word has **variants**: one with every small alif removed, and one with each small alif read as ا (every combination, for at most 3 small alifs in a word). A typed word matches the text word if it matches any variant. So «هذا» and «هاذا», and «السموات» and «السماوات», both find the word.

## 3. Words in the query

- The query is split on spaces after `N`. Empty words are dropped.
- **At most 10 words are used.** The result says when words were dropped.
- A query wrapped in «…» or "…" is **quoted**: step 1 only, never widened.
- A query that is a reference (§8) opens that place instead.

## 4. How one typed word matches one text word

Let `q` be a typed word and `t` a text word, both normalised (`t` through its variants). **P** is the set of attached prefix letters و ف ب ك ل س.

- **W1, as written (step 1; owner, 2026-12-02).** `t` = p + `q`, where p is 0, 1 or 2 different letters from P (never the same letter twice, so «لل» is not a prefix). When `q` starts with ال and p ends with ل, `t` may also be p + ل + (`q` without ال); this is how ل + ال is written (للصابرين). So «عباد» does not find «للعباد» (ل + ال + عباد: the article was not typed).
  - Examples: «الصابرين» matches الصابرين، والصابرين، للصابرين، فالصابرين.
  - No endings, and no letters inside.
- **W2, with affixes (step 2).** Let `b` be `q` with a leading ال or لل removed, if at least 2 letters remain; otherwise `b` = `q`. Then `t` = p + a + `b` + s, where:
  - p is 0–2 different letters from P, as in W1;
  - a is nothing, ال, or لل;
  - s is nothing, an attached pronoun (ه ها هم هما هن ك كم كن ي نا), or the accusative alif ا.
  - `b` must keep at least 2 letters.
  - Examples: «صبر» matches صبر، الصبر، بالصبر، صبرا، صبرهم، فاصبر is **not** a match (اصبر ≠ صبر), and neither is صبروا (وا is not an attached pronoun).
- **W3, all forms (step 3).** Let L(`q`) be the lemmas of every text word in the Quran that matches `q` by W2. `t` matches if it matches by W2, or its lemma is in L(`q`).
- **W4, root (step 4).** Let R(`q`) be the roots of every text word that matches `q` by W3. `t` matches if it matches by W3, or its root is in R(`q`).
- **W5, near spelling (step 5).** For a typed word of 4 or more letters, the candidates are the distinct normalised text words at Levenshtein distance exactly 1 (one letter wrong, missing or extra). `t` matches if it matches by W2 any candidate. Words shorter than 4 letters are not corrected.

By construction, W1 ⊆ W2 ⊆ W3 ⊆ W4 for the same `q` and `t`.

## 5. Smart search (the ladder)

For a query of words `q1…qn` (n ≥ 1):

| Step | Name | An ayah matches when | Highlighted |
|---|---|---|---|
| 1 | العبارة كما كتبتها | It has n adjacent words `t1…tn`, in order, with each `ti` matching `qi` by W1 | the words of every such run |
| 2 | الكلمات معًا | Every `qi` matches some word of the ayah by W2 (any order, anywhere) | every word matching any `qi` by W2 |
| 3 | بكل صيغها | The same, by W3 | by W3 |
| 4 | بالجذر | The same, by W4 | by W4 |
| 5 | أقرب نتيجة | The same, by W5 for each word that W4 cannot find anywhere in the Quran, and W2 for the others | by W5 / W2 |

- The engine runs the steps in order and **stops at the first step with at least one ayah**.
- For n = 1, steps 1 and 2 differ only in the affixes.
- Step 5 runs only if steps 1–4 found nothing, and only if at least one word is corrected. Otherwise the result is **nothing found**.
- **Quoted queries** stop after step 1.
- **Partial last word (live typing):** while the reader is still typing, the last word also matches any text word that *starts with* it (after the W2 prefixes and article). This applies at step 2 and above; step 1 stays exact.
- **The result reports:**
  - the step used and its ayahs;
  - the ayah count at that step and at the step before it (for the chip);
  - whether a wider step exists (step 4 has none, unless the query is not quoted);
  - the corrected words (step 5);
  - the words dropped by the 10-word limit.
- **Places:** for one-word queries, the number of highlighted words.
- **Order:** Mushaf order (surah, then ayah). No ayah appears twice.

## 6. Manual search (C7)

| Option | Values | Rule |
|---|---|---|
| الكلمات | العبارة كما هي / كل الكلمات / أي كلمة | phrase = step 1's adjacency; all = every word in the ayah; any = at least one |
| صيغ الكلمة | كما كتبتها / كل الصيغ / الجذر | W1 for a phrase or W2 otherwise / W3 / W4. A phrase with all forms or root uses W3 or W4 per word, still adjacent |
| أين | كل القرآن / سورة / جزء / حزب / من آية إلى آية | a filter on the ayahs; the result equals the whole-Quran result filtered to it |
| استبعد | words | an ayah is dropped if any excluded word matches one of its words, by the same forms rule |
| طابق التشكيل | on / off | each typed word must equal a text word letter for letter **and mark for mark** (after tatweel and pause marks are removed, marks compared in canonical order); no affixes, no forms |

There is no widening in manual mode.

## 7. Highlights and the Mushaf

- A highlight is a set of content-word ranges per ayah, merged and sorted, with no duplicates.
- Every range lies inside the ayah.
- On the printed page, a range covers every Mushaf word that contains any of its content words (`MushafAlignment.mushafPositions`).

## 8. References

All accepted forms, with Arabic-Indic or Latin digits, and with «:», «：» or a space between the numbers:

| Typed | Opens |
|---|---|
| `2:219`, `٢:٢١٩` | البقرة ٢١٩ |
| `البقرة ٢١٩`, `سورة البقرة ٢١٩`, `بقرة ٢١٩` | البقرة ٢١٩ |
| `البقرة ٢١٩–٢٢٠` (also `-`) | the range |
| `ص ٥٦٢`, `صفحة ٥٦٢` | page 562 (1–604) |
| `الجزء ٢٩`, `جزء ٢٩` | juz 29 (1–30) |
| `الحزب ٥٧`, `حزب ٥٧` | hizb 57 (1–60) |
| a surah's name alone, with or without «سورة» and «ال» | that surah first, then any verse matches |

A reference that points nowhere (2:300, page 700, juz 31) is not a reference; the text is searched as words.

## 9. Golden numbers

Computed on the shipped text under these rules. Small results list their ayahs. The exhaustive suites check every word anyway; these are the numbers people quote.

| Query | Expected |
|---|---|
| يا ايها الذين امنوا | step 1: 89 ayahs in 20 surahs |
| يا أيها الناس | step 1: 20 ayahs in 9 surahs |
| الصابرين | step 1: 15 ayahs: 2:153, 2:155, 2:177, 2:249, 3:17, 3:142, 3:146, 8:46, 8:66, 16:126 (للصابرين), 21:85, 22:35, 33:35, 37:102, 47:31 |
| عباد | step 1: 15 ayahs: 7:194, 21:26, 25:63 (وعباد), 37:40, 37:74, 37:128, 37:160, 37:169, 39:10, 39:16, 39:17, 43:19, 43:68, 44:18, 76:6 |
| الصبر والصلاة | step 1: 2 ayahs, 2:45 and 2:153 |
| انهار جنه | step 1: 0, then step 2: 6 ayahs (2:266, 7:43, 13:35, 17:91, 29:58, 47:15) |
| ٢:٢١٩ | opens البقرة ٢١٩ |

The step-3 and step-4 numbers for «انهار جنه» (the design says 42 in 28 surahs) are filled in from the oracle when steps 3 and 4 are built (PR 2), and recorded here.
