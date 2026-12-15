<div align="center">
  <img src="docs/banner.svg" alt="YT Downloader — Save the sound. Keep it forever." width="100%" />

  <h3>Save the sound. Keep it forever.</h3>

  <p>A premium, AMOLED-first YouTube audio downloader for Android.<br/>
  Paste a link or browse inside the app, pick a format, and the track lands in a beautiful offline library.</p>

  <p>
    <img alt="Android 9+" src="https://img.shields.io/badge/Android-9%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
    <img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL%20v3-A42E2B?style=for-the-badge&logo=gnu&logoColor=white" />
  </p>

  <p>
    <a href="https://github.com/Hemal0651/yt-downloader/releases/latest">
      <img alt="Latest release" src="https://img.shields.io/github/v/release/Hemal0651/yt-downloader?style=for-the-badge&color=FF5263" />
    </a>
    <a href="https://github.com/Hemal0651/yt-downloader/releases">
      <img alt="Downloads" src="https://img.shields.io/github/downloads/Hemal0651/yt-downloader/total?style=for-the-badge&color=FF5263" />
    </a>
    <a href="https://github.com/Hemal0651/yt-downloader/stargazers">
      <img alt="Stars" src="https://img.shields.io/github/stars/Hemal0651/yt-downloader?style=for-the-badge&color=FF5263" />
    </a>
  </p>

  <p>
    <a href="https://github.com/Hemal0651/yt-downloader/releases/latest/download/YTDownloader-1.0.2-arm64-v8a.apk"><strong>Download APK</strong></a>
    &nbsp;·&nbsp;
    <a href="#screenshots">Screenshots</a>
    &nbsp;·&nbsp;
    <a href="#build-from-source">Build from source</a>
    &nbsp;·&nbsp;
    <a href="#contributing">Contributing</a>
  </p>
</div>

---

## Screenshots

<p align="center">
  <em>Home, link preview, download options and the library — light theme</em>
</p>
<p align="center">
  <img src="docs/screenshots/home-light.png" width="23%" alt="Home screen in light mode" />
  <img src="docs/screenshots/home-preview-light.png" width="23%" alt="Link preview in light mode" />
  <img src="docs/screenshots/download-sheet-light.png" width="23%" alt="Download options sheet" />
  <img src="docs/screenshots/library-light.png" width="23%" alt="Offline library" />
</p>
<p align="center">
  <img src="docs/screenshots/player-light.png" width="31%" alt="Now playing in light mode" />
  <img src="docs/screenshots/browse-light.png" width="31%" alt="Built-in YouTube browser" />
  <img src="docs/screenshots/settings-light.png" width="31%" alt="Appearance and audio settings" />
</p>
<p align="center">
  <em>Dark theme — home, now playing and settings</em>
</p>
<p align="center">
  <img src="docs/screenshots/home-dark.png" width="31%" alt="Home screen in dark mode" />
  <img src="docs/screenshots/player-dark.png" width="31%" alt="Now playing in dark mode" />
  <img src="docs/screenshots/settings-dark.png" width="31%" alt="Settings in dark mode" />
</p>

## Why YT Downloader

Most YouTube downloaders feel like utilities: a form, a progress bar, and a folder full of files. YT Downloader treats the result like a music app — artwork, a real library, a floating player and a now-playing screen worth looking at.

- **Two first-class themes.** A true-black AMOLED palette and a warm paper light palette, plus System mode. The built-in browser follows the same choice.
- **Fast where it matters.** The download sheet opens instantly from the page you are already on; rich metadata loads in the background. Extraction uses a JS-challenge-free yt-dlp client for quick, reliable starts.
- **Designed, not skinned.** Space Grotesk and Manrope typography, a coral accent, vinyl and waveform artwork, hairline borders and flat floating surfaces.
- **No duplicates, no dead ends.** A track already saved or downloading is recognized by video ID, with a clear state instead of a second copy.

## Features

### Capture

- Paste a link on Home or share directly from the YouTube app (share sheet support).
- Instant preview: title, uploader and artwork arrive first, duration and details in the background.
- Built-in browser: a tuned mobile YouTube WebView with a floating **Download Audio** action for videos, Shorts and playlists.

### Formats and quality

- **MP3, M4A, AAC, Opus, WAV, FLAC.**
- Quality presets: Best / Original, 320 kbps, 256 kbps.
- Background downloads in a foreground service with progress, cancel, share and delete.

### Library and playback

- Persistent offline library with artwork, uploader, size and format badge.
- **Floating mini player** that never cuts the list: rows scroll behind it and can clear it.
- **Full-screen now playing** with a spinning vinyl, breathing glow, live waveform, seek bar and prev/next.
- **Background playback** through a Media3 `MediaSessionService`, with notification and lock-screen controls that keep working when the app is closed.
- ExoPlayer (Media3) playback, resumable across app restarts.

### Experience

- **Update check** in Settings against the latest GitHub release, with a one-tap jump to the release page.
- Keyboard-aware "Downloading" / "Downloaded" snackbars with an optional jump to the Library.
- Theme and library persist across restarts.
- Duplicate protection by video ID and song title (browser links, short links, pasted URLs and the same track re-uploaded by another channel all match).
- System, Light and Dark theme modes with matching status bar treatment.

## Download

