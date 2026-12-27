<div align="center">
  <img src="app/src/main/res/drawable-nodpi/ripple_app_logo.png" alt="Ripple logo" width="76">

  <h1>Ripple</h1>

  <p><strong>A gentler way to build a hydration habit on Android.</strong></p>
  <p>Scheduled water reminders, quick check-ins, and a simple weekly history.</p>

  <p>
    <a href="https://github.com/lakshaykamat/ripple/releases/latest"><strong>Download APK</strong></a>
    &nbsp;·&nbsp; <a href="https://ripple-water-reminder.vercel.app/">Project website</a>
    &nbsp;·&nbsp; <a href="https://github.com/lakshaykamat/ripple/issues">Report an issue</a>
  </p>

  <p>
    <img alt="Android 10 or newer" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white">
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white">
  </p>
</div>

## Overview

Ripple is a lightweight Android app for building a consistent water-drinking routine. It focuses on check-ins and reminders without requiring you to enter a drink volume.

## Features

| Feature | What it does |
| --- | --- |
| Scheduled reminders | Choose active days, hours, and a 30-, 45-, or 60-minute interval. |
| Daily check-ins | Log a drink and follow progress toward eight daily check-ins. |
| Weekly history | Review daily totals, goal days, and your current streak. |
| Reminder controls | Snooze for 15 minutes, mute sounds, or choose and preview a water sound. |
| Local storage | Keep check-ins and preferences in Android app storage. |

## Install

1. Open the [latest release](https://github.com/lakshaykamat/ripple/releases/latest) and download the APK.
2. Open the APK on an Android 10 or newer device. If prompted, allow installation from the app you used to open it.
3. Launch Ripple and follow the permission screen to configure notifications, exact alarms, and full-screen reminder access where available.
4. Choose your active days, hours, and interval in Settings.

Android determines whether a reminder appears full-screen or as a notification. Device settings can affect delivery, and reminders cannot run while the device is powered off.

## Build from source

### Requirements

- Android Studio or the Android SDK command-line tools
- Android SDK Platform 37 and compatible Android SDK Build Tools
- JDK 25 for the Gradle daemon, as configured in `gradle/gradle-daemon-jvm.properties`

Clone the repository and run the Gradle wrapper from its root.

```sh
git clone https://github.com/lakshaykamat/ripple.git
cd ripple
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

On Windows, use `.\gradlew.bat` in place of `./gradlew`. The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected device, run `./gradlew :app:installDebug`.

### Signed release builds

Create a private `.signing/signing.properties` file with your own keystore details.

```properties
storeFile=.signing/ripple-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=ripple
keyPassword=YOUR_KEY_PASSWORD
```

Paths are relative to the repository root unless absolute. Alternatively, set `RIPPLE_KEYSTORE_FILE`, `RIPPLE_KEYSTORE_PASSWORD`, `RIPPLE_KEY_ALIAS`, and `RIPPLE_KEY_PASSWORD` in the environment. Environment values take precedence.

```sh
./gradlew :app:assembleRelease
```

The signed APK is written to `app/build/outputs/apk/release/app-release.apk`. Signing files are ignored by Git. Keep the keystore and passwords private, back up the key securely, and use the same signing key for future updates.

## Project structure

```text
app/src/main/java/com/example/ripple/
├── data/           Local preferences and check-ins
├── domain/         Scheduling rules and app state
├── notifications/  Alarm scheduling and notification delivery
└── ui/
    ├── alarm/      Full-screen reminder
    ├── screens/    Today, History, Settings, and permission screens
    └── theme/      Compose theme
```

The landing page is in `index.html`, with shared styles and the social preview in `site-assets/`. The site can be served locally with `python -m http.server` from the repository root.

## Privacy

Ripple stores check-ins and settings locally and does not require an account. Android backup or device transfer may include app data depending on device settings. Use **Settings → Clear all data** in Ripple to reset saved data. See the [privacy page](privacy.html) for details.

## Contributing

Issues and pull requests are welcome.

1. Open an [issue](https://github.com/lakshaykamat/ripple/issues) for bugs or feature ideas. For bugs, include your device, Android version, and steps to reproduce.
2. Create a branch and make your change.
3. Run `./gradlew :app:testDebugUnitTest` and describe the behavior you verified in your pull request.

Please keep signing credentials and generated build files out of commits.

## Website assets

The landing page uses the app's Ripple logo, water illustration, and screenshots captured from the Android release build. Its locally hosted Roboto fonts and Material Design icons are distributed under the licenses in [fonts](site-assets/fonts/LICENSE.txt) and [icons](site-assets/icons/LICENSE.txt).
