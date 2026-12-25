# ITACHI Mobile Jarvis

Native Android assistant project targeting phones with 4 GB RAM.

## Android project

The Android application lives in `android/`. It uses Kotlin, Jetpack Compose, Android speech services, Room, and cloud-first AI providers. It does not load a local language model or keep an always-on background service running.

## Build locally

Requirements:
- JDK 17
- Android SDK 35
- Gradle 8.9

From the repository root:

```bash
gradle -p android :app:assembleDebug
```

The debug APK is generated at:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

The workflow at `.github/workflows/android-build.yml` builds the debug APK on pushes and pull requests that change `android/**`. It also supports manual runs from the Actions tab. Successful builds publish an artifact named `ITACHI-Mobile-debug-apk`.

## Important

A 4 GB RAM target is a design goal, not a measured guarantee. Validate on representative devices before release. AI provider credentials must be supplied by the user and must never be committed to the repository.
