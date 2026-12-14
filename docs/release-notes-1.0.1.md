## YT Downloader 1.0.1

A refinement release: light-mode polish, uncropped artwork and smoother library scrolling. Everything from 1.0 is included.

### What's new

- **Update check in Settings.** Opening Settings asks GitHub for the latest release. It shows "You're on the latest version" or the newer version with a **View** button that opens the release page. No account or token required.
- **Light-mode hero chip fixed.** The "YOUTUBE AUDIO" pill and the uploader/duration tags now use white text on a dark translucent chip, so they read correctly in the light theme instead of dark-on-dark.
- **No more cropped artwork.** The Home hero matches YouTube's 16:9 frame, and Library plus Recently added thumbnails use 16:9 frames too, so the whole thumbnail is visible.
- **Smoother Library scrolling.** Thumbnails decode at display size with crossfade off, and the list declares a `contentType` for better reuse. Long libraries scroll without the jitter.
- Version bumped to 1.0.1 (versionCode 2), About footer and download user agent updated.

### Included from 1.0

- Paste or share a link, or browse YouTube inside the app
- MP3 / M4A / AAC / Opus / WAV / FLAC with quality presets
- Background downloads, offline library, duplicate protection
- Floating mini player and spinning-vinyl now playing
- System / Light / Dark themes, mirrored by the built-in browser
- Keyboard-aware download snackbars

### Downloads

| Build | Architecture | Size |
| :--- | :--- | :--- |
| Stable | `arm64-v8a` (most phones) | 57 MB |
| Stable | `armeabi-v7a` (older 32-bit devices) | 51 MB |
| Debug | `arm64-v8a` | 125 MB |
| Debug | `armeabi-v7a` | 118 MB |

**Requirements:** Android 9 (API 28) or newer.

Release builds are minified with R8 and signed with the debug keystore so they can be sideloaded directly. Install over older versions; there is no in-app updater.

**Full changelog:** https://github.com/Hemal0651/yt-downloader/blob/main/CHANGELOG.md

---

YT Downloader is an independent project, not affiliated with YouTube or Google. Use it responsibly and respect creators' rights.
