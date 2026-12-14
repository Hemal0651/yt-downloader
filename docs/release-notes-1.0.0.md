## YT Downloader 1.0

The first public release: a premium, AMOLED-first YouTube audio downloader for Android. Paste a link or browse inside the app, pick a format, and the track lands in an offline library with a floating player and a now-playing screen.

### Highlights

- Instant download sheet with MP3 / M4A / AAC / Opus / WAV / FLAC and quality presets
- Built-in YouTube browser with a floating **Download Audio** action
- Background downloads with progress, cancel, share and delete
- Offline library with duplicate protection by video ID
- Floating mini player over the list and a full now-playing screen
- System / Light / Dark themes, and the embedded browser follows the theme too
- Keyboard-aware download snackbars

### Added

- Home link intake (paste or share) with instant preview and background metadata
- Built-in mobile YouTube browser with download action
- Format/quality bottom sheet, yt-dlp + FFmpeg engine, foreground download service
- Offline library, floating mini player, spinning-vinyl now playing
- Downloading / Downloaded snackbars with an optional Library shortcut
- System, Light and Dark theme modes with matching status bar treatment
- Theme and library persistence

### Fixed

- First-play mini player animation could be skipped
- Browse stayed dark after switching to Light until a manual refresh
- Dead strip above the keyboard on Home
- Duplicate downloads of the same video
- Hard list cut-off behind the mini player

### Downloads

| Build | Architecture | Size |
| :--- | :--- | :--- |
| Stable | `arm64-v8a` (most phones) | 57 MB |
| Stable | `armeabi-v7a` (older 32-bit devices) | 51 MB |
| Debug | `arm64-v8a` | 126 MB |
| Debug | `armeabi-v7a` | 119 MB |

**Requirements:** Android 9 (API 28) or newer.

Release builds are minified with R8 and signed with the debug keystore so they can be sideloaded directly. Install over older versions; there is no in-app updater.

**Full changelog:** https://github.com/Hemal0651/yt-downloader/blob/main/CHANGELOG.md

---

YT Downloader is an independent project, not affiliated with YouTube or Google. Use it responsibly and respect creators' rights.
