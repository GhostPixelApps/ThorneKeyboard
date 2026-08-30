# Thorne Keyboard

An Android keyboard in the style of the BlackBerry keyboard: a flat dark board
with square keys, flick-to-select word prediction, and a suggestion bar that
works with a physical keyboard attached.

Published by GhostPixel. Source: <https://github.com/GhostPixelApps/ThorneKeyboard>

## License

**GPL-3.0-only.** See [`LICENSE`](LICENSE).

Thorne Keyboard is a derivative of [HeliBoard](https://github.com/HeliBorg/HeliBoard),
which descends from OpenBoard and AOSP LatinIME. Because HeliBoard is GPL-3.0, so
is this — the license is inherited, and the source must be available to anyone who
receives a build. [`NOTICE.md`](NOTICE.md) records the attribution and the changes
made relative to upstream, as GPL-3.0 §5(a) requires.

## Features

- **Flick to select** — predictions appear above the key holding each word's next
  letter; flick up on that key to commit it.
- **Swipe gestures** — swipe left to delete a word, swipe down for symbols.
- **Speed-aware autocorrect** — correction grows more willing the faster you type,
  and stays at normal strength when you type deliberately.
- **Physical keyboard support** — with a hardware keyboard attached the board
  collapses to a slim suggestion bar; typing there still produces suggestions.
- **Own key sounds** — a distinct short sample per action, not the system clicks.

## Building

Requires JDK 17+, the Android SDK (compileSdk 36) and NDK `28.0.13004108`.

```
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`.

> **Note:** the native dictionary engine is built with `ndk-build`, which is GNU
> make and cannot handle spaces in paths. Keep the project in a directory whose
> full path has no spaces, or the build fails with a misleading "unknown file"
> error on a file that plainly exists.

For a release build, supply a signing config and run `./gradlew assembleRelease`.

## Repository layout

| Path | Contents |
|------|----------|
| `app/src/main/java/com/ghostpixel/thornekeyboard/` | Application source |
| `app/src/main/jni/` | Native dictionary engine (C++) |
| `app/src/main/res/raw/` | Key press sounds |
| `app/src/main/assets/layouts/` | Keyboard layouts |

## Contributing

Additions must be GPL-3.0 compatible. Do not add code or assets from proprietary
keyboards; see the closing section of [`NOTICE.md`](NOTICE.md).