| Build | Architecture | Approx. size | Link |
| :--- | :--- | :--- | :--- |
| Stable 1.0.2 | `arm64-v8a` | 57 MB | [Download](https://github.com/Hemal0651/yt-downloader/releases/latest/download/YTDownloader-1.0.2-arm64-v8a.apk) |
| Stable 1.0.2 | `armeabi-v7a` | 51 MB | [Download](https://github.com/Hemal0651/yt-downloader/releases/latest/download/YTDownloader-1.0.2-armeabi-v7a.apk) |
| Debug 1.0.2 | `arm64-v8a` | 126 MB | [Download](https://github.com/Hemal0651/yt-downloader/releases/latest/download/YTDownloader-1.0.2-debug-arm64-v8a.apk) |
| Debug 1.0.2 | `armeabi-v7a` | 119 MB | [Download](https://github.com/Hemal0651/yt-downloader/releases/latest/download/YTDownloader-1.0.2-debug-armeabi-v7a.apk) |

Requirements: **Android 9 (API 28)** or newer.

> Release builds are minified with R8 and signed with the debug keystore so they install without extra setup. That also means they cannot receive Play Store-style updates; install new versions over the old ones.

See [CHANGELOG.md](CHANGELOG.md) for the version history.

## Build from source

**Requirements**

- JDK 17+
- Android SDK with platform **37** and build-tools
- `local.properties` with `sdk.dir=...` (Android Studio writes this for you)

```bash
git clone https://github.com/Hemal0651/yt-downloader.git
cd yt-downloader
./gradlew assembleDebug
```

APKs are split per ABI:

```text
app/build/outputs/apk/debug/app-arm64-v8a-debug.apk
app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk
```

Release build (debug-signed):

```bash
./gradlew assembleRelease
```

## Architecture

```mermaid
flowchart LR
    subgraph UI
        HOME[Home<br/>paste or share] --> SHEET[Format &amp; quality<br/>bottom sheet]
        WEB[Built-in browser<br/>floating action] --> SHEET
        LIB[Library] --> MINI[Floating mini player]
        MINI --> PLAYER[Now playing]
    end

    SHEET --> REPO[(DownloadRepository<br/>StateFlow + prefs)]
    REPO --> SERVICE[Foreground<br/>DownloadService]
    SERVICE --> ENGINE[yt-dlp + FFmpeg]
    ENGINE --> FILE[Music/YTDownloader]
    FILE --> LIB
    REPO --> MINI
    PLAYER --> EXO[ExoPlayer]
```

```text
app/src/main/java/com/phantomstudio/ytdown/
├─ MainActivity.kt / YTDownloaderApp.kt
├─ engine/         yt-dlp bridge, oEmbed metadata, extraction strategy
├─ repository/     DownloadRepository: StateFlow state + disk persistence
├─ service/        DownloadService: foreground queue, progress, notifications
├─ model/          DownloadItem, AudioContainer, AudioBitrate, VideoMetadata
├─ ui/
│  ├─ navigation/  Scaffold, bottom bar, download snackbars
│  ├─ screens/     Home (LinkDownloader), Browser, Library, Settings
│  ├─ components/  NowPlayingPlayer, AudioFormatBottomSheet, heroes, cards
│  └─ theme/       Dynamic palette, typography, ThemePreferences
└─ util/           yt-dlp initializer and helpers
```

## Tech stack

| Layer | Choice |
| :--- | :--- |
| Language | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3, custom design system |
| Navigation | Navigation Compose |
| Media | Media3 ExoPlayer |
| Images | Coil |
| Download engine | yt-dlp + FFmpeg via youtubedl-android, NewPipe Extractor |
| Build | AGP 9, Gradle 9, R8, ABI splits |

## Roadmap

- [ ] Playlist and channel batch downloads
- [ ] Metadata editing and artwork embedding
- [ ] Equalizer and playback speed controls
- [ ] Media session / Bluetooth and Android Auto integration
- [ ] Automated tests for the repository and extraction layer

## Contributing

Contributions are welcome. Keep changes focused and match the existing design language.

1. Fork the repository and create a branch: `feat/playlist-downloads`
2. Keep commits conventional (`feat:`, `fix:`, `docs:`)
3. Run `./gradlew assembleDebug` before opening a pull request
4. Describe the change and include screenshots for UI work

See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

## Disclaimer

YT Downloader is an independent project, not affiliated with YouTube or Google. It is shared for personal and educational use. Downloading content may violate YouTube's Terms of Service and the rights of content owners; you are responsible for how you use this software. Support the artists and creators you enjoy.

## License

Licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).

## Credits

| Project | Used for | License |
| :--- | :--- | :--- |
| [yt-dlp](https://github.com/yt-dlp/yt-dlp) | Media extraction engine | Unlicense |
| [youtubedl-android](https://github.com/yausername/youtubedl-android) | Android packaging of yt-dlp + FFmpeg | GPL-3.0 |
| [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor) | Stream and metadata helpers | GPL-3.0 |
| [Jetpack Compose](https://developer.android.com/compose) | UI toolkit | Apache-2.0 |
| [Media3 ExoPlayer](https://developer.android.com/media/media3) | Audio playback | Apache-2.0 |
| [Coil](https://coil-kt.github.io/coil/) | Image loading | Apache-2.0 |
| [Space Grotesk](https://fonts.google.com/specimen/Space+Grotesk) / [Manrope](https://fonts.google.com/specimen/Manrope) | Typography | SIL OFL 1.1 |
