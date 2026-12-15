## YT Downloader 1.0.2

Background playback and artwork polish, plus smarter duplicate protection. Everything from 1.0 and 1.0.1 is included.

### What's new

- **Background playback.** Audio plays through a Media3 `MediaSessionService` (`PlaybackService`) that owns the ExoPlayer, so music keeps playing after you leave the Library, switch tabs or leave the app.
- **Notification and lock-screen controls.** Play/pause, previous and next work from the media notification and system media controls, with the track title, artist and artwork.
- **Queue playback.** All completed tracks form the player queue, enabling prev/next, automatic advance and system controls without reopening the app.
- **Download options artwork fixed.** The download sheet thumbnail now uses the same 16:9 frame as Library and Recently added, decoded at display size, so the full artwork is visible instead of being cropped into a square.

### Fixed

- **Duplicate protection between links and Browse.** The same recording is now recognized even when it is uploaded by another channel with a different video ID, by comparing normalized song titles as well as video IDs. URL parsing also covers links where `v` is not the first parameter, Shorts, live, `music.youtube.com` and YouTube short links, plus video IDs recovered from saved thumbnails.

### Included from earlier releases

- Paste or share a link, or browse YouTube inside the app
- MP3 / M4A / AAC / Opus / WAV / FLAC with quality presets
- Background downloads, offline library, duplicate protection
- Floating mini player and spinning-vinyl now playing
- System / Light / Dark themes, mirrored by the built-in browser
- In-app update check in Settings
- Keyboard-aware download snackbars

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
