# SensorLogger (Android Java Projekt)

Schlankes Android-Projekt (`minSdk 19` / Android 4.4 KitKat, `compileSdk 28`) zum Loggen von GPS, Beschleunigungssensor und Akkustand per HTTP-POST (JSON).

## Enthalten
- `settings.gradle`, `build.gradle`, `gradle/wrapper/gradle-wrapper.properties`
- `.github/workflows/build-apk.yml` (automatischer APK-Build über GitHub Actions)
- `app/build.gradle`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/java/com/example/sensorlogger/MainActivity.java`
- `app/src/main/java/com/example/sensorlogger/TrackerService.java`

## Lokales Öffnen & Bauen
1. ZIP entpacken.
2. In Android Studio öffnen (oder Gradle Wrapper im Projekt initialisieren, falls `gradlew` / `gradle-wrapper.jar` nicht im ZIP enthalten sind).
3. Debug-APK bauen: `./gradlew assembleDebug`
