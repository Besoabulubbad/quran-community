# 0022 — Design v8: the owner review of 2 December, the search engine, and the community rules

- **Status:** accepted
- **Date:** 2026-12-02
- **Deciders:** Mohammad Abu Lubad (owner), Claude
- **Tags:** design, search, community, scope
- **Amends:** [0006](0006-community-users-and-permissions.md) (live comments, automatic trust), [0012](0012-study-engine.md) (search modes), [0018](0018-design-v7.md) (search types, spelling forms, first-APK scope)

## Context

The designer delivered **v8**, which applies the owner's review of 2 December 2026 (v8 decisions #67–77) and restores the moderator suite (H1–H13). It adds `design/SEARCH-ENGINE.md`, a full spec of the search with test numbers. The tokens, content data, illustrations, icons and brand are unchanged from v7. The rule from ADR 0018 still holds: the design is the UI; decided product behaviour stands unless the owner changes it.

## What was verified

- **Search test numbers (SEARCH-ENGINE §6) against the shipped text and word data:**
  - Correct: «يا ايها الذين امنوا» 89 ayahs in 20 surahs; «يا أيها الناس» 20; «الصابرين» 14; «انهار جنه» 0 as written, then 6 with both words, then **42 in 28 surahs** at «كل الصيغ». The last one comes from the QUL word forms we already ship, which shows that data serves the spec.
  - **«عباد» is 14 places in 14 ayahs, not 12.** The spec matches on the simple text, where 39:16 and 43:68 («يا عباد») are two words; the Mushaf writes يَٰعِبَادِ as one word, which is where 12 comes from.
  - **«الصبر والصلاة»:** 2 at step 1 (2:45, 2:153), as the spec says. Step 2's own affix rules also give **2, not 4**. The noun صَبْر and the verb صَبَرَ are separate word forms, so «كل الصيغ» gives 2 and the root gives 7. 13:22 (صبروا) and 31:17 (واصبر) appear only at the root step.
- **#75 (licence for roots and word forms)** is already decided: QUL morphology, credited, with a permission request to Tarteel (ADR 0012). The Quranic Arabic Corpus (GPL) is not used.
- **#52 (zero-result queries)** is already decided (ADR 0020, tracking plan).
- **Not yet applied by the designer:** the alignment list of design request §6 (fonts, «تلاوة» with the hizb and the sun-based reminders, play scope and sleep timer, word ranges in Tanzil order). ADR 0018 stands on all of them.

## Decisions

**From the owner's v8 review (#67–77), adopted as written:**
- الذكر order and contents (#67)
- the Moon page's sky drawing (#68)
- «الأبواب» shown as «موضوعات» (#69)
- المجتمع opens on البثوث, with a live room (#70)
- rich questions with «مفيد» and best answer (#71)
- the القرآن tab holds search and the index only (#72)
- whole-ayah selection with the surah band (#73)
- the القرآن widget (#76)
- the moderator suite (#77)

**Search (#74, SEARCH-ENGINE.md).** One engine with two modes:
- **Smart** (default): widens step by step (as written, then all words, then all forms, then root, then spelling) and says what it did.
- **Manual:** the user picks the words (phrase / all / any), the forms (as written / all forms / root), the range, exclusions, and exact tashkeel.

This replaces ADR 0018's six search types; each of them is still reachable. The «حسب الرسم» forms panel is dropped: every form is highlighted where it is, as written. The grouping by spelling stays in the engine, unused. Highlights are drawn through our Tanzil-to-Mushaf word alignment (MushafAlignment), on the text the app shows (ADR 0013/0016).

**Collections** (#72) move under الإعدادات › حسابي and stay on the device with no sign-in (ADR 0012).

**Community (owner, 2026-12-02), amending ADR 0006:**
1. **Live comments appear instantly.** This is an exception to review-first for live comments only. Moderation happens during the live: signed-in members only, slow mode, delete, mute for 10 minutes, and hide on reports. The server deletes comment texts when the live ends (DESIGN-SYSTEM §12). Everything else stays review-first.
2. **Automatic trust.** Reaching «مشارك فاعل» grants trust (publish without review) automatically. This changes "grades unlock nothing". Moderators can still remove trust.
3. **One-tap moderation.** From any post, reply, live comment or member message, a moderator can act on the item and on the author's profile (warn, suspend, ban, remove trust, adjust points) without leaving the place. Every action goes to the member's log and the audit log.
4. **Nobody writes without signing in:** posts, replies, live comments, «مفيد», and messages to the moderators.
5. **Replies are full threads**, as ADR 0006 says; the display stops indenting at a set depth and shows «ردّاً على [اسم]». v8's one-level replies are not used; the designer adjusts B6.

**First APK** (adds to ADR 0002 and 0018): the live room and live comments, rich questions, the verse picker, «مفيد», the moderator suite H1–H13, the القرآن widget (replacing the quick bar), and the sixth notification channel «الإعلانات» (off by default).

## Consequences

- Good: the search has a precise, testable spec, and our data already reproduces its hardest number (42 in 28 surahs).
- Good: community rules are explicit where live chat and trust needed exceptions.
- Bad: more first-APK backend work: live comment deletion, automatic trust, «مفيد» and best-answer points, the audit log. `docs/plan.md` Phase 7 is updated.
- The tracking plan follows v8's events (search steps, the live room, best answer, «مفيد», the verse picker) through the analytics review.
