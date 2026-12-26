<div align="center">
  <img src="app/src/main/res/drawable-nodpi/ripple_app_logo.png" alt="Ripple app icon" width="88" height="88">
  <h1>Ripple</h1>
  <p>A simple, private hydration tracker for Android.</p>
  <p>
    <a href="https://github.com/lakshaykamat/ripple/releases/latest">Download APK</a>
    · <a href="#features">Features</a>
    · <a href="#build-from-source">Build from source</a>
  </p>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white">
</div>

## Features

- **Daily check-ins** — Log drinks and see progress toward the daily goal of eight.
- **History** — Review weekly activity, goal days, and your current streak.
- **Reminders** — Set active hours and choose a 30-, 45-, or 60-minute interval.
- **Reminder controls** — Snooze for 15 minutes, toggle sound, and optionally confirm check-ins.
- **Local storage** — Check-ins and settings are stored on the device.

## Install

Download the signed APK from the [latest release](https://github.com/lakshaykamat/ripple/releases/latest). Ripple requires Android 10 (API 29) or newer. Android may ask you to allow installation from your browser or file manager.

On first launch, follow the permission screen to enable notifications, alarms and reminders, and full-screen reminder access where available. Android decides when to display a full-screen reminder. An unlocked device may show a notification instead. Reminders cannot run while the phone is powered off.

## Build from source

### Requirements

- Android Studio or the Android SDK command-line tools
- Android SDK Platform 37 and a compatible Android SDK Build Tools installation
- JDK 25, as specified by the Gradle daemon configuration

Open the project in Android Studio, or use the Gradle wrapper from the repository root.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

On Windows, use `gradlew.bat`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected device, run `./gradlew :app:installDebug`.

### Signed release builds

Release builds require a private Android signing keystore. Create `.signing/signing.properties` in the repository root with the following values, using your own keystore and passwords.

```properties
storeFile=.signing/ripple-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=ripple
keyPassword=YOUR_KEY_PASSWORD
```

Paths are relative to the repository root unless absolute. Alternatively, set `RIPPLE_KEYSTORE_FILE`, `RIPPLE_KEYSTORE_PASSWORD`, `RIPPLE_KEY_ALIAS`, and `RIPPLE_KEY_PASSWORD` in the build environment. Environment variables take precedence over the local file.

```sh
./gradlew :app:assembleRelease
```

The signed APK is written to `app/build/outputs/apk/release/app-release.apk`. The `.signing/` directory and keystore files are ignored by Git. Keep the keystore and passwords private, and maintain a secure backup. Future updates must use the same signing key as the installed release.

## Project structure

```text
app/src/main/java/com/example/ripple/
├── data/           Local check-ins and preferences
├── domain/         Scheduling rules and app state
├── notifications/  Alarm scheduling and notification delivery
└── ui/
    ├── alarm/      Full-screen reminder
    ├── screens/    Today, history, settings, and permission screens
    └── theme/      Compose theme
```

## Contributing

Issues and pull requests are welcome. For a bug report, include your Android version, device model, and steps to reproduce. Run the unit tests before submitting a change.
