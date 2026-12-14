# Changelog

All notable changes to YT Downloader are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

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

[1.0.0]: https://github.com/Hemal0651/yt-downloader/releases/tag/v1.0.0
