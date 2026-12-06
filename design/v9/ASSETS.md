# البيت: assets (v9)

Everything outside the screens: the mark, app icons, splash, widgets, shortcuts, the notification player, notifications and the store. All values come from `tokens.json`. All Arabic text is in `COPY.md`.

## 1. The mark

An arched door with its threshold. It is the same shape as the doors on the main page.

- **Master:** `brand/svg/mark.svg`, on a 108 grid. Strokes are 7 (outer arch and threshold) and 5 (inner arch), with round caps. Colour comes from `currentColor`.
- **Safe area:** the mark sits inside the 66-wide circle of Android adaptive icons (scaled 0.86 around the centre).
- **Minimum size:** 16 px. The same drawing at every size; never thin the strokes.
- **Colour pairs:**
  - black on `#F2B705` (app icon)
  - black on `#F2B705` (light splash)
  - `#FFD43B` on `#0B0B0C` (dark splash, iOS dark icon)
  - white on transparent (notification icon)
- **Never:** Quran words, «الله», mosque or Kaaba shapes, gradients, shadows, outlines, rotation.
- **Lockup:** the mark and «البيت» (IBM Plex Sans Arabic 500), the mark on the start side. Used only in the stores and in «عن البيت». Files: `brand/png/lockup-light.png`, `brand/png/lockup-dark.png`.

## 2. App icon and splash

| Asset | Spec | File |
|---|---|---|
| Android adaptive icon | Background `#F2B705`; foreground = black mark; monochrome layer for themed icons | `brand/android/res/mipmap-anydpi-v26/ic_launcher.xml`, `drawable/ic_launcher_foreground.xml`, `drawable/ic_launcher_monochrome.xml`, `values/brand_colors.xml` |
| Android splash (12+) | Background `#F2B705` (night `#0B0B0C`); the mark in `#0B0B0C` (night `#FFD43B`); no name, no animation | `values/splash.xml`, `drawable/splash_mark.xml`, `values-night/brand_colors.xml` |
| Notification small icon | White mark, 24 dp | `drawable/ic_stat_bayt.xml` |
| iOS icon | 1024 px light, dark and tinted | `brand/png/ios-1024.png`, `ios-1024-dark.png`, `ios-1024-tinted.png` |
| iOS launch screen | `bg` colour with the mark at 96 pt in `accent`, centred | From `brand/svg/splash-light.svg` / `splash-dark.svg` |
| Store icon | 512 px square (the store rounds it) | `store/play-512.png` |

Never bake rounded corners into the Android foreground or the iOS 1024 file.

## 3. Widgets

Android: Jetpack Glance. iOS: WidgetKit.

Every widget follows the phone's theme with the light or dark tokens. They use radius 24 and padding 12, with no logos (except the small mark in the المصحف widget). Each widget opens exactly one place.

| Widget | Android | iOS | Shows | Actions |
|---|---|---|---|---|
| تلاوة اليوم | 2×2 | Small; lock-screen circle | «تلاوة اليوم», the ring of today's hizb (10 dots, filled in `accent` from the top, running in the reading direction), «٣/١٠», «الحزب ٣» | Tap → the reader at the right page of today's hizb |
| إذاعة القرآن | 2×2 | Small; lock-screen circle | «إذاعة القرآن» with the on-air dot (`accent` when playing, `line` when stopped), the dial with play or stop, the station (reciter) | Dial → play or stop without opening the app; station name → the station list |
| المصحف | 4×2 | Medium | The mark, «المصحف», «آخر قراءة: surah ، الصفحة n», «تابع»; a search pill; the Mushaf recitation row (ayah, reciter, previous, play or pause, next) | «تابع» → the last page; search → search with the keyboard open; the player row acts without opening the app |
| Live (R2) | 4×2 | Medium | «مباشر الآن ، n يستمعون» or the next session; the حلقة's initials, name, language, phase and page; «انضم» | «انضم» → the session |

**iOS lock screen:** three circular widgets: today's ring, the radio dial, and search. The system tints them.

**Refresh:** at most every 30 minutes, at midnight and at sunrise (تلاوة), and whenever the app writes new data. The radio and live states update through the player session, not by polling.

## 4. Shortcuts (long press on the icon)

1. «ابحث في القرآن» → search with the keyboard open
2. «تابع القراءة» → the last Mushaf page
3. «تلاوة اليوم» → today's hizb
4. «شغّل الإذاعة» → starts the last radio station and opens the main page

Back from any of them leads to its wing, then the main page.

## 5. Notification player and lock screen

Android: Media3 `MediaSession`. iOS: `MPNowPlayingInfoCenter` and `MPRemoteCommandCenter`. Only one source plays at a time; starting one stops the other.

| | The radio | The Mushaf recitation |
|---|---|---|
| Title | «إذاعة القرآن ، reciter» | «surah ، الآية n» |
| Subtitle | «الآن: سورة …» | «المصحف المرتّل ، reciter» |
| Artwork | 56 dp, white: the surah name (`subhead`) and «الإذاعة» (`caption`) | Same, with the ayah number |
| Collapsed actions | Previous station, stop, next station | Previous ayah, play or pause, next ayah |
| Expanded | «على الهواء» with the dot; no progress bar (it is a broadcast) | The ayah progress; repeat and speed as custom actions |
| Headphones and car | Next and previous = station | Next and previous = ayah |

A live session (R2) uses the same notification: the حلقة's name, the phase (تلاوة / استراحة), and leave.

## 6. Notifications

Channels, each with one switch in A3 and quiet by default:

| Channel | Default | When | Action |
|---|---|---|---|
| التذكير | Off until the user turns it on in تلاوة اليوم | Morning (after sunrise) and evening (after sunset), only if today's hizb is unfinished. At most one of each a day | «اقرأ الآن», «بعد ساعة» |
| أجوبة أسئلتي | Asked the first time the user posts | A new answer, or their question published | «اعرض» |
| البثوث | Asked when the user taps «ذكّرني» | 15 minutes before a live they chose | «افتح تيك توك» (R1), «انضم» (R2) |
| الإعلانات | Off | Owner announcements | none |
| وجبات في منطقتي (R3) | Off | A verified request in the chosen area | «اعرض» |
| التشغيل | On (system) | While the radio or the recitation plays | the player |

Copy states facts and offers one action: no exclamation marks, no guilt, no streaks.

## 7. Store

| Asset | Spec | File |
|---|---|---|
| Screenshots | 5 phone screenshots, Arabic caption on top, white or black, no frames, ratings or claims. 1080×1920 (Play); render the same layouts at 1290×2796 for the App Store | `store/screenshot-1…5-1080x1920.png` |
| Feature graphic | 1024×500: the icon, «البيت», «القرآن والتلاوة والإذاعة ، في بيت هادئ» | `store/feature-1024x500.png` |
| Icon | 512×512 | `store/play-512.png` |
| Texts | Name, subtitle, short and long description | `COPY.md` §Store |

The screenshots show:
1. The main page
2. The printed Mushaf with the ayah bar
3. A question with its best answer
4. The Moon page
5. The main page in dark

They use only real verses and example names.
