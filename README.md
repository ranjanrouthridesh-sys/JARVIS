# JARVIS Android Assistant — Starter Project

This is a complete starter Android Studio / Gradle project (not a prebuilt APK).

## Included in version 1
- Hindi speech recognition through Android's speech service.
- Hindi text-to-speech reply.
- Basic commands: open YouTube, calculator, Wi-Fi settings, battery level.
- Simple reminder notification (defaults to 10 minutes if a duration is not understood).
- Optional Gemini API question/answer field.
- GitHub Actions workflow to build a debug APK.

## Important limitations
- No always-listening wake word ("Hey JARVIS") yet.
- Speech recognition needs a compatible Android speech recognition service and internet may be required by the phone's speech provider.
- Gemini requires your own API key and internet. For a public app, do not ship API keys inside the APK; use a secure backend. The key field in this starter is held only in app memory and is not saved.
- Reminder notifications require notification permission on Android 13+.
- This source has not been built or tested on a physical phone in this environment.

## Build APK using GitHub
1. Upload the contents of this ZIP to the root of your GitHub repository. Make sure `settings.gradle.kts`, `build.gradle.kts`, `app/`, and `.github/` are at the repository root.
2. Open the repository's **Actions** tab.
3. Select **Build JARVIS APK** and tap **Run workflow** (or push to `main`).
4. Open the completed workflow run. Under **Artifacts**, download `JARVIS-debug-APK`.
5. Extract the artifact ZIP and install `app-debug.apk` on your Android phone. Allow installation from your browser/file manager when Android asks.

## Project layout
- `app/` — Android application source.
- `.github/workflows/android.yml` — automatic GitHub APK build.
- `build.gradle.kts` — root plugin versions.
- `settings.gradle.kts` — Gradle project setup.
