# Neon Directions

Android project: Kotlin, one Activity, minSdk 24, targetSdk 34.

## Build
Requires JDK 17 and Android SDK platform 34.

```bash
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow builds the APK on every push to `main` and on manual workflow dispatch. Download it from the workflow run's **Artifacts** section.

## Controls
- Portrait: four direction sectors, OPT, EDIT, HOLD, SHIFT, PLAY.
- Landscape: four direction sectors, OPT, EDIT, PLAY, and two SHIFT controls.
- PLAY toggles its brightness pulse on release.
- All controls currently log the release and show a Toast as integration placeholders.
- Screen image is bundled at `app/src/main/assets/screen.jpg`.
