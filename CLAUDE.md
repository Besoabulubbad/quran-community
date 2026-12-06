# CLAUDE.md: working in البيت

This file is the contract between the codebase and any AI agent (Claude Code, the PR-review action, or a contributor's assistant). Read it fully before changing anything. Humans: it is also the shortest accurate summary of how this repo works.

## What this is

«البيت» (codename `qurancommunity`, ADR 0021, ADR 0026) is a non-profit, source-available (PolyForm Noncommercial, ADR 0030), **Arabic-only, Quran-only** Kotlin Multiplatform app with one shared Compose Multiplatform UI (Android first; iOS is built, not distributed). It opens on a courtyard of wings (ADR 0026): المصحف (the printed-page Mushaf, search and study tools), الذكر (the daily hizb, recitation, lives, and from R2 the حلقات live rooms, ADR 0027), المجتمع (a moderated community), and later giving and meals (ADR 0029) and a study room (الضياء, الفرقان, the moon). Release order and gates are in docs/plan.md. It is a production app used by real people: the bar is [docs/guides/quality-bar.md](docs/guides/quality-bar.md).

## Before you change anything

1. Read [docs/plan.md](docs/plan.md) and the ADR index [docs/adr/README.md](docs/adr/README.md). Accepted ADRs are binding; if a change contradicts one, stop and propose a superseding ADR.
2. Read the design: v9 for release 1 in `design/v9/` (`DESIGN-SYSTEM.md`, `SCREENS.md`, `COPY.md`, ADR 0032) and its brief `design/BRIEF-v9.md`; v8 (ADR 0018, ADR 0022) until the token migration lands: `design/DESIGN-SYSTEM.md` (strict), `design/SCREENS.md`, `design/SEARCH-ENGINE.md`, `design/DECISIONS.md`, `design/UX-STRATEGY.md`, `design/ICONS.md`, `design/COPY.md`, and our per-screen decisions in [docs/specs/screens.md](docs/specs/screens.md). The design is the UI; product decisions in the ADRs win over it (ADR 0018–0022). The design wins over screenshots; data wins over both.
3. For any library, follow its **official documentation for the version pinned** in `gradle/libs.versions.toml`. Use Context7 (`.mcp.json`) for version-exact docs. Do not rely on memory for APIs.

## Non-negotiable rules

- **Search is proven, not sampled.** Any change to the search, `docs/specs/search-rules.md`, the Quran sources or the database build runs the whole-Quran proofs locally (`-PsearchProof=true`) with 0 problems, and the PR says so. They do not run on GitHub (owner, 2026-12-02).
- **Quran text only from the verse data.** Never type, paraphrase or truncate a verse. A quote appears only with its full verse. Every quote and highlight is placed by its word range and checked by a build-time test; a broken quote fails the build.
- **The Quran is the only source.** No hadith, tafsir, or people cited as authorities. Three labelled levels: the text, «من اللغة», «تأمّل» (DESIGN §1).
- **Tokens by name only.** No raw `dp`/`sp`, `Color(0x…)`, `TextStyle(` or durations outside `core:designsystem`. A value missing from `design/tokens.json` is a question for the designer, never an invented token.
- **Material stays inside `core:designsystem`.** Screens compose the design system's components and never restyle them.
- **Arabic, right to left.** Start/end, never left/right. Arabic-Indic digits. «،» separates meta parts, never «·». Copy follows `design/COPY.md` and DESIGN §8: no exclamation marks, no emoji, no guilt, no streaks.
- **Every screen models every state** (content, loading, empty, error, offline, no-location, signed-out, each permission) exhaustively.
- **Privacy.** Analytics only through the allow-listed wrapper and only events in [docs/analytics/tracking-plan.md](docs/analytics/tracking-plan.md), after consent (ADR 0008). No personal data in events or logs. Never add an SDK that sends data without an ADR.
- **Security.** Firestore rules and Cloud Functions enforce permissions; the client only shows or hides controls (ADR 0006). No secret in the repo or the APK: the Quran Foundation secret lives only in Firebase Secret Manager (ADR 0007); the signing key only in GitHub Actions secrets.

## Commands

```bash
./gradlew :app:android:assembleDirectDebug            # the APK handed out (flavour `direct`, ADR 0010)
./gradlew :app:android:assemblePlayDebug              # the future Play build (no self-update)
./gradlew detekt                                      # static analysis
./gradlew :app:shared:linkDebugFrameworkIosSimulatorArm64   # iOS framework (needs Xcode)
./gradlew check buildHealth                           # what CI runs on every PR (.github/workflows/pr.yml)
./gradlew :core:quran:testAndroidHostTest -PsearchProof=true   # the whole-Quran search proofs (not run on GitHub)
```

Convention plugins live in `build-logic/` (`qurancommunity.*`); versions in `gradle/libs.versions.toml`.

## Conventions

- Kotlin official style; detekt is the single linter (from Phase 1).
- Package root `app.qurancommunity` (ADR 0021). Modules per ADR 0011.
- Conventional Commits (`feat(mushaf): …`); scope = module name without `feature:`/`core:`. Agent-authored commits carry a `Co-Authored-By` trailer.
- Every PR that adds or changes a screen meets the quality bar and states which design screen it implements.

## Documentation duties

- New library, pattern or reversal of a decision → an ADR (`docs/adr/`, copy `0000-template.md`).
- Per-screen behaviour agreed with the owner → `docs/specs/screens.md`.
- Anything the design does not cover → `docs/design-requests.md`, never an invented answer.
- New third-party asset → `THIRD_PARTY.md` and the in-app «مصادر النص والصوت».
- New analytics event → the tracking plan, reviewed by the `analytics-analyst` agent.

## Do not

- Do not reuse code from quran_android (GPL-3.0); behaviour reference only.
- Do not commit secrets, `local.properties`, keystores or service-account files.
- Do not record new screenshot baselines to make CI pass without a reviewed visual change.
