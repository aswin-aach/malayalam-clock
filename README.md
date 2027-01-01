# Malayalam Clock

A free, open-source Android home-screen widget displaying the time, Gregorian date in Malayalam, and Kollavarsham (Malayalam calendar) date.

![Malayalam Clock widget showing Malayalam Gregorian date, time with seconds and Kollavarsham date](docs/screenshots/widget-preview.png)

*Widget on Samsung Galaxy S25.*

## Features

- Live 24-hour clock with seconds (`HH:mm:ss`).
- Gregorian weekday, day and month in Malayalam.
- Kollavarsham year, month and day.
- Tap the widget to open the device's alarm page when a compatible clock app is installed.
- Rounded, subtly translucent dark background; preferred size 4×2.
- Fully offline: no internet permission, ads, accounts, analytics or background service.
- Android 12 or later.

## Installation

1. Build and install the APK, or obtain a signed APK from [Releases](https://github.com/aswin-aach/malayalam-clock/releases) when available.
2. Long-press the home screen and select **Widgets**.
3. Find **മലയാളം Clock** and add it.

This is a widget-only app with no launcher activity. Updates require matching APK signing keys.

The [normal SET_ALARM permission](https://developer.android.com/reference/android/Manifest.permission#SET_ALARM) supports clock apps that require it to display alarms; the widget never creates or changes alarms.

## Build and test

Requires [JDK 17](https://adoptium.net/en-GB/temurin/releases?version=17) and [Android SDK 35](https://developer.android.com/tools) (Build Tools 35.0.0). Use the included [Gradle](https://gradle.org/) wrapper.

```sh
./gradlew :app:calendarCheck :app:assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

Built with native Java/XML, [Android TextClock](https://developer.android.com/reference/android/widget/TextClock) and the [Kollavarsham Kotlin SDK](https://github.com/anjalymsajeev/malayalam-calendar-kotlin). Dates follow the device's local civil date; astronomical calendar boundaries use the Thiruvananthapuram reference.

## Status

Early preview (0.1.0). Layout, live seconds and opening the alarm page by tapping were verified on a Galaxy S25. Alarm launch on other devices, midnight refresh, reboot, time-zone changes and battery behavior still need extended device testing. See [calendar test results](tests/results.txt) and [alarm widget test checklist](tests/alarm-widget-manual.md).

## Contribute

See [CONTRIBUTING.md](CONTRIBUTING.md) for development guidance.

## License

[Apache License 2.0](LICENSE). See [third-party notices](app/src/main/assets/third-party-notices.txt).
