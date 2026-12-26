# SHERIF BROWSER

Lightweight Android browser with a custom dark interface, built in Kotlin on Android System WebView (Chromium-based).

## V1 foundation
- Address/search bar with URL detection and Google search fallback
- Home screen shortcuts
- Back, forward, reload and stop controls
- JavaScript and DOM storage for modern websites
- Safe handling of non-web schemes through Android intents
- Android DownloadManager integration

## Build
Open this project in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then run **Build > Build APK(s)**.

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Planned
Multi-tab management, persistent bookmarks/history, private browsing, settings and an in-app download manager will be developed in later versions. Site compatibility depends on the installed Android System WebView version and individual websites.
