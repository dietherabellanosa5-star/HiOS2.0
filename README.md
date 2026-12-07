# HiOS Launcher 2.0

A lightweight Android home launcher prototype designed for the Redmi 14C and other Android phones. HiOS has an original dark interface with a clean clock, live date and greeting, real installed-app icons, a searchable app drawer, favourites, a launch dock and persistent personalization settings.

## Current features
- Android HOME launcher entry and default-home settings shortcut
- Real installed application icons and direct app launching
- Searchable app drawer with compact or standard grid
- Home screen favourites and quick-launch dock
- Persistent accent colour, app-label, compact-icon and greeting preferences
- Adaptive clock and date
- GitHub Actions debug APK build

## Build
Requires JDK 17 and Gradle 8.9+.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Important limitations
HiOS is a launcher app, not custom Android firmware. A normal third-party launcher cannot replace Android's protected lock screen, notification shade, quick settings, or system volume panel. This release does not claim to provide those system-level features. The launcher should be tested on the target device before daily use.

Minimum SDK 26 • Target SDK 35 • Version 2.0.0
