# Design system: البيت (v9)

This file and `tokens.json` are the source of truth for how البيت looks. It replaces v8's design system. Components and behaviour kept from v8 (the search engine, the verse card, the verse picker, threads, the moderator suite) keep their v8 behaviour and take this look.

**Rules for Claude Code**
1. **No raw values.** Every colour, size, radius, font and duration comes from `tokens.json`.
2. **Screens only compose components.** A new need is a new component here first.
3. **Text scales.** Every text size is multiplied by the text scale. Test at 100%, 130% and 200%. At 180% and above the doors become a list and side-by-side cards stack.
4. **When in doubt, leave it out.** No shadows, gradients, glass or illustrations.

## 1. Principles

| Value (البقرة ١٢٥) | On screen |
|---|---|
| A place people return to | Today's reading and the radio are one tap from the main page; widgets and shortcuts bring people back quietly. |
| Safety | Moderated writing, initials only, report and block everywhere, private things stay private. |
| Kept clean | No ads, no streaks, no points, no guilt, no clutter. One yellow for what is happening now. |

- **The Quran first.** The Mushaf page is the printed page, never restyled. Quran words always use the Quran fonts; a verse is always whole.
- **One thing at a time.** Each screen has one main action, as a yellow pill with black text.
- **Information as objects.** The hizb is a ring of dots, live is a pulsing dot, waiting items are a small count, the moon is drawn at tonight's phase.

## 2. Colour

Black, white and greys, plus one accent: «أصفر البيت». Every text pair is checked (see `tokens.json › color.contrast`).

**Yellow in light mode.** #F2B705 on white is 1.8:1, so it never carries meaning alone. A done ring dot is filled, an open one is outlined; the live dot always sits next to a word («مباشر», «على الهواء»); a switch is on by its knob position; the main button is a pill with black text. Anything that is text or a thin line uses `accentInk`.

| Token | Light | Dark | Use |
|---|---|---|---|
| `bg` | #FFFFFF | #0B0B0C | Screen |
| `surface` | #F2F2F0 | #1A1A1C | Cards, doors, lists, tiles |
| `surfaceRaised` | #E8E8E5 | #242426 | Inner arch line, pressed state |
| `line` | #8A8A88 | #6B6B6D | Outlines, chevrons, empty ring dots (3.5:1 / 3.7:1) |
| `lineSoft` | #E2E2DF | #2A2A2C | Hairlines between rows |
| `text` | #0B0B0C | #F2F2F0 | Text |
| `textMuted` | #5F5F5C | #A0A09C | Meta (6.4:1 / 7.5:1) |
| `accent` | #F2B705 | #FFD43B | **Only** what is happening now (live, playing, today's ring) and the one main action. In light it is a **fill only**: never text, never a thin line |
| `onAccent` | #0B0B0C | #0B0B0C | Text and icons on a yellow fill (10.8:1 / 13.8:1) |
| `accentInk` | #0B0B0C | #FFD43B | Where a line or text must carry the accent: focused field border, trust ring, selected option border, the moon path, the mark on the page |
| `searchHighlight` | #FCE29A (marker behind black text) | none (text in #FFD43B) | Matched words in search results |
| `onAccent` | #FFFFFF | #0B0B0C | Text on accent |
| `accentTint` / `onAccentTint` | #FCEFC2 / #5A4300 | #3A3110 / #FFE89A | Tags («أفضل رد»), verse chips, the smart line, ayah selection |
| `danger` | #B3261E | #F2B8B5 | Delete, reject, ban |
| `mushafPage` | #FBF8F1 | #FBF8F1 | The printed page (its own paper colour in both themes, as built) |

The Moon page is always dark. The moon is drawn with `moon.lit` and `moon.shadow`.

## 3. Type

