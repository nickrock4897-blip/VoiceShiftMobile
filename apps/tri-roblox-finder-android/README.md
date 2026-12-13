# TRI — Roblox 3-Letter Finder (Android)

Eigenständige Android-App für die veröffentlichte TRI-Web-App:

https://roblox-3-letter-finder.nickrock4897.executor.website

## APK über GitHub Actions bauen

Der Workflow `Build TRI Android APK` baut bei jedem Push auf dem Branch `tri-roblox-finder-apk` automatisch eine Debug-APK.

1. Öffne in GitHub **Actions**.
2. Wähle **Build TRI Android APK**.
3. Öffne den neuesten erfolgreichen Lauf.
4. Lade das Artefakt **TRI-Username-Finder-Android-APK** herunter.
5. Entpacke die ZIP-Datei; darin liegt `app-debug.apk`.

## Lokal bauen

Voraussetzungen: JDK 17 oder neuer, Android SDK Platform 35, Android Build Tools 35.0.0 und Gradle 8.9.

Im Ordner `apps/tri-roblox-finder-android` ausführen:

```bash
gradle --no-daemon :app:assembleDebug
```

Die APK liegt unter `app/build/outputs/apk/debug/app-debug.apk`.

## Sicherheit

- Die App lädt die Finder-Webseite über HTTPS in einer Android WebView.
- JavaScript und DOM-Speicher sind für die Web-App aktiviert; lokaler Datei- und Content-Zugriff bleiben deaktiviert.
- Nur die exakte Finder-Webadresse bleibt in der WebView. Roblox und andere externe Ziele öffnen im Systembrowser.
- Keine Passwörter werden gespeichert oder abgefragt; die Registrierung wird von dir selbst ausgeführt.
- Keine CAPTCHA- oder Roblox-Sicherheitsprüfung wird umgangen.

## Technisch

- Java / Android SDK
- Minimum Android 7.0 (API 24)
- Compile SDK 35
- Android Gradle Plugin 8.7.3
