# Changelog

All notable changes to YT Downloader are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [1.0.2] — 2026-12-15

Background playback and artwork polish release.

### Added

- **Background playback**: audio now plays through a Media3 `MediaSessionService` (`PlaybackService`) that owns the ExoPlayer, so playback keeps going after leaving the Library or switching apps.
- **Notification and lock-screen controls**: play/pause, previous/next, track title, artist and artwork are available from the media notification and system media controls.
- **Queue playback**: the full completed library becomes the player queue, enabling prev/next, automatic advance and system media controls without returning to the app.

### Fixed

- **Duplicate protection between links and Browse**: the same recording is now recognized even when it is uploaded by another channel with a different video ID, by comparing normalized song titles as well as video IDs. URL parsing also covers links where `v` is not the first parameter, Shorts, live, `music.youtube.com` and YouTube short links, plus video IDs recovered from saved thumbnails.
- **Download options artwork**: the thumbnail in the download sheet now uses the same 16:9 frame as Library and Recently added, decoded at display size, so the full artwork is visible instead of being cropped into a square.

### Changed

- Version bumped to **1.0.2** (versionCode 3) and the download user agent updated.

## [1.0.1] — 2026-12-15

Refinement release focused on light-mode polish, artwork framing and list performance.

### Added

- **In-app update check** in Settings. The app asks GitHub for the latest release when Settings opens, shows whether you're current or a newer version exists, and offers a **View** button that opens that release page. No account or token required.

### Fixed

- **Light-mode hero chip**: the "YOUTUBE AUDIO" pill and uploader/duration tags now use white text on a dark translucent chip, so they stay legible in the light theme instead of rendering dark-on-dark.
- **Artwork cropping**: the Home hero now uses YouTube's native 16:9 aspect ratio, and Library/recent thumbnails use 16:9 frames, so the whole thumbnail is visible instead of being cropped into a square.
- **Library scrolling**: thumbnails are decoded at display size with crossfade disabled, and the list declares a `contentType`, which removes the jitter felt with longer libraries.

### Changed

- Version bumped to **1.0.1** (versionCode 2) and the About footer plus download user agent updated.

## [1.0.0] — 2026-12-14

First public release.

### Added

- **Home** with link paste and share-sheet intake, instant title/artwork preview (oEmbed) and background metadata enrichment.
- **Built-in YouTube browser** with a floating *Download Audio* action for videos, Shorts and playlists.
- **Format and quality sheet**: MP3, M4A, AAC, Opus, WAV and FLAC; Best/Original, 320 kbps and 256 kbps presets.
- **Background downloads** in a foreground service with progress, cancel, share and delete.
- **Offline library** with artwork, uploader, size and format badges.
- **Duplicate protection**: the same video cannot be downloaded twice while saved or in flight, matched by video ID.
- **Floating mini player** that hovers over the list instead of reserving a strip; list rows scroll behind it and can clear it.
- **Now playing** screen with spinning vinyl artwork, breathing glow, live waveform, seek bar and previous/next controls.
- **Download snackbars** for *Downloading* and *Downloaded* states, keyboard-aware, with an optional jump to the Library.
- **Theme modes**: System, Light and Dark, with a true-black AMOLED palette and a warm paper light palette.
- **Persistence** for the selected theme and the library across restarts.
- ABI-split builds for `arm64-v8a` and `armeabi-v7a`, plus a debug build for testing.

### Fixed

- The mini player's first appearance played no animation because its slide offset was derived from an unmeasured height.
- Switching to Light mode left the embedded YouTube page dark until a manual refresh; the browser now reloads once after a theme change.
- A dead strip appeared above the keyboard on Home because the IME inset was applied twice.
- The same track could be downloaded repeatedly; duplicates are now blocked by video ID.
- Song rows ended at a hard line behind the mini player; the player now floats over the list with matching scroll padding.

### Known limitations

- The embedded YouTube page and the download engine depend on YouTube's frontend; unusual videos (age-restricted, region-locked, live) may need a retry.
- Release APKs are signed with the debug keystore so they can be sideloaded directly, which also means no in-app update path.
- Automated tests are not part of this release yet.

[1.0.2]: https://github.com/Hemal0651/yt-downloader/releases/tag/v1.0.2
[1.0.0]: https://github.com/Hemal0651/yt-downloader/releases/tag/v1.0.0
