# Alarm-page widget tap — device test checklist

Run on Android 12+ with a debug build of the PR. Record the device, Android version, launcher, clock app/version and result. Do not mark a case as passed without observing it on a device or emulator.

| Case | Expected behavior | Result |
| --- | --- | --- |
| Samsung Galaxy S25 with Samsung Clock | Tap day/date, time, Kollavarsham date and blank padding; the alarm list opens. Back returns to the home screen. | Initial build: failed (no action). Permission-only fix: basic alarm launch passed on S25, maintainer report, 1 Jan 2027 (CI run 33). Individual tap regions and Back behavior not separately verified. |
| Non-Samsung device or emulator with compatible clock app | Same tap checks; the device's alarm page opens, or Android offers a chooser if applicable. | Pending |
| No app handles `ACTION_SHOW_ALARMS` (test emulator/profile) | After adding or refreshing the widget, tapping it does not start an unsupported activity; time and dates still display. | Pending |
| Multiple compatible apps, if available | Android honors the default handler or offers its standard chooser; the widget does not pick a hard-coded vendor. | Pending |
| After locking/unlocking and after widget refresh | Time continues ticking; the alarm-page click still works. | Pending |
| Multiple widget instances | Each instance opens alarms on tap while remaining otherwise functional. | Pending |

The maintainer confirmed basic alarm launch after installing the permission-only build from CI run 33, commit `4125420a2853038eeb2bf19fcb4c214775c5928c`. The normal `com.android.alarm.permission.SET_ALARM` permission is now declared for compatibility with alarm apps that require it to show alarms. No alarm is created, changed or dismissed by tapping. The clock app itself controls which page it opens. Test APKs signed with a different key cannot upgrade an existing installation in place.
