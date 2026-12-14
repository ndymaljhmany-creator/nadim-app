# نديم (Nadim)

An Arabic-first social networking app starter built with Kotlin, Jetpack Compose, Material 3, Room, Coil, and MVVM.

## Build

Requires JDK 17 and Android SDK Platform 35.

```sh
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds this APK on pushes to `main` and pull requests.

## Included

- RTL-first Compose screens for feed, friends/chat, notifications, groups, and profile/settings.
- Semantic light/dark Material 3 color schemes and system/light/dark selection.
- Room persistence for feed posts with like/save actions.
- Compose back handling that closes dialogs and chats first, returns to Home from other tabs, and exits from Home.
