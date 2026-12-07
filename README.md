# HiOS

A lightweight Android launcher prototype for Redmi 14C, combining original design ideas inspired by HyperOS, ColorOS and iOS.

## Build
Requires JDK 17 and Gradle 8.9+.
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Prototype features
- Android HOME launcher entry
- App drawer with search and app launching
- HiOS home screen
- Basic HiOS Settings and accent selection
- HiOS Store concept screen
- GitHub Actions debug APK workflow

## Limitations
This is a launcher, not custom Android firmware. Android does not allow an ordinary launcher to replace the protected system lock screen, notification shade or system volume panel. The Store is a placeholder and does not distribute apps. Widgets, persistent themes, icon packs, gesture navigation and production signing remain future work.

Target SDK 35, minimum SDK 26. Test on-device before daily use.
