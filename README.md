# نديم (Nadim)

A native Android application built with Kotlin, Jetpack Compose, Material 3, Room, Coil and an MVVM-style `AndroidViewModel`. The app uses Arabic RTL layout and the calm turquoise/teal palette.

## Build and install

Open the project in Android Studio (JDK 17, Android SDK 35), or build from the repository root:

```sh
./gradlew assembleDebug
```

The installable debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds this APK on pushes and pull requests to `main`/`master` and on manual workflow dispatch; download it from the `nadim-app-apk` workflow artifact.

## Included

The app has a demo sign-in and direct-entry flow, local Room persistence for posts, comments, likes, saved posts, friends, chats, activity notifications, groups, group posts and private notes. It includes the Android Photo Picker, search, editing/deleting own posts, friends/request/suggestion views, direct chats, local notifications view, group membership and publishing, editable profile/settings, password-encrypted JSON backup/restore through Android's document pickers, notification channel and ringtone controls, and a PIN/biometric-protected vault with Android Keystore-encrypted notes. Vault access locks when the app leaves the foreground and hides the vault window from screenshots. Local backup is disabled because the vault encryption key is device-bound; use the password-protected in-app backup to move data between devices.

Social data is stored locally on the device; this repository does not include a server, account authentication service, or cross-device synchronization. The demo sign-in is not account security.
