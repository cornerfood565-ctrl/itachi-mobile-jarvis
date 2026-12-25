# ITACHI Mobile

Native Android edition targeting Android 8.0+ (API 26+) and designed to remain usable on modest devices.

## Build

Run `gradle :app:assembleDebug` from this directory. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds and uploads the debug APK on changes to `android/**`.

## Included Android features

- OpenAI-compatible chat completions API integration (Groq is the default endpoint; configure endpoint, model and API key in Settings).
- Chat history during the current app session.
- On-device task list with completion/removal.
- On-device notes and memory list.
- Provider settings stored in the app's private SharedPreferences. API keys are not committed to the repository.

## Important platform differences

The uploaded upstream ITACHI project is a Windows desktop application targeting `net10.0-windows10.0.22621.0`. Its desktop overlay, Windows UI automation, PC file/app control, Direct3D rendering, and NVIDIA-specific offline model pipeline cannot run as-is on Android. This repository contains an Android-native implementation of selected assistant workflows; it is not a binary conversion or feature-complete port of the Windows application. AI responses require an API provider and internet access.
