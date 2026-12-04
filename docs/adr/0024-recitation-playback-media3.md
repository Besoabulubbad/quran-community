# 0024 — Recitation playback: Media3 behind a media session on Android, AVPlayer on iOS

- **Status:** accepted
- **Date:** 2026-12-04
- **Deciders:** Mohammad Abu Lubad ("Build now, I do steps later"), Claude
- **Tags:** audio, android, ios, dependencies
- **Builds on:** [0007](0007-recitation-audio-quran-foundation.md) (where recitation comes from)

## Context and problem statement

Listening (design v8 MushafPlay) plays one file per surah and follows each ayah's timestamps:
- «استمع» plays one ayah;
- «من هنا» plays from an ayah onwards, surah after surah;
- repeat, speed, and the playing ayah lit on the page.

A recitation must carry on with the screen off or the app in the background, with media controls on the lock screen and in the notification. Android needs a player library for this; iOS has AVPlayer.

## Decision

- **Android: AndroidX Media3 1.11.1.** New dependency, added in `gradle/libs.versions.toml`.
  - **Modules:** `media3-exoplayer`, `media3-session` and `media3-common`.
  - **The service:** `PlaybackService` is a `MediaSessionService` holding an ExoPlayer, with speech audio attributes. It pauses when headphones are pulled.
  - **The app's side:** the app talks to the service through a `MediaController`, so the system draws the media notification and lock-screen controls.
  - **The manifest** of `core:audio` declares the service (`foregroundServiceType="mediaPlayback"`) with `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`.
- **iOS: AVPlayer** under the playback audio session. Lock-screen controls (`MPRemoteCommandCenter`) come when iOS is distributed (ADR 0010).
- **`RecitationPlayer`** in `core:audio`'s common code does everything else, over a small `AudioEngine` interface: scope, the ayah being recited, repeat, speed, skipping, and the next surah. It is tested with a fake engine.
- **Where recitation comes from:** a `RecitationSource`. Until the proxy of ADR 0007 is deployed (which needs the owner's Firebase project and the Quran Foundation secret in Secret Manager), the source reports listening as not available yet. Nothing in the app holds or fetches the secret.

## Consequences

- Good: background playback and media controls on Android come from Media3's media session.
- Good: the player's logic is platform-free and tested.
- Neutral: the app gains a foreground media service. It stops itself when a paused recitation's app is swiped away.
- To do: Content Sync, surah downloads, and the proxy function itself (Phase 8 with the backend).
