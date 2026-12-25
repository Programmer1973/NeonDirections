# Neon Directions

Android-приложение на Kotlin, один Activity, один кастомный Canvas View.

## Сборка без Android Studio (облачная)

1. Создайте репозиторий GitHub и загрузите в него содержимое этой папки.
2. Откройте вкладку **Actions** репозитория.
3. Выберите workflow **Build Android APK** и нажмите **Run workflow** (или дождитесь сборки после push в `main`).
4. После успешной сборки откройте запуск workflow и скачайте artifact `NeonDirections-debug-apk`.
5. Внутри архива будет `app-debug.apk`. Перенесите его на телефон и установите. Android может попросить разрешить установку из этого источника.

Workflow автоматически использует JDK 17, Gradle 8.7 и собирает APK.

## Локальная сборка

Требуются JDK 17 и Android SDK 34:

```bash
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.