**IBM Plex Sans Arabic** (400 and 500) for all words and numbers, with Arabic-Indic digits. There is no dot-matrix style (decision #81). Quran words use the KFGQPC font; the Mushaf page uses its own page fonts.

| Role | Size | Weight | Use |
|---|---|---|---|
| display | 28 | 500 | First launch |
| title | 20 | 500 | Screen titles, the main page name |
| subhead | 15 | 500 | Row titles, door names, card titles |
| body | 15 | 400 | Questions, answers, paragraphs |
| label | 13 | 500 | Buttons, chips, the mini player |
| meta | 12 | 400 | Facts, refs, times |
| caption | 11 | 400 | «بيانات مثال», notes |
| count | 17 | 500 | Numbers in rings and stats |
| quranCard | 18 / 2.15 | — | Verses outside the Mushaf |
| quranWord | 20 / 1.8 | — | Single Quran words in lists |

«،» separates meta parts; never «·».

## 4. Space and shape

- **Space scale:** 0, 4, 8, 12, 16, 20, 24, 32. Screen padding 16. Cards: padding 12, gap 8, radius 20.
- **Tiles:** radius 16, at least 88 high.
- **Sheets:** radius 24 on top.
- **Fields, buttons and chips:** pills.
- **Touch:** every target is at least 48. Buttons are 44 visible.
- **Shapes:** squares and circles only, plus one special shape, **the arch** (the doors and the mark).

## 5. Motion and haptics

- **Live pulse:** 1600 ms, opacity 1 → 0.3 → 1. With reduced motion, a steady dot.
- **Doors:** open with a 280 ms scale from the door into the wing. With reduced motion, a cross-fade.
- **Haptics:** light on play/stop, «تابع», sending and accepting. Nothing else.

## 6. Components

States for every component: default, pressed (`surfaceRaised`), focused (2 px `accent` ring), disabled (avoid; say why instead), loading (X1).

### The main page
- **MainHeader:** «البيت» (`title`), the day (`meta`), and حسابي as initials in a 40 circle. Signed out, this shows a «دخول» chip.
- **AnnouncementLine (H3):** a strip with an info icon, one line from the owner, and ×. Never shown again after dismissing.
- **MoonRow:** a card with the moon at tonight's phase (40), «الليلة n من الشهر», the phase and nights to the new moon, and a chevron. Opens the Moon page.
- **TilawaCard:** «تلاوة اليوم», a ProgressRing (96), «الحزب n», «n من ١٠ صفحات», and a yellow «تابع» (black text) (or «ابدأ» on the first day).
- **RadioCard:**
  - «إذاعة القرآن» with the on-air dot (`accent` pulsing when playing, `line` when stopped)
  - a RadioDial (92) whose centre plays or stops
  - the station (reciter, `label`) and «الآن: سورة …»
  - offline: «تحتاج اتصالًا»
  - the dial plays or stops; the rest of the card opens the station list (P4)
- **Door:** an arch, `surface` fill, 1 px `line` outline, and an inner arch line in `surfaceRaised`. It holds an optional mark (a live dot or a count Badge), the name (`subhead`) and one fact (`meta`). Three in a row, 136 high. With four or more, two per row, 112 high.
- **DoorList:** at 180% text and above, the doors become ListRows with chevrons.

### Wings
- **Wing:**
  - a TopBar with the wing name
  - **Strip:** a 1 px `lineSoft` outlined row of what is happening now, with its own action
  - **Tiles:** a 3-column grid; icon in `accent`, label, optional caption
  - a SectionTitle and a List
- At most three steps from the main page.

### Building blocks
- **TopBar:** 56 high. Back (mirrored arrow), title and optional subtitle, up to two icon buttons.
- **ListRow:** at least 48 high. Optional leading icon in `accent`, title (`subhead`), subtitle (`meta`), and an end slot: chevron, value, Switch, Badge, Tag or icon. Rows inside a List are split by `lineSoft`.
- **Card / OutlinedCard:** `surface` fill, or a 1 px `lineSoft` outline.
- **Buttons:**
  - **Primary:** `accent` fill. One per screen.
  - **Secondary:** 1 px `line` outline.
  - **Danger:** a `danger` outline with `danger` text.
- **Chip:** 32 high, a pill with a `line` outline. When on, it fills with `text` and its label turns `bg`.
- **Segmented:** a `surface` track; the selected segment is `bg` with a `lineSoft` ring.
- **Field:** 48 high, a pill with a `line` outline. When active, a 1.5 `accent` outline.
- **Input:** radius 12, at least 48 high.
- **Switch:** 44 × 26; off is `lineSoft`, on is `accent`.
- **Badge:** a count on `text`, with `bg` digits.
- **Tag:** `accentTint`.
- **Avatar:** initials in a circle with a `line` outline, at 32, 40 or 64. Never a photo.
- **TrustMark:** a 14 px `accent` ring with a centre dot, next to a trusted member's name. No number and no level.
- **ProgressRing:** 10 dots. Filled dots are `accent`, empty ones are `line` outlines. Filling starts at the top and runs in the reading direction. The centre shows «n/١٠» (`count`).
- **RadioDial:** an outer ring, 24 ticks with one in `accent` (the station), and a centre play/stop disc in `text`.

### المصحف
- **ReaderBars:** a TopBar on the page colour, showing the surah, «الجزء ، الحزب ، الربع», search and settings, plus a PageBar («الصفحة n من ٦٠٤»). A tap on the page hides and shows both.
- **AyahBar (as built):** a floating `text`-coloured pill beside the selection, never over it, with استمع، احفظ، شارك، انسخ، المزيد. A long press extends the selection.
- **MoreSheet:** دراسة الآية، الموضوعات، آيات قريبة، اسأل عنها.
- **VerseCard:** the ref (`meta`), an optional play icon, and the full verse in `quranCard`. Matched words are in `accent` (colour only). Inside posts it sits on `bg` with a `lineSoft` outline, radius 14.
- **VerseChip:** `accentTint`, with a quote icon and the ref. Typing a reference in any composer creates one.
- **SmartLine:** `accentTint` with `onAccentTint` text, an info icon, and what the search did; chips for each step underneath.
- **SearchOptions:** an OutlinedCard under the field, closed by default.

### Players
- **MiniPlayer:** 56 high, radius 16, a `line` outline, docked above the bottom edge on every screen while something plays.
  - **Radio:** on-air dot, «إذاعة القرآن ، reciter», «الآن: …», stop.
  - **Mushaf:** dot, «surah ، الآية n», reciter, previous / pause / next.
  - Tapping opens the StationList or the FullPlayer.
  - Only one source plays at a time.
- **FullPlayer (as built):**
  - the ayah title, the reciter and the verse
  - progress by ayah
  - previous / play (64) / next
  - rows for scope, repeat, speed, sleep timer and reciter
- **StationList (P4):** a large dial, the on-air line, then a list of stations, with a check on the one playing.

### المجتمع
- **QuestionCard:** the author's Avatar and name, an optional TrustMark, time, ⋯; the title; VerseChips; «سؤالان ، n أجوبة ، أفضل رد».
- **Thread, AnswerCard, ReplyComposer:** as v8 (sub-questions, «مفيد», best answer, one-level replies, a verse required for answers). There are no grade badges or points.
- **ReportBlockSheet:**
  - «أبلغ عن هذا» and «احجب name»
  - reason chips
  - «أرسل البلاغ»
  - Blocking is silent and is undone from حسابي.
- **RulesGate (C6):** five checked lines and «قبلت ، تابع». Shown once, before the first post.

### Shared states (X1)
- **Loading:** quiet `surface` blocks, with no spinner text.
- **Empty:** an icon, a title, one line and one action.
- **Offline:** what still works.
- **Error:** what happened, plus «حاول مرة أخرى».
- **Signed out:** the SignInSheet.
- **Permission:** why it's needed, at the moment it's needed, with the action.

## 7. Accessibility
- Contrast as in §2, in both themes.
- Every target is at least 48 by 48.
- Text works at 200%, as the previews show.
- Every icon button has an Arabic spoken label.
- The pulse is never the only signal: «مباشر الآن» or «على الهواء» is always written beside it.
- No main action is hidden behind a gesture. The long press on an ayah only extends a selection that a tap can already make.
