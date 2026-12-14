# Contributing to YT Downloader

Thanks for taking the time to improve the project.

## Before you start

- Search existing issues and pull requests to avoid duplicates.
- For larger features, open an issue first so the approach can be discussed.
- Keep pull requests focused: one feature or fix per PR.

## Development setup

Requirements: JDK 17+, Android SDK platform 37, build-tools, and `local.properties` pointing at your SDK.

```bash
git clone https://github.com/Hemal0651/yt-downloader.git
cd yt-downloader
./gradlew assembleDebug
```

Run the build once before committing to make sure everything compiles.

## Code style

- Kotlin, Compose-first. Follow the conventions already used in the surrounding file.
- Keep composables small and stateless where practical; hoist state to the screen level.
- Match the existing design tokens (`ui/theme/Theme.kt`) instead of hardcoding colors.
- Do not add comments that simply restate code. Comment only non-obvious decisions.
- Avoid new dependencies unless they are clearly needed and licensed compatibly (GPL-3.0).

## Commits

Use conventional commit messages:

```text
feat: add playlist batch downloads
fix: keep mini player above the keyboard
docs: expand build instructions
```

## Pull requests

Include:

1. What changed and why.
2. Screenshots or a short recording for UI changes, in both light and dark mode when relevant.
3. The commands you ran to verify (`./gradlew assembleDebug`).
4. Any known limitations.

## License

By contributing you agree that your work is released under the [GNU General Public License v3.0](LICENSE), the same license as the project.
