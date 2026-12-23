# Secure-Space

Secure Space 1.0 is a starter Android app for a personal in-app file and media area.

## Included
- First-run PIN setup and PIN unlock (PBKDF2-HMAC-SHA256 hash with random salt)
- Change PIN from Settings
- Import files and images/videos through Android's system document picker
- Store imported copies in the app's private internal files directory
- View and delete imported items
- Open the device's installed Google Play or Galaxy Store app when available
- Simple sky-blue and white interface

## Important security and platform limits
- This is an ordinary Android application, not Samsung Secure Folder.
- It does not bypass Family Link, device-owner rules, app install restrictions, screen-time controls, or guardian approval.
- It does not create a separate Android user/profile, independent Play Store account, or isolated app installation environment.
- Store buttons launch the device's existing store apps; they do not create a separate store session.
- Imported files are stored in the app's private internal directory, but this initial version does not encrypt file contents with a vault key. PIN gating is an app-screen lock, not a substitute for Android device security.
- Uninstalling the app or clearing its app data can remove stored files. Export/backup is not included yet.

## Build
- Android Gradle Plugin 8.6.1
- Gradle 8.7
- JDK 17
- Android SDK Platform 35
- Minimum Android version: 8.0 (API 26)

Open this repository in a compatible Android Studio installation and build the app module.

## Status
Source project scaffold committed. APK build and on-device testing have not yet been performed.
