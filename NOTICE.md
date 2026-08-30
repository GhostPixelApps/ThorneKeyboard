# Thorne Keyboard — Attribution, Licensing, and Changes

Thorne Keyboard is a derivative work of **HeliBoard**, which is itself a fork of
**OpenBoard** and ultimately of the **AOSP LatinIME** keyboard.

## License

Thorne Keyboard is licensed under the **GNU General Public License v3.0**.

This is inherited, not chosen. HeliBoard is GPL-3.0, and GPL-3.0 is a copyleft
license: a derivative work must also be GPL-3.0, with source made available to
anyone who receives a binary.

If you distribute Thorne Keyboard — including via Google Play — you must:

1. Ship the complete corresponding source, or a written offer to provide it.
2. Keep the copyright and license notices intact.
3. State that you modified the work, and when. (This file, plus the git history.)
4. License your own additions under GPL-3.0.

You **may** charge money. GPL restricts secrecy, not commerce. Note that anyone
who receives a binary may redistribute it, including for free.

Retained license files:

| File | Covers |
|------|--------|
| `LICENSE` | GPL-3.0, the license of this work as a whole |
| `LICENSE-Apache-2.0` | The AOSP LatinIME code this descends from |
| `LICENSE-CC-BY-SA-4.0` | Assets carrying that license |

## Upstream lineage

| Project | License | Role |
|---------|---------|------|
| AOSP LatinIME | Apache-2.0 | Original keyboard engine and layout code |
| OpenBoard | GPL-3.0 | De-Googled fork of LatinIME |
| HeliBoard | GPL-3.0 | Direct upstream of this project |
| Thorne Keyboard | GPL-3.0 | This project |

Upstream source: <https://github.com/HeliBorg/HeliBoard>

## Changes from HeliBoard

Modified during 2026. Summary of substantive changes; the git history is the
authoritative record.

### Identity
- Application ID and package namespace changed to `com.ghostpixel.thornekeyboard`.
- App, IME, spell-checker and settings names changed to "Thorne Keyboard".
- New launcher icon (adaptive vector plus legacy raster densities).
- Version reset to 1.0.0-alpha1.
- Removed the debug variant's `applicationIdSuffix` and its stale
  content-provider authority overrides.

### Appearance
- Added the "Thorne" color theme; default for both day and night.
- Square, bevel-free key backgrounds in place of the rounded originals.
- Key gaps and keyboard padding retuned; alphabet rows run edge to edge.
- Holo icon set selected by default, independent of theme style.
- New toolbar glyphs for settings, text-select, clipboard, and the
  suggestion-bar menu mark.
- Suggestion-strip dividers made visible against a dark keyboard.
- Popup-key hints disabled by default.

### Input features
- **Flick-to-select**: predictions are parked on the key carrying each word's
  next letter and committed with an upward flick
  (`keyboard/FlickSuggestions.kt`).
- **Swipe-to-delete-word** and **swipe-down-for-symbols** gestures.
- **Typing-speed-sensitive autocorrect**: the autocorrect threshold relaxes in
  proportion to typing speed (`latin/TypingSpeed.kt`).
- Custom key-press sound set played through a `SoundPool`, replacing the system
  `FX_KEYPRESS` effects. The samples in `res/raw/` are original synthesis.

### Hardware keyboard support
- `ProductionFlags.IS_HARDWARE_KEYBOARD_SUPPORTED` enabled.
- The hardware key path now feeds its `InputTransaction` back through
  `updateStateAfterInputTransaction`; without this, typed words composed but
  never requested suggestions.
- `onEvaluateInputViewShown` and `onUpdateSelection` extended so the suggestion
  strip works while only the toolbar is displayed.
- Insets corrected so applications clear the toolbar rather than drawing beneath
  it or being pushed to the top of the screen.
- Toolbar shown by default when a physical keyboard is attached.

### Settings
- Restructured to mirror the BlackBerry keyboard's menu.
- Removed the appearance, toolbar, secondary-layout and gesture-data screens,
  reducing user-facing customization.
- Added a "Keyboard gestures" screen.
- About page reduced to version, source repository, publisher, and license.

### Removed
- The gesture-data gathering feature, which uploaded swipe data to the upstream
  project.

## Not derived from the BlackBerry keyboard

Thorne Keyboard contains **no code, assets, or binaries** from the BlackBerry
Keyboard app (`com.blackberry.keyboard`), and none from the Nuance/Cerence XT9
engine that app embedded. Both are proprietary and were not reused.

Where the visual design and interaction model follow that keyboard, they are an
independent reimplementation: colors, proportions and behaviour were measured and
rebuilt in this project's own code and assets. Icons come from the AOSP Holo set
already present upstream, or were drawn for this project. Key sounds were
synthesised for this project.
