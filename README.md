# Daymark — Android attendance & training logbook

Daymark is a local-first Android app built with Kotlin and Jetpack Compose. It tracks daily attendance and optional industrial-training notes, with a home-screen widget and appearance controls.

## Included in this project

- One-tap Present / Absent marking for today.
- Editable entries for any past date up to today.
- Month calendar with attendance markers.
- Logbook history with editable daily notes.
- Attendance totals, monthly totals and a marked-day attendance percentage.
- Home-screen widget with a Mark Present action that works without opening the app.
- CSV export and a printable PDF logbook export.
- Appearance controls: dark / light / system theme, five accent colours, morph / fluid / compact navigation, spring / smooth / reduced motion, haptics, live-glass toggle, refraction, blur and capsule roundness.
- Local private SharedPreferences storage; no account or server is required.

## Toolchain

- Android Studio with Android SDK Platform 36 installed.
- JDK 17.
- Gradle 8.13.
- Android Gradle Plugin 8.11.1.
- Kotlin 2.2.20 with the Compose compiler Gradle plugin.
- Compose BOM 2026.02.01.

Kotlin 2.2.20's published compatibility range includes Gradle 8.13 and AGP 8.11.1. See the [Kotlin Gradle compatibility guide](https://kotlinlang.org/docs/gradle-configure-project.html) and [Android Gradle Plugin compatibility table](https://developer.android.com/build/releases/about-agp).

## Liquid-glass rendering

Daymark uses [BuildItCode/LiquidGlass](https://github.com/BuildItCode/LiquidGlass) `0.2.5` for the floating navigation capsule. It samples the live UI behind the capsule and applies a refractive glass filter. The library documents full AGSL rendering on Android 13+ and a compatibility fallback on Android 7.0–12L. The source dependency is fetched from JitPack during Gradle sync.

The rest of the cards deliberately use restrained translucent surfaces rather than applying expensive glass capture to every component. The widget uses Android RemoteViews, so it has a separate system-widget visual style.

## Open and run

1. Open the `Daymark-Full` folder in Android Studio.
2. Install Android SDK Platform 36 if Android Studio requests it.
3. Use JDK 17 and Gradle 8.13 / Android Gradle Plugin 8.11.1 when prompted.
4. Sync the project so Gradle can download AndroidX and the LiquidGlass dependency from Maven Central / Google Maven / JitPack.
5. Run the `app` configuration on an emulator or Android device.
6. To add the widget, long-press an empty area of the launcher home screen → Widgets → Daymark Attendance.

This source archive includes the Gradle wrapper distribution settings, but not the wrapper launcher JAR. If your Android Studio installation requires the wrapper launcher, generate it from a machine with Gradle 8.13 installed by running `gradle wrapper --gradle-version 8.13` in the project root.

## Data and attendance calculation

Entries are saved privately on the device. The attendance rate is calculated as:

`Present days ÷ (Present days + Absent days) × 100`

Unmarked dates are excluded. Selecting a past date in the Calendar or using Add Previous Attendance opens the same editor, so entries can be corrected later.

## Current verification status

The project source and configuration have been assembled, but this environment does not contain an Android SDK or Gradle installation and cannot download the Android build dependencies. Therefore an APK has **not** been compiled or device-tested here. The first Android Studio Gradle sync and build is still required to verify the dependency resolution and device rendering on your setup.
