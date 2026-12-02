# Quran search engine: what to build (v8)

This is the spec for the search in the القرآن tab, the الذكر search field, the verse picker (B8) and the Quran widget. It has two modes:

- **Smart (default).** The user types the way they speak. The engine works out what they mean, widens the search step by step when nothing is found, and says what it did.
- **Manual.** The user sets every option themselves («البحث المتقدم», C7).

Everything runs **on the device**, offline, under 100 ms for typical queries.

---

## 1. Data

| Data | Use | Rule |
|---|---|---|
| Tanzil **simple** text | Matching base | Never edited. Normalised in a copy (§2). |
| KFGQPC **Uthmani** text | What the user sees in results | Highlights are drawn on this text, so the word is shown exactly as written in the Mushaf. |
| **Word alignment** Tanzil simple ↔ KFGQPC | Map a matched simple word to the Uthmani word to highlight | Built at build time. Word counts differ in some places (e.g. simple «يا أيها» = 2 words, Uthmani «يَٰٓأَيُّهَا» = 1). Store `(surah, ayah, simpleWordIndex) → uthmaniWordIndex`. When two simple words map to one Uthmani word, highlight that one word. |
| **Word-form table** (lemma) | «كل الصيغ»: جنة ↔ جنات ↔ جنتان ↔ الجنة | One row per word occurrence: `(surah, ayah, word, lemmaId)`. |
| **Root table** | «الجذر»: ج ن ن | One row per word: `rootId`. |
| Surah names, juz, hizb, page | Reference queries, ranges | From quran-meta (already used). |

**Open owner decision (licence).** The usual source for lemma and root per word is the Quranic Arabic Corpus morphology, which is GPL. Options:
1. Use it and accept the licence for this data file.
2. Find or build a permissively licensed table.
3. Ship without root search first, then add it later.

Until this is decided, lemma and root are behind the flag `search.morphology`. When the flag is off, «كل الصيغ» falls back to the affix rules in §3.3.

### Index (built at build time, shipped in the app)
SQLite through SQLDelight on Android and iOS. Tables:
- `ayah(id, surah, ayah, page, juz, hizb, rub, simpleNorm, uthmani)`
- `token(term, ayahId, wordIndex)`: the inverted index on normalised words, with an index on `term`.
- `token_prefix(prefix3, term)`: for prefix matching while typing.
- `lemma(term, lemmaId)`, `root(term, rootId)`, `word(ayahId, wordIndex, lemmaId, rootId)`.
- `align(ayahId, simpleIdx, uthmaniIdx)`.

---

## 2. Normalisation (applied to the text and to the query, the same way)

1. Remove tashkeel (U+064B–U+065F), the open-tanween marks used by the KFGQPC text (U+08F0–U+08F2), Quranic annotation marks (U+06D6–U+06ED) and tatweel. Forgetting U+08F0–U+08F2 silently drops words such as «عِبَادٞ» (الأنبياء ٢٦).
2. The small alif (U+0670) becomes ا.
3. أ إ آ ٱ become ا. ى becomes ي. ة becomes ه. ؤ becomes و. ئ becomes ي.
4. Collapse spaces. Arabic-Indic and Latin digits are treated as the same.

**Test:** «يا ايها الذين امنوا» → 89 ayahs in 20 surahs. «عباد» → 12 places, including عِبَٰدُ (الزخرف ١٩).

---

## 3. Smart mode

### 3.1 Understanding the query, in this order
1. **Reference.** `٢:٢١٩`, `2:219`, `البقرة ٢١٩`, `البقرة ٢١٩–٢٢٠`, `ص ٥٦٢` (page), `الجزء ٢٩`, `الحزب ٥٧` → open that place. In live results, show it as one row at the top.
2. **Surah name.** `يس`, `الملك`, `سورة الكهف` → the surah row on top, then any verse matches below it.
3. **Quoted text** («…» or "…") → an exact phrase only, no widening.
4. **Words.** Everything else.

### 3.2 The widening ladder (words)
The engine tries each step in order and **stops at the first step that finds results**. It always tells the user which step it used, in one line (C5), and lets them move one step up or down with a chip.

| Step | Name in the UI | Matches | Example «انهار جنه» |
|---|---|---|---|
| 1 | العبارة كما كتبتها | The words in this order, next to each other | 0 |
| 2 | الكلمات معًا | All words in the same ayah, any order, each word as typed (affixes allowed, §3.3) | 6 ayahs |
| 3 | بكل صيغها | All words in the same ayah; each word in any form of its lemma (جنة ↔ جنات، نهر ↔ أنهار) | 42 ayahs in 28 surahs |
| 4 | بالجذر | All words in the same ayah; each word as any word of its root (ج ن ن، ن ه ر) | wider |
| 5 | أقرب نتيجة | Spelling tolerance: one wrong, missing or extra letter per word of 4+ letters | — |

If step 5 finds nothing either: «لم نجد شيئًا» with two suggestions: fewer words, or check the spelling.

