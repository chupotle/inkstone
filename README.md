# Inkstone

An Android Magic: The Gathering Commander life tracker inspired by Lotus, designed specifically for monochrome e-ink displays (such as the Boox Go 7 B&W).

## E-Ink Design Principles

- **Pure black & white palette** (`#FFFFFF` paper, `#000000` ink) with crisp borders and zero gradients or shadows.
- **Zero animations & ripples** (`LocalRippleConfiguration provides null`) to prevent ghosting and wasted partial refreshes.
- **Tabular numerals (`tnum`)** so life totals never shift horizontally as digits change.
- **Tabletop-ready**: `FLAG_KEEP_SCREEN_ON`, immersive fullscreen, and rotatable 2–6 player seating layouts.

## Controls

- **Tap left / right half** of a player tile: `-1` / `+1` life.
- **Long-press left / right half**: `-5` / `+5` life.
- **Center hub button**: open game menu to switch player count (2–6), seating layout, starting life (20 / 25 / 30 / 40), or reset the game.

## Building & Testing

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

The debug APK is output to `app/build/outputs/apk/debug/app-debug.apk` and can be sideloaded via `adb install app/build/outputs/apk/debug/app-debug.apk`.
