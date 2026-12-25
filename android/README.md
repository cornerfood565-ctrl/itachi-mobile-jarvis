# ITACHI Mobile

A lightweight native Android starter for ITACHI, designed with conservative memory use for devices with 4 GB RAM.

## Build
Open this `android/` folder in Android Studio or run:
```bash
gradle :app:assembleDebug
```
The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Current scope
This initial mobile build contains a native Compose shell with Assistant, Today, Memory, and Settings navigation. The chat UI is currently local-only: AI provider configuration and the original Windows-only capabilities are not yet integrated. Do not treat the Send button as a live AI connection.
