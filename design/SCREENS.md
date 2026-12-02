# Screens (v8)

Codes match `screens/<code>.png` and `board/index.html`. Build only from DESIGN-SYSTEM.md components. Search behaviour is in SEARCH-ENGINE.md.

## Navigation

```
TabBar: الذكر │ المجتمع │ القرآن │ الإعدادات   (own back stack per tab; MiniPlayer above the bar)

الذكر (A1) ── Moon page (A2) · ادرس: موضوعات (A3) → topic (A4) · الضياء (A5) → station (A6) · الفرقان (قريبًا)
             تلاوة card → Reader at the right page (C3)
المجتمع ── البثوث (B1, default) → Live room (B2) → ended (B3) · upcoming live → details (B4)
          النقاش (B5) → Thread (B6) · FAB → Compose (B7) → Verse picker (B8)
          الفيديوهات (B9) · المشرفون (B10) · Sign-in sheet (B11) whenever a signed-out user acts
القرآن (C1) ── Search: while typing (C4), several words (C5), one word (C6), advanced (C7)
              Index → open a surah (C2) → reader + ayah sheet (C3) → تلاوة finished (C8)
الإعدادات (D1) ── ملفي (D3) → Grades (D4) · مجموعاتي (D5) → collection (D6) · التلاوة اليومية (D2)
                 الإدارة (H1–H13, moderators only)
Outside: widgets (E1, E2), notification player (E3), lock screen (E4), notifications (E5). Identity (G1–G4). First launch (F1).
```

## Tab 1 · الذكر

**A1**, in this order:
1. Title and the lunar night.
2. Search field.
3. MoonRow.
4. TilawaCard.
5. تذكرة: the verse and its ref only, no door or topic name.
6. Tiles with names only: ادرس، الضياء، الفرقان (dashed).
7. «وقتك مع القرآن هذا الأسبوع»: the WeekStrip and the total time.

**A2 Moon page (always dark).**
- Phase, lit %, distance, nights to the new moon, and the 30 nights.
- **«مسار القمر الليلة»**: a sky drawing facing south. It shows:
  - the horizon with الشرق / الجنوب / الغرب
  - the path from rise to set (dashed), with the part already travelled drawn solid
  - the moon at its current position with its height («الآن ، ارتفاعه ٣١°»)
  - the highest point with its angle and time
  - the rise angle at the horizon
  - under it, rise and set times with their compass bearings in degrees and words («من اتجاه ٦٨° (شرق الشمال الشرقي)»)
- «الاتجاه من فوق»: the top-down compass.
- The nightly delay bars and the coming events.
- All location values are computed on the device; without location, show «لا نعرف».

**A3 ادرس.** «موضوعات تجمع آيات القرآن في معنى واحد.» The 7 topics with verse counts. The word «أبواب» is no longer used in the UI.

**A4 Topic.** One template: summary, sections of VerseCards with the quoted words highlighted, then «كل الآيات (n آية)».

**A5 / A6 الضياء.** Unchanged.

## Tab 2 · المجتمع

**B1 البثوث (opens first; no filters)**
- LiveNowCard when a live is on: «ادخل البث والتعليقات» opens B2.
- «هذا الأسبوع» LiveRows (host, audience tag, time, «ذكّرني»).
- «كل أسبوع» schedules.

**B2 Live room**
- Top bar with the live dot, viewers and comments.
- A card: title, host, audience, topic, and «شاهد البث على تيك توك».
- The pinned verse.
- Live comments (name, grade, «مشرف» tag, VerseChips).
- CommentComposer.
- «التعليقات تُحذف عند انتهاء البث».
- Signing in is needed to comment.

**B3 Live ended**
- «انتهى البث», how long it ran, «حُذفت التعليقات مع انتهاء البث».
- Rows: «عندك سؤال لم يُجَب؟ اسأله في النقاش» and the next live with «ذكّرني».

**B4 Upcoming live details.** As in v7 (لمن، عن ماذا، المدة، يتكرر، اكتب سؤالك، ذكّرني).

**B5 النقاش**
- No live banner.
- Filters: الأحدث / بلا جواب / أسئلتي.
- QuestionCards and post cards with GradeBadges.
- FAB «اسأل أو شارك».

**B6 Thread**
- The full question: title, every verse (ranges expandable), numbered sub-questions, «مفيد», «أتابعه».
- Answers sorted by «الأكثر فائدة».
- «أفضل رد» chosen by the asker or a moderator.
- Each answer: an optional sub-question tag, text with VerseChips, attached verses, «مفيد», «ردّ».
- Replies one level deep.
- ReplyComposer (verse required for answers; can target a sub-question).

**B7 Compose (rich)**
- Type: سؤال / شارك آية / تأمّل.
- Title.
- «الآيات»: any number of single verses and ranges; add or remove.
- «الأسئلة»: numbered sub-questions; «أضف سؤالًا».
- Details with reference-to-chip.
- Moderation note; «انشر».
- Opened from an ayah sheet, that verse is pre-added.

**B8 VersePicker**
- «بالبحث»: smart search with checkboxes.
- «بالسورة والرقم»: surah, then ayah or a range.
- The «مقطع: من … إلى …» row.
- «أضف n».

**B9 الفيديوهات.** In-app YouTube player; the Quran player pauses.

**B10 المشرفون.** سؤال / بلاغ / اقتراح, with an optional verse; «رسائلك» with status.

**B11 Sign-in sheet.** Shown only when a signed-out user acts.

## Tab 3 · القرآن

