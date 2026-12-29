# Malayalam Clock

Offline native Android home-screen widget designed for Samsung Galaxy S25, minimum Android 12 (API 31).
No INTERNET permission, no background service, no account, no analytics.

## Screenshot

![Malayalam Clock 4×2 widget with Gregorian date in Malayalam, 24-hour time with seconds, and Kollavarsham date](docs/screenshots/widget-preview.png)

*Actual Galaxy S25 home-screen widget, captured on 27 December 2026 and cropped to show the widget only.*

## Install
Build a debug APK and install it, or install a signed APK from a trusted distribution channel. If Android requests permission to install apps from the downloading app, enable that permission only for this installation source, then disable it afterward if desired. Long-press the home screen → Widgets → മലയാളം Clock → Add. This version has no launcher activity; an existing widget should be retained on upgrade. To uninstall, use Settings → Apps → മലയാളം Clock. The app icon still exists for Android Settings and widget-picker identification. The launcher chooses actual cell dimensions; the preferred size is 4×2. Remove your old clock widget if desired.

## Version 0.1.0 — preview

First public pre-release. Features reflect the private prototypes: widget-only design, live seconds, Gregorian and Kollavarsham dates, enlarged typography and translucent background. This is an early test version, not a production-ready release.

The Android version code is 5 to remain higher than the previous test builds (codes 1–4). The user-facing version is 0.1.0. Android requires matching signing keys for an in-place upgrade.

## Implementation
- Java/XML RemoteViews; slightly translucent black rounded card, centered Gregorian date (Malayalam month and weekday names), live 24-hour HH:mm:ss TextClock, smaller Malayalam year/month/day.
- Phone local time zone for both calendar lines; Kollavarsham uses default Thiruvananthapuram reference for astronomical boundaries. In India this agrees with IST. When travelling outside India, we convert the phone's local civil date rather than a separate Kerala clock.
- Kollavarsham Kotlin SDK core/locale/astronomy 0.2.0-alpha01 and Kotlin stdlib 2.0.21. Library supports 1900–2100, alpha, uses bundled verified corrections and astronomical fallback.
- TextClock updates seconds in the launcher; no app timer. Date refresh on widget events, date/time/time-zone changes, boot, package update, inexact next-midnight alarm and minimum 30-minute periodic widget updates. Doze, launcher and OS background restrictions can delay date refresh. No exact alarm permission requested.
- Widget does not open Samsung Clock on tap; this is a minimal first version.
- Layout and live seconds verified by the owner on a Galaxy S25. Boot/rollover broadcasts and battery behavior have not been independently verified on-device.

## Build
Android Studio: open this directory; use JDK 17, Android SDK 35 and Android Gradle Plugin 8.7.3 with Gradle 8.9. Sync; Build APK(s). From a terminal, run `./gradlew :app:assembleDebug`. Gradle path is provided but was not run during the original cloud build. Standard Gradle debug signing is used; private signing keys are never committed. An APK signed with a different key cannot update a previously installed build; uninstall the old version before installing a build signed by someone else. For production, use a secure release signing setup.

The delivered APK was actually produced without Gradle using Android SDK 35 platform/Build Tools 35.0.0, Eclipse compiler ECJ with Java 8 target bytecode, AAPT2, D8, zipalign and apksigner. Reproduce using:
```bash
./tools/fetch-deps.sh "$PWD/deps"
DEPS="$PWD/deps" ./tools/test-calendar.sh
ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar" \
BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0" \
DEPS="$PWD/deps" KEYSTORE="$HOME/.malayalam-clock-debug.keystore" ./tools/build-direct.sh
```
Requires Bash, Java 17+, curl, zip, unzip, keytool and official Android SDK. Direct builder preserves the library's verified-overrides.csv and Kotlin built-in metadata. Output is direct-build/MalayalamClock-0.1.0-debug.apk.

## Continuous integration and delivery

GitHub Actions runs calendar tests, builds a debug APK, verifies the APK signature and alignment, and uploads the APK and test results on pushes to `main`, pull requests, and manual runs. Download the artifact from the **Actions** tab. Debug APKs built on different runners may use different debug signing keys; they are for testing, not guaranteed in-place upgrades.

