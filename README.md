# Ripple

Ripple is an Android hydration check-in app. It lets you log drinks, track daily progress, review your history, and schedule reminders during active hours. App data is stored locally on the device.

## Features

- Log drinks and track progress toward the daily goal of eight drinks.
- Review weekly progress, goal days, and streaks.
- Schedule reminders during active hours. The defaults are 8:00 AM to 9:00 PM, every hour; intervals of 30, 45, or 60 minutes are available.
- Show reminders as a full-screen page when Android allows it. On an unlocked phone, Android may show a heads-up notification instead; tapping it opens the reminder page.
- Snooze reminders for 15 minutes, choose reminder sound, and optionally confirm check-ins.
- Test the reminder display and sound from Settings.

## Permissions

Ripple keeps its main screens behind a permission page until notification access, Android’s Alarms & reminders access, and (on Android versions that expose it) full-screen reminder access are allowed. On Android 12 and newer, allow Ripple under Android Settings → Apps → Special app access → Alarms & reminders. If a permission is denied, the page stays available with buttons to retry or open Android settings.

Android controls when it can show a full-screen notification. A fully powered-off phone cannot receive reminders. Alarm volume and Android sound settings also affect whether reminder audio is audible.

## Project layout

```text
app/src/main/java/com/example/ripple/
├── data/          Local preferences and check-in storage
├── domain/        Reminder scheduling and app state rules
├── notifications/ AlarmManager, notification channels, and receivers
└── ui/
    ├── alarm/     Full-screen reminder activity and screen
    ├── screens/   Today, history, settings, and permission screens
    └── theme/     Compose theme
```

The launcher icon image is in `app/src/main/res/drawable-nodpi/ripple_app_logo.png`.

## Build

The project uses the Gradle wrapper. From the repository root, build the debug APK with:

```sh
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected Android device with:

```sh
./gradlew :app:installDebug
```

The app supports Android API 29 and newer. The project compiles and targets API 37.
