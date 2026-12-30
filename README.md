# Daymark

A native Android daily attendance tracker with a dark glass-inspired UI and a home-screen widget.

## Download

[![Download the latest APK](https://img.shields.io/badge/Download-APK-3DDC84?logo=android&logoColor=white)](https://github.com/justinsamueldez-del/Daymark/releases/latest/download/Daymark.apk)

Open the downloaded APK on your Android device to install it. Android may ask you to allow
installation from your browser or file manager.

## Requirements
- Android Studio Ladybug (2024.2.1) or newer
- JDK 17
- Android 8.0 (API 26) or newer

## Run
1. Open this folder in Android Studio.
2. Let Gradle sync and download dependencies.
3. Select an emulator or Android device and press Run.
4. To add the widget, long-press your Android home screen → Widgets → Daymark → Daymark Attendance.

## How it works
- Attendance is stored locally in the app's private SharedPreferences.
- The widget's **Mark present** button records the current date.
- Tapping the widget's main area opens the app.
- One record is stored per date; marking again does not create duplicates.
- The app lets you change a date between Present, Absent and Unmarked.

## Notes
This is a starter v1 project. It has no account, cloud sync or server. Export to CSV/PDF and richer calendar navigation can be added in the next version.

## APK releases

Pushing a version tag such as `v1.0.0` builds the debug APK and attaches it to a GitHub Release
as `Daymark.apk`. Use the **Download APK** button above for the latest release. You can also run
the **Build APK** workflow manually to download a build artifact without creating a release.
