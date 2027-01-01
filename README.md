<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="VYRA Music Logo" width="112" height="112" />

# VYRA Music

**Modern Android music player powered by Kotlin, Jetpack Compose, Material 3 & customizable design systems.**

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20VYRA%20Music%20APK-FF1E38?style=for-the-badge&logo=android&logoColor=white)](https://github.com/jayanth36951/VYRA-MUSIC/releases/latest)
[![Releases](https://img.shields.io/github/v/release/jayanth36951/VYRA-MUSIC?style=for-the-badge&color=8B5CF6&label=Latest%20Release)](https://github.com/jayanth36951/VYRA-MUSIC/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-34D399?style=for-the-badge&logo=android&logoColor=white)](#compatibility)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-22D3EE?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)

</div>

---

## Download VYRA Music

> **[DOWNLOAD LATEST VYRA MUSIC APK](https://github.com/jayanth36951/VYRA-MUSIC/releases/latest)**

> **First Release Status:** No public signed release APK has been published yet. To publish the first official release (`v1.0.0`), configure the repository's signing secrets (`KEYSTORE_BASE64`, `KEY_ALIAS`, `KEY_PASSWORD`, `STORE_PASSWORD`) and push a version tag (see [Publishing Releases](#publishing-releases-maintainers)).

All official builds are distributed exclusively from [GitHub Releases](https://github.com/jayanth36951/VYRA-MUSIC/releases) with:
- Signed Universal APK (`vyra-music-<tag>-universal.apk`)
- SHA-256 checksum file (`*.sha256`)
- Release metadata (`release.json`) containing `versionCode`, `versionName`, `minSdk`, and `sha256`

---

## Features

### Music Player & Audio Engine
- High-quality background playback powered by **Media3 / ExoPlayer**
- Full-screen player, mini-player, lock-screen, notification, headphone, and Bluetooth controls
- Smooth skip transitions, crossfade / Smart Mix engine, queue management, shuffle, repeat, and playback speed
- USB DAC bit-perfect audio module (`:usbaudio`) and parametric EQ / DSP (`:dsp-core`, `:audio-dsp`)
- Multi-source synced lyrics (`:lyrics`, `:lrclib`, `:betterlyrics`, `:paxsenixlyrics`, `:kugou`, `:simpmusic`, `:youlyplus`)

### VYRA AI Hub 2.0
- Animated AI Orb hero card with time-aware greeting and honest provider status
- **For You (Recommendations):** Real listening-history-powered picks with explanations, Play, Queue, and Like actions
- **My Music DNA:** Local stats from your Room database (plays, listening minutes, unique artists, diversity %, time-of-day chart, top artists/songs, reset exclusions)
- **Create from Taste 2.0:** Mood, Genre/Language, and Listening Style filters, song count & discovery sliders, powered locally by `LocalTasteEngine` (works offline without an API key) or your own AI provider key
- **AI Music Assistant:** Real catalog search with Play/Queue cards, opt-in history privacy toggle, and clear chat
- **AI Settings:** Bring your own OpenRouter or compatible API key (no API keys are hardcoded or bundled)

### Local Music & Spotify Separation
- Dedicated **Local Music** destination (songs, albums, artists, playlists, folders, genres, liked, downloaded, cached, history, stats)
- Separate **Spotify** library destination (zero mixing with local files; authenticates using your own Spotify session)

### VYRA SYNC (Listen Together 2.0)
- Real-time listening rooms built on the existing WebSocket backend
- Create & Join Room flows with room codes, invite links, privacy options, shared queue, host moderation, live chat shortcut, and local reactions

### VYRA Customize Studio (47 Themes)
- **47 distinct theme presets** across **8 design systems**: Radio Studio, iPhone Experience, Nothing Monochrome, Hacker Terminal / Cyber Security, Pink Aesthetic, Dark Luxury, Glassmorphism, and Minimal Classic
- Live interactive preview, Theme Mode bar (**Dark · Light · System · AMOLED · Dynamic**), 8 official accent swatches + HSL/Hex Custom Color Picker, Animation Level controls (**Off · Subtle · Balanced · Expressive**), Apply/Cancel staging, Favorites, Recently Used, Search, Dynamic Album-Art Color Engine, and JSON Import/Export

### VYRA Icon Studio (36 Real Launcher Icons)
- **36 unique adaptive launcher icons** using Android `activity-alias` switching (persisted across restarts)
- Categories include **Movie Heroes**, **Movie Heroines**, **Cartoon**, **Anime**, **Puppies & Pets**, **Flowers & Nature**, **Aesthetic**, **Premium Music**, and **Special Collections** (original, copyright-safe artwork)
- Search, Favourites, Recently Used, New Arrivals, responsive 2/3-column grid, and live preview

### Startup Animation & In-App Update Center
- Native, offline 5.0-second Jetpack Compose Holographic 3D App Logo startup animation (with interactive drag-to-tilt parallax, tap/back skip, and 6.5s safety timeout)
- **VYRA Update Center:** Queries GitHub Releases API (`jayanth36951/VYRA-MUSIC`), validates `versionCode`, ABI, `minSdk`, SHA-256 checksum, package name, and signing certificate before launching Android's package installer
- Automatic startup check (6-hour cached interval) with deduplicated update notifications, Wi-Fi-only toggle, Stable/Beta channel selector, and WorkManager download progress & cancellation

---

## Installation Instructions

1. Open [Releases → Latest](https://github.com/jayanth36951/VYRA-MUSIC/releases/latest) on your Android device.
2. Download the signed `vyra-music-<version>-universal.apk` file.
3. Tap the downloaded APK file.
4. If prompted, allow **"Install unknown apps"** for your browser or file manager.
5. Confirm **Install** and launch **VYRA Music**.

### Updating Without Losing Data
- Open **Settings → Update Center** inside VYRA Music and tap **Check for Updates**.
- If a newer signed release is available, tap **Download Update** → **Install Update**.
- **Do not uninstall** your existing installation. Updating with the same `applicationId` and signing certificate preserves all playlists, downloads, listening history, and settings.

---

## Compatibility

| Requirement | Value |
|---|---|
| Minimum Android Version | **Android 8.0 (API 26)** |
| Target SDK | **Android 16 (API 36)** |
| Compile SDK | **API 37** |
| Architecture | Universal (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) |
| Build Tooling | Gradle 9.x · AGP 9.x · JDK 21 · NDK `28.2.13676358` |

> **Verified on:** Android 17 (API 37) emulator (`sdk_gphone16k_x86_64`). Multi-device physical QA is recommended before broad distribution.

---

## Privacy & Security

- **Zero hardcoded secrets:** No signing keys, passwords, or private AI API keys are stored in source control.
- **No telemetry sent to GitHub:** Update checks only call GitHub's public Releases API (`https://api.github.com/repos/jayanth36951/VYRA-MUSIC/releases/latest`). Listening history is never sent to GitHub.
- **Strict APK verification:** Downloaded updates are verified over HTTPS against a trusted-host allowlist (`github.com`, `api.github.com`, `objects.githubusercontent.com`, `release-assets.githubusercontent.com`), SHA-256 checksum, package name, higher `versionCode`, and matching signing certificate.
- **Safe installation:** VYRA never attempts silent installation or bypasses Android's package installer confirmation.

---

## Troubleshooting

- **"App not installed" / signature conflict:** Make sure you did not switch between a debug APK and a signed release APK. Only APKs signed with the same certificate can upgrade in place.
- **"Install unknown apps" prompt:** Open Android Settings → Apps → Special app access → Install unknown apps → enable for **VYRA Music**, then return to Update Center.
- **"No compatible release found":** Verify a published non-draft release exists on [GitHub Releases](https://github.com/jayanth36951/VYRA-MUSIC/releases) containing a signed Universal GMS APK.
- **GitHub API rate limit:** GitHub limits unauthenticated checks per IP. Wait and tap **Check for Updates** later.

---

## Publishing Releases (Maintainers)

Automated releases run via [`.github/workflows/android-release.yml`](.github/workflows/android-release.yml).

1. Add these **Repository Secrets** under *Settings → Secrets and variables → Actions*:
   - `KEYSTORE_BASE64` — Base64-encoded release `.jks` / `.keystore` file
   - `STORE_PASSWORD` — Keystore password
   - `KEY_ALIAS` — Signing key alias
   - `KEY_PASSWORD` — Signing key password
2. Bump `versionCode` (strictly higher than previous release) and `versionName` in `app/build.gradle.kts`.
3. Commit your changes and push a semantic version tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
4. GitHub Actions will automatically run unit tests, compile, run lint, build the signed release APK, verify its signature with `apksigner`, generate `.sha256` & `release.json`, upload workflow artifacts, and publish the GitHub Release.

> Never commit `.jks` / `.keystore` files or passwords. Unsigned or missing-secret release builds intentionally fail instead of publishing insecure APKs.

---

## Developer & Support

- **Source Repository:** [github.com/jayanth36951/VYRA-MUSIC](https://github.com/jayanth36951/VYRA-MUSIC)
- **Developer:** [jayanth36951](https://github.com/jayanth36951) (`nikk21`)
- **Report a Bug:** [Open an Issue](https://github.com/jayanth36951/VYRA-MUSIC/issues/new)
- **Support Development (Optional):** **Buy Me a Coffee** is available inside the app (*Settings → Buy Me a Coffee*) with UPI ID `jayanth121@ptyes`.

---

## Tech Stack & Credits

Built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Hilt**, **Room**, **DataStore**, **WorkManager**, **Media3 / ExoPlayer**, and **Ktor / OkHttp**.

VYRA Music builds on and preserves legal open-source license and attribution notices from upstream projects including Echo Music, Metrolist, SimpMusic, ArchiveTune, BetterLyrics, LRCLIB, KuGou, and Media3.
