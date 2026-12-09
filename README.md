# AiCamera Android v4.2

Full Android camera project with native WebView camera permissions, Camera2 ultrawide capability discovery, persistent multi-file LUT import, and the supplied AiCamera launcher logo.

## Build APK
Open the **Actions** tab and run **Build AiCamera APK** (or push a change to `main`). Download the `AiCamera-v4.2-debug-APK` artifact from the completed workflow run.

## Requirements
- JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.9 (downloaded by `gradlew` on first build)

The app requests camera permission on first launch; microphone permission is requested only when needed.