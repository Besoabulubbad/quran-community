# Screens (v9)

Every screen by id, with its release tag. R1 is designed in full in this package. Previews for each screen are in `previews/<id>/`, in light and dark, at 100%, 130% and 200% text, and at 360 and 412 dp: `light-100-360.png` … `dark-200-412.png`, plus `@2x` at 100%/360. The board is `board/index.html`.

**States.** Every screen has the shared states from X1 where they apply: loading, empty, error, offline, signed out, and permission asks. The notes below list only what is special to each screen.

## The main page and its pages (R1)

| Id | Screen | Content | Special states |
|---|---|---|---|
| H1 | Main page | «البيت», the day, حسابي (initials); MoonRow; TilawaCard and RadioCard side by side; doors المصحف، الذكر، المجتمع with one fact each; MiniPlayer while playing | First day («ابدأ» from الحزب ١); signed out («دخول», المجتمع «اقرأ الأسئلة»); offline (a line says what works; the radio needs a connection); moderator (fourth door «الإشراف» with a count, two rows); a TikTok live on (الذكر pulses «مباشر الآن على تيك توك»); 200% (doors become a list, cards stack) |
| H2 | First launch | What البيت is, choose the Mushaf style (3 styles as built), «ادخل البيت». No permissions | Back between steps; skip is not needed (2 steps) |
| H3 | Announcement | One line under the title, ×; hidden for good once dismissed | — |
| H4 | Moon page | Opens from MoonRow. Always dark. Phase, lit %, nights to the new moon, distance, the path in the sky facing south, rise and set with bearings, full moon and new moon in nights | No location: times and path show «لا نعرف» with «حدّد مدينتك» |

## Wings (R1)

| Id | Screen | Strip | Tiles | List |
|---|---|---|---|---|
| W1 | المصحف | Continue reading (surah, page, hizb) with «تابع» | البحث، الفهرس، المرتّل، مجموعاتي، التنزيلات، إعدادات القراءة | Recent pages |
| W2 | الذكر | «مباشر الآن على تيك توك» with «افتح», else the next live | تلاوة اليوم، البثوث، التذكير (R2 adds الغرف) | This week's lives with «ذكّرني» |
| W3 | المجتمع | New answers to my questions | اسأل، اسأل المشرفين، أسئلتي، القواعد، رأيك | Latest questions |

## المصحف (R1)

| Id | Screen | Notes |
|---|---|---|
| Q1 | Index | السور / الأجزاء / الأحزاب, a filter field; surah rows: name, مكية/مدنية, ayahs, page, play |
| Q2 | Reader | The printed page; ReaderBars and PageBar; tap to hide and show the bars |
| Q3 | Ayah bar (as built) | Tap selects, long press extends; استمع، احفظ، شارك، انسخ، المزيد; beside the selection, never over it |
| Q4 | «المزيد» sheet | دراسة الآية، الموضوعات، آيات قريبة، اسأل عنها |
| Q5 | Reading settings (as built) | Mushaf style, margins, page colour, theme; font download progress; Wi-Fi only |
| Q6 | Search | One field; results while typing; full verses with highlights; SmartLine and step chips (SEARCH-ENGINE.md stands) |
| Q7 | Advanced options | Under the field, closed by default: smart switch, words, forms, range, exclude, reset, «اعرض n» |
| Q8 | Ayah study, word study, surah overview, related verses | One layout: the verse, then a segmented control (الكلمات / آيات قريبة / الموضوعات). Words in the Quran font; roots labelled «من اللغة» |
| Q9 | Collections and a collection | On the device, no sign-in; drag to order; private note |

## Players (R1)

| Id | Screen | Notes |
|---|---|---|
| P1 | Mini player | Radio (stop) or Mushaf (previous, pause, next); on every screen while playing |
| P2 | Full player (as built) | Scope, repeat, speed, sleep timer, reciter |
| P3 | Downloads | Per surah, storage, remove, download all; follows the Wi-Fi rule |
| P4 | Radio stations | New: the dial, «على الهواء», the station list. علي جابر first |

## الذكر (R1; R2 adds L2–L12)

| Id | Screen | Notes |
|---|---|---|
| T1 | تلاوة اليوم | The ring (150), «الحزب n», «تابع من الصفحة n»; reminders after sunrise and after sunset (computed on the device); daily amount. Finished: «أتممت تلاوة اليوم» and tomorrow's start |
| L1 | البثوث on TikTok | Live-now card with «افتح في تيك توك»; this week with «ذكّرني»; weekly |

## المجتمع and حسابي (R1)

| Id | Screen | Notes |
|---|---|---|
| C1 | الأسئلة | الأحدث / بلا جواب / أسئلتي; QuestionCards; «اسأل» |
| C2 | Thread | Verses, sub-questions, answers by «الأكثر فائدة», «أفضل رد», «مفيد», replies, TrustMark |
| C3 | Ask | Title, verses (picker or typed reference), numbered questions; reviewed before it appears |
| C4 | «اسأل المشرفين» and my messages | سؤال / بلاغ / اقتراح; optional verse; status per message |
| C5 | Report and block | One sheet from ⋯; reasons; block is silent |
| C6 | House rules | Before the first post, accepted once |
| C7 | A member's page | Initials, TrustMark, questions and answers, «احجب» |
| C8 | «رأيك» | Kind, text, optional device info |
| A1 | حسابي | Profile card; أسئلتي، رسائلي، مجموعاتي، المحجوبون; settings rows; sign out; delete account |
| A2 | Sign-in sheet | Google and Apple; only when writing |
| A3 | Notifications | التذكير، أجوبة أسئلتي، البثوث، الإعلانات |
| A4 | Privacy | Analytics consent (off); what we collect; download my data |
| A5 | About | The name's verse (البقرة ١٢٥, whole); who we are, rules and charter, sources, licence |
| A6 | Delete account | What goes and what stays; delete my posts too (optional); 30 days |

## الإشراف (R1)

| Id | Screen | Notes |
|---|---|---|
| M1 | الإشراف | What waits (review, reports, messages) and the house sections |
| M2 | Review queue | Accept; reject with reasons and a message |
| M3 | Reports | Keep, delete, warn, suspend 7 days |
| M4 | Members and a member | Counts, trust (shows the TrustMark), role, log, suspend, ban. No points |
| M5 | Messages from members | Reply; reply and close |
| M6 | Announcement | Notification and optional main-page line; confirm with device count |
| M7 | Feedback | Filter by kind |
| M8 | Live schedule | TikTok lives: title, host, link, type, audience, day and time, weekly |
| M9 | Roles (owner) | Permission sets; R2 adds roles scoped to a حلقة, R3 the meals coordinator |
| M10 | Moderation settings | New-member review, manual trust, auto-hide after n reports, rules text, wings on and off |

## Shared
| Id | Screen | Notes |
|---|---|---|
| X1 | Shared states | Loading, empty, offline, error, signed out, permission ask |

## Next stages (not designed in this package)
- **R2:** L2–L12 (الغرف, sessions with two phases and a stage, host bar, حلقة pages, applying, حلقتي), M11–M12, D1 desktop windows, the live widget (designed in the assets), the TikTok frame.
- **R3:** W4, G1–G2, F1–F5.
- **R4:** W5 the study room, S2–S4, S6.
