# Alarm-page widget tap — device test checklist

Run on Android 12+ with a debug build of the PR. Record the device, Android version, launcher, clock app/version and result. Do not mark a case as passed without observing it on a device or emulator.

| Case | Expected behavior | Result |
| --- | --- | --- |
| Samsung Galaxy S25 with Samsung Clock | Tap day/date, time, Kollavarsham date and blank padding; the alarm list opens. Back returns to the home screen. | Initial build: failed (no action on S25); permission-only fix pending retest. |
| Non-Samsung device or emulator with compatible clock app | Same tap checks; the device's alarm page opens, or Android offers a chooser if applicable. | Pending |
| No app handles `ACTION_SHOW_ALARMS` (test emulator/profile) | After adding or refreshing the widget, tapping it does not start an unsupported activity; time and dates still display. | Pending |
| Multiple compatible apps, if available | Android honors the default handler or offers its standard chooser; the widget does not pick a hard-coded vendor. | Pending |
| After locking/unlocking and after widget refresh | Time continues ticking; the alarm-page click still works. | Pending |
| Multiple widget instances | Each instance opens alarms on tap while remaining otherwise functional. | Pending |

For the permission-only retest, verify the Samsung alarm screen opens after installing the new build and re-adding the widget if necessary. The normal `com.android.alarm.permission.SET_ALARM` permission is now declared for compatibility with alarm apps that require it to show alarms. No alarm is created, changed or dismissed by tapping. The clock app itself controls which page it opens. Test APKs signed with a different key cannot upgrade an existing installation in place.