**C1.** QuranSearch field with the advanced icon. Segmented السور / الأجزاء / الأحزاب. Index rows: number, name, مكية/مدنية, ayah count, start page, play. No continue card, no مجموعاتي.

**C2 Opening a surah (full-screen reader)**
- ReaderTopBar: surah ▾, «الجزء ، الحزب ، الربع».
- SurahBand: name, مكية/مدنية, ayah count, Mushaf order.
- The basmala as its own line.
- Printed page text.
- PageBar «الصفحة n من ٦٠٤».
- MiniPlayer at the bottom.
- Real example: المُلك, page 562, juz 29, hizb 57, quarter 1.

**C3 Tap an ayah**
- The **whole ayah** is selected (no word selection).
- AyahSheet: استمع، من هنا، احفظ، شارك، انسخ, «اسأل عنها في المجتمع», «في موضوعين: …».

**C4 While typing**
- Live results under the field.
- Controls row: بحث ذكي / range / + كلمة / متقدم.
- Count, the step chips, and full verses with highlights.

**C5 Several words, smart widening.** SmartLine («لم نجد العبارة كما كتبتها…»), chips «كل الصيغ ٤٢» / «كما كتبتها ٦», «ابحث بالجذر», results with every matched form highlighted.

**C6 One word.** «١٢ موضعًا في ١٢ آية». Verses only; each match is highlighted as written (عِبَادُ، عِبَادٞ، عِبَٰدُ). No forms panel.

**C7 Advanced (manual) sheet**
- «بحث ذكي» switch.
- الكلمات / صيغ الكلمة / أين / استبعد / طابق التشكيل.
- «إعادة ضبط», «اعرض n آية».

**C8 تلاوة finished.** As in v7.

## Tab 4 · الإعدادات

**D1**
- Profile card (GradeBadge, points).
- «حسابي»: مجموعاتي، منشوراتي.
- «القراءة والاستماع»: التلاوة اليومية، القارئ، الصوت دون اتصال.
- «التطبيق»: المظهر، الإشعارات، الموقع والقمر، عن التطبيق.
- «للمشرفين»: الإدارة, with a waiting count.

**D2 التلاوة اليومية.** As in v7.

**D3 ملفي**
- Avatar, name, GradeBadge.
- Points, posts and best answers.
- Grade progress and «ما الدرجات؟».
- Segmented: منشوراتي / بانتظار المراجعة / مرفوضة (with reasons).

**D4 Grades**
- The statement on what grades mean.
- Five grades with thresholds.
- How points are earned (+٥ accepted post, +١٠ best answer, +١ helpful).
- Note that moderators set the values.

**D5 / D6 مجموعاتي and a collection.** As in v7, now under الإعدادات.

## الإدارة (moderators; permissions per role)

| Code | Screen | Content | Permission |
|---|---|---|---|
| H1 | Hub | Groups: ينتظرك (المراجعة n، البلاغات n، رسائل الأعضاء n), المحتوى (البثوث والفيديو، البث الجاري، الإعلانات), الأعضاء والإعدادات (الأعضاء، النقاط والدرجات، إعدادات الإشراف، الأدوار، الآراء). Each row shows its permission. | any moderator |
| H2 | المراجعة | Queue of posts waiting; QueueCard; «اقبل» / «ارفض» → ReasonSheet + message to the author | `review` |
| H3 | البلاغات | Reported posts, replies and live comments: أبقِه، احذفه، حذّر الكاتب، أوقفه ٧ أيام | `reports` |
| H4 | البثوث والفيديو | Live form: type, title, host, TikTok link, «لمن», «عن ماذا», start/end, weekly/once, days, time zone; «ألغِ هذه المرة فقط». YouTube tab: add a video by link with its type and verse | `live.manage` |
| H5 | البث الجاري | Slow mode, signed-in only, change the pinned verse; on a comment: ثبّت، علّم كسؤال، احذف، اكتم ١٠ د | `live.moderate` |
| H6 | الأعضاء | Search; filters الكل / المشرفون / موقوفون / لهم بلاغات; rows with grade, points and a key fact | `users.manage` |
| H7 | A member | Grade, points and counts; adjust points with a reason; trust per type; role; log; suspend or ban | `users.manage` |
| H8 | النقاط والدرجات | Points per action (steppers) and grade thresholds; changes apply forward only | `points.manage` |
| H9 | إعدادات الإشراف | Review for «جديد»; automatic trust from «مشارك فاعل»; auto-hide after n reports; live comment defaults; rules text | `settings.manage` |
| H10 | الأدوار | Owner only. Roles as permission sets (مشرف، مشرف أول، new role) | owner |
| H11 | رسائل الأعضاء | Messages from «المشرفون» by kind; reply, or reply and close | `inbox` |
| H12 | إعلان جديد | Title and text; confirmation with the device count; cannot be recalled; channel «الإعلانات» | `announcements.send` |
| H13 | الآراء | Feedback from «أرسل ملاحظة»: الكل / مشكلة / يعجبني / لا يعجبني | `feedback.read` |

Every moderator action is written to the member's log and to an audit log (who, what, when).

## Outside the app

- **E1 / E2 Widgets:** the new **القرآن** widget (4×2: open at the last page, search, player), تلاوة 2×2, moon 2×2, تذكرة 4×2, المجتمع 4×2.
- **E3 Notification player, E4 lock screen, E5 notifications:** as in v7. There is a sixth channel, «الإعلانات», used by H12 and off by default.

## Not designed yet
- «أوقات التسبيح».
- الفرقان content.