Release Drafter updates a single unpublished release draft on main pushes and successful Dependabot auto-merges. Every PR needs exactly one of `major`, `minor`, or `patch` (other labels are allowed). The first public release is `v0.1.0`; later drafts take the highest SemVer increment across PRs since the last published release, including published pre-releases. Dependabot can apply the version labels automatically. The PR's build and label check must pass before auto-merge.

Only publishing a GitHub release triggers a signed release APK build. A draft, a normal tag push, or a manual CI run does not build a new release APK. The workflow builds the tagged source, runs calendar tests, sets the APK versionName from the release tag and calculates a monotonically increasing Android versionCode (major × 1,000,000 + minor × 1,000 + patch + 5, minor and patch ≤ 999). Debug builds retain the source preview version unless explicitly overridden. The signed APK and SHA-256 checksum are attached to the published release; the release job fails safely if signing secrets are missing.

Configure these repository Actions secrets before publishing the draft:

- `APK_SIGNING_KEYSTORE_B64` — base64 of the release keystore.
- `APK_SIGNING_STORE_PASSWORD` — keystore password.
- `APK_SIGNING_KEY_ALIAS` — alias of the key.
- `APK_SIGNING_KEY_PASSWORD` — key password.

Keep the original keystore securely backed up. APKs signed with a different key cannot update installed apps in place.

## Dependency updates

Dependabot checks Gradle dependencies and GitHub Actions weekly (Monday), with at most three open version-update PRs for each ecosystem. All Dependabot version updates (including major updates) are automatically squash-merged into `main` only after the Android APK CI/CD build, calendar tests, APK verification and exact-one version label check succeed for the exact current PR head commit. The version label is rechecked at merge time. The draft workflow is called after a successful automated merge. Failed, stale, draft and non-Dependabot PRs are not auto-merged. The privileged follow-up workflow does not run PR code and does not bypass branch protection. Merges performed by the Actions token do not trigger another push workflow; the PR's CI is the verification. Major updates can still introduce runtime regressions not covered by CI. CI runs `./gradlew :app:calendarCheck` against the app's resolved dependencies, rather than using the pinned versions in the standalone direct-build script.

## Tests and reference dates
See tests/results.txt. 18 reference-date comparisons passed, including the current date, month starts and 2027 New Year. Reference sources:
- https://apnapanchang.com/en/malayalam-calendar/ (12 starts of ME 1202)
- https://www.keralite.com/malayalam-calendar?date=2026-12-27&lang=en (government calendar based daily date)
- https://cosmapath.com/malayalam-calendar/ (2026 Medam, 2027 Chingam)
- https://ascent-hr.com/?pdfemb-data=eyJ1cmwiOiJodHRwczpcL1wvYXNjZW50LWhyLmNvbVwvd3AtY29udGVudFwvdXBsb2Fkc1wvMjAyNlwvMTBcL0tlcmFsYV9MaXN0LW9mLUhvbGlkYXlzLWZvci15ZWFyLTIwMjcucGRmIiwidGl0bGUiOiJLZXJhbGFfTGlzdC1vZi1Ib2xpZGF5cy1mb3IteWVhci0yMDI3IiwiaW5kZXgiOjEsInBkZklEIjo0NTc5NH0 (published 2027 Kerala holiday notification: 28 Aug, 13 Sep, 25 Dec)
- 730 dates (all of 2026 and 2027): round-trip, consecutive-day and Malayalam formatting checks. These are internal consistency checks, not independent accuracy verification of every day.
- Midnight/date rollover, DST scheduling and current labels tested on JVM, not Android.
- The original private debug build passed packaging, signature and alignment checks. Public-source builds use independent signing keys.

## Next device test
1. Confirm widget installs and can be placed at 4×2.
2. Check date, typography, fit and live seconds.
3. Lock phone for a while and return to home screen; verify seconds resume.
4. Check both date lines after midnight, after restart and after time zone changes.
5. Send a screenshot for responsive spacing/size refinements.

## License

Malayalam Clock is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE). For dependency attribution, see [third-party notices](app/src/main/assets/third-party-notices.txt).