**What the line says**, by the step reached:
- Step 1: just the count («٢ آية»).
- Step 2: «لم نجد العبارة كما كتبتها، فعرضنا الآيات التي فيها الكلمات معًا.»
- Step 3: «…بكل صيغها (جنة، جنات، الأنهار).». List up to three forms that actually matched.
- Step 4: «…بالجذر (ج ن ن، ن ه ر).»
- Step 5: «هل تقصد: الأنهار؟», with the corrected words.

**Chips under the line:** the count at the step that was used, and the count one step narrower. Example: «كل الصيغ ٤٢» and «كما كتبتها ٦». There is also a link to the next wider step («ابحث بالجذر»).

### 3.3 Affixes (used from step 2, and as the fallback for step 3 without morphology)
A typed word matches a text word when the text word, after normalisation, is:
- the same word with optional prefixes و ف ب ك ل س, then optional ال / لل;
- and optional attached pronouns: ه ها هم هما هن ك كم كن ي نا.

The bare word must keep at least 2 letters. Examples: «صبر» matches الصبر، بالصبر، صبرا، صبرهم. «جنه» matches الجنة، جنته.

### 3.4 Ranking
- Default order: **Mushaf order** (surah, then ayah).
- Optional sort «الأقرب أولًا» (not the default):
  - more of the query words in the ayah
  - then the words closer together
  - then exact forms before other forms

  Ties keep Mushaf order.
- **Results count ayahs.** For one-word queries, also show the number of places: «١٢ موضعًا في ١٢ آية».

### 3.5 Results display
- Full verse in KFGQPC Uthmani, `quranCard` style. Never a cut verse.
- Ref and a play button on each result.
- Every matched word is highlighted in `accent` (colour only, no background), via the alignment table. Words matched at steps 3–5 use the same highlight.
- Above the list, surah chips with counts once there are 10 or more results. Results are grouped by surah only when there are 3 or more surahs.
- Tapping a result opens the reader at that ayah, with the ayah selected.

### 3.6 While typing (C4)
- Results update **as the user types**, with a 150 ms debounce, from the second letter on.
- The controls sit under the field: «بحث ذكي» (on), the range, «+ كلمة», «متقدم».
- For a partial last word, step 2 uses a prefix match on that word: «الصبر والصل» already finds 2:45.
- Recent searches show only when the field is empty. They are stored on the device only.

---

## 4. Manual mode («البحث المتقدم», C7)
Turning off «بحث ذكي» stops the widening. The user picks:

| Option | Values | Default |
|---|---|---|
| الكلمات | العبارة كما هي / كل الكلمات / أي كلمة | كل الكلمات |
| صيغ الكلمة | كما كتبتها / كل الصيغ / الجذر | كل الصيغ |
| أين | كل القرآن / سورة / جزء / حزب / من آية إلى آية | كل القرآن |
| استبعد | Words that must not appear in the ayah | none |
| طابق التشكيل كما كتبته | Exact match with tashkeel, on the Uthmani text | off |

The primary button shows the live count («اعرض ٤٢ آية»). The settings stay for the session, and «إعادة ضبط» returns to smart mode.

**Query syntax** (optional, for experts; the same as the manual options):
- `"..."` = phrase
- `+` or space = all words
- `|` or «أو» = any word
- `-كلمة` or «بدون كلمة» = exclude
- `جذر:جنن` = root

---

## 5. Where search is used

| Place | Behaviour |
|---|---|
| الذكر search field | Opens the القرآن search with the keyboard up, in smart mode |
| القرآن tab | Full search: live results, controls, manual sheet |
| Verse picker (B8) | Same engine. Results have checkboxes. «بالسورة والرقم» tab for references and ranges |
| Live-room and reply composers | Typing `٢:١٥٥` or `البقرة ١٥٥` turns into a verse chip (reference parsing only) |
| Quran widget | The field opens the القرآن search with the keyboard up |

---

## 6. Tests Claude Code must pass

| Query | Expected |
|---|---|
| يا ايها الذين امنوا | 89 ayahs, 20 surahs, step 1 |
| يا أيها الناس | 20 ayahs |
| عباد | 12 places in 12 ayahs, including الأنبياء ٢٦ (عِبَادٞ) and الزخرف ١٩ (عِبَٰدُ) |
| الصابرين | 14 ayahs |
| الصبر والصلاة | 2 ayahs at step 1 (2:45, 2:153). With the step-2 chip: 4 (adds 13:22, 31:17) |
| انهار جنه | 0 at step 1 → 6 at step 2 (shown first) → 42 in 28 surahs at «كل الصيغ» |
| ٢:٢١٩ | Opens البقرة ٢١٩ |
| يس | The surah row first |
| a 1-letter query | Nothing yet; no error |
| a 300-character query | Handled; at most 10 words are used, and the line says so |

---

## 7. Privacy
- Queries never leave the device.
- If the owner approves DECISIONS #52, only the **normalised text of zero-result queries** is sent, with consent, unlinked from the user.
- Recent searches are stored on the device and can be cleared.
