# AGENTS.md — Malayalam Clock

Instructions for AI coding agents working throughout this repository. Read this file and [CONTRIBUTING.md](CONTRIBUTING.md) before making changes. Follow more specific directory instructions if they exist.

## Mandatory development process

- Never commit or push to `main` directly. Never force-push `main`, bypass checks, or disable branch protection.
- Inspect the latest repository state, existing issues and PRs before choosing work. Use an existing issue or open a GitHub issue describing the goal, scope and acceptance criteria.
- Create a separate branch from current `main`, named with the issue number (for example `fix/42-midnight-refresh`). Commit only related changes on that branch.
- Open a PR to `main` referencing the actual issue with `Closes #42`, a concise summary, testing evidence and known limitations. Every PR needs exactly one of `major`, `minor`, `patch`; documentation and compatible maintenance generally use `patch`.
- Verify **Require exactly one version label** and **Test and build debug APK** succeed on the current PR head. Do not treat skipped, stale, cancelled or failed checks as success; fix issues on the PR branch.
- Leave ordinary PRs for maintainer review unless explicitly authorized to merge. Only eligible Dependabot PRs use the existing auto-merge workflow; workflow edits require manual review and merge. Do not broaden it or bypass its checks.
- Report issue/PR links and the actual CI status. If GitHub access or required tooling is missing, say so and do not claim work was pushed, merged or tested.
- Do not publish a release, change signing configuration, or create/delete release tags without explicit maintainer authorization.

## Product and architecture

- Native Java/XML Android AppWidget, package/application ID `in.aswin.malayalamclock`; Android 12+ (minSdk 31), compile/target SDK 35 at the time of writing. Use the current committed build configuration as the source of truth.
- Widget only: no launcher activity. Preferred home-screen size 4×2; the launcher determines the actual dimensions. Maintain a subtly translucent dark rounded background, centered Gregorian date (Malayalam weekday/month names), large live 24-hour `HH:mm:ss`, and smaller Kollavarsham year/month/day underneath.
- Use `RemoteViews` and Android `TextClock` for live seconds; do not add a per-second app timer, foreground service, internet permission or exact alarm permission. Preserve battery-conscious date refresh mechanisms.
- Keep the Gregorian and Kollavarsham labels tied to the phone's local civil date. The library uses the Thiruvananthapuram reference for astronomical boundaries. Avoid hard-coded date offsets; use the existing Kollavarsham library and verify date-boundary behavior.
- Keep the project offline, without accounts, ads, analytics or tracking. Preserve app identity and signing compatibility. Changes to design, permissions, dependencies, or calendar policy require an issue describing the impact.
- Prefer small, readable Java changes, Android-compatible APIs and existing XML resources over unnecessary frameworks and libraries.

## Repository map

| Path | Purpose |
| --- | --- |
| `app/src/main/java/in/aswin/malayalamclock/ClockWidget.java` | AppWidget lifecycle, rendering and date refresh |
| `app/src/main/java/in/aswin/malayalamclock/CalendarText.java` | Gregorian and Malayalam date formatting/conversion |
| `app/src/main/res/layout/widget_clock.xml` | Widget layout and live TextClock |
| `app/src/main/res/drawable/widget_bg.xml` | Rounded widget background |
| `app/src/main/res/xml/clock_widget.xml` | Widget provider metadata and sizing |
| `app/src/main/AndroidManifest.xml` | Components and permissions |
| `app/build.gradle`, `build.gradle`, `gradle/wrapper/` | Build and dependency versions |
| `tests/CalendarTest.java`, `tests/results.txt` | Calendar regression tests and recorded evidence |
| `tools/` | Standalone build/test helpers and release version calculation |
| `.github/workflows/`, `.github/release-drafter.yml`, `.github/dependabot.yml` | CI, semantic release drafts and dependency updates |
| `fastlane/metadata/android/en-US/` | App distribution metadata |
| `README.md` | Installation, features and basic build instructions |

## Build and verification

Use JDK 17, the checked-in Gradle wrapper, and Android SDK/Build Tools as specified in the current CI workflow (currently platform 35 and Build Tools 35.0.0).

```sh
./gradlew --no-daemon :app:calendarCheck
./gradlew --no-daemon :app:assembleDebug
```

- The calendar check uses the app's resolved runtime dependencies. Run it for calendar and dependency changes, including new tests for Malayalam year/month boundaries, leap days, time zones and midnight rollover when relevant.
- For date accuracy, compare selected date fixtures with independent calendar sources documented in [docs/maintainer.md](docs/maintainer.md). Round-trip and consecutive-day checks are not independent evidence of calendar accuracy. Record the source, date, expected and actual results for new fixtures.
- Build output: `app/build/outputs/apk/debug/app-debug.apk`. CI verifies signature and alignment and uploads a test artifact. Do not commit generated artifacts.
- For release version changes, test `bash tools/release-version.sh v0.1.0` and relevant boundary/invalid inputs. For workflow edits, validate YAML and shell commands and inspect the actual Actions run.
- Test widget changes on a real device or emulator if available: 4×2 layout, Malayalam typography/alignment, seconds, lock/unlock, midnight, reboot and time-zone changes. Report battery behavior only if measured. If unavailable, distinguish JVM tests/build validation from device tests.
- The standalone scripts in `tools/` are a fallback for limited cloud environments; their pinned dependencies may differ from the actual Gradle dependencies. Do not claim a fallback build validates a Gradle dependency-update PR.

## CI/CD and releases

- `.github/workflows/android-apk.yml`: PR label check, calendar tests, debug build and APK verification. The signed release job runs only on `release: published`, not on a draft or tag push.
- `.github/workflows/dependabot-auto-merge.yml`: verifies successful PR CI and exact current Dependabot head SHA, then checks the single version label and excludes workflow edits before squash merge. Keep this privileged workflow metadata-only; never check out or execute untrusted PR code or artifacts.
- `.github/workflows/release-drafter.yml` and `.github/release-drafter.yml`: draft release notes and resolve version from PR labels; draft publication remains a maintainer action. Do not change the draft to published automatically.
- Source defaults are preview version 0.1.0 / versionCode 5. Release builds derive `versionName` and `versionCode` from the published tag using `tools/release-version.sh` and Gradle properties. Do not bump these on each PR.
- Never commit or expose private keys, keystores, credentials or signing secrets. Release signing uses the protected `release` environment and existing secret names documented in [docs/maintainer.md](docs/maintainer.md). A signed release must use the same key for compatible upgrades; CI debug signing is not a production upgrade guarantee.

## Documentation and reporting

- Update README or distribution metadata when behavior, requirements, test evidence or public features change.
- Keep instructions synchronized with the current source and CI; do not silently change product requirements or release policy.
- Use English for repository code and documentation. Retain accurate Malayalam UI text. Communicate with the maintainer in their preferred language (Malayalam).
- In every PR, record commands actually executed, results, any decisions/assumptions and remaining verification limits. Do not invent test results.
- Repository rules enforcement requires GitHub settings; do not assume a documented process is a configured ruleset. Follow the issue/PR process regardless.
