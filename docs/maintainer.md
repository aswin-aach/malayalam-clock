# Maintainer notes

## Continuous integration and delivery

GitHub Actions runs calendar tests, builds a debug APK, verifies the APK signature and alignment, and uploads the APK and test results on pushes to `main`, pull requests, and manual runs. Download the artifact from the **Actions** tab. Debug APKs built on different runners may use different debug signing keys; they are for testing, not guaranteed in-place upgrades.

Release Drafter updates a single unpublished release draft on main pushes and successful Dependabot auto-merges. Every PR needs exactly one of `major`, `minor`, or `patch` (other labels are allowed). The first public release is `v0.1.0`; later drafts take the highest SemVer increment across PRs since the last published release, including published pre-releases. Dependabot can apply the version labels automatically. The PR's build and label check must pass before auto-merge.

Only publishing a GitHub release triggers a signed release APK build. A draft, a normal tag push, or a manual CI run does not build a new release APK. The workflow builds the tagged source, runs calendar tests, sets the APK versionName from the release tag and calculates a monotonically increasing Android versionCode (major × 1,000,000 + minor × 1,000 + patch + 5, minor and patch ≤ 999). Debug builds retain the source preview version unless explicitly overridden. The signed APK and SHA-256 checksum are attached to the published release; the release job fails safely if signing secrets are missing.

Before publishing, create a GitHub Actions environment named `release` (Settings → Environments). Restrict it to release tags matching `v*` (no branches). Configure a trusted required reviewer and disallow administrator bypass; if the maintainer is also the publisher, allow self-review. Review the originating tag, workflow and build dependencies before approving a signing job. Keep these secrets exclusively in that environment, not in repository or Dependabot secrets:

- `APK_SIGNING_KEYSTORE_B64` — base64 of the release keystore.
- `APK_SIGNING_STORE_PASSWORD` — keystore password.
- `APK_SIGNING_KEY_ALIAS` — alias of the key.
- `APK_SIGNING_KEY_PASSWORD` — key password.

Generate a dedicated PKCS12 release keystore on a trusted local device (never reuse the CI debug key). Store the encrypted keystore and its password in a password manager or secure offline backup; verify that the backup can be restored and that its certificate fingerprint matches. Base64 is not encryption. Never paste secret values into chat, commits, issue/PR comments, logs or release notes. GitHub secrets cannot be read back as a backup. APKs signed with a different key generally cannot update installed apps in place.

The signing job is gated by the `release` environment, but a malicious workflow or build dependency can still compromise it. Review dependencies and pinned action revisions before approving each release; CI success does not guarantee security.

## Dependency updates

Dependabot checks Gradle dependencies and GitHub Actions weekly (Monday), with at most three open version-update PRs for each ecosystem. Dependabot version updates (including major updates) that do not change GitHub Actions workflow files are automatically squash-merged into `main` only after the Android APK CI/CD build, calendar tests, APK verification and exact-one version label check succeed for the exact current PR head commit. Workflow changes require manual review and merge even if CI passes. The version label is rechecked at merge time. The draft workflow is called after a successful automated merge. Failed, stale, draft and non-Dependabot PRs are not auto-merged. The privileged follow-up workflow does not run PR code and does not bypass branch protection. Merges performed by the Actions token do not trigger another push workflow; the PR's CI is the verification. Major updates can still introduce runtime regressions not covered by CI. CI runs `./gradlew :app:calendarCheck` against the app's resolved dependencies, rather than using the pinned versions in the standalone direct-build script.

## Standalone build fallback

For environments where Gradle is unavailable, the following scripts use the Android SDK directly. The fallback pins dependencies independently of Gradle.

```bash
./tools/fetch-deps.sh "$PWD/deps"
DEPS="$PWD/deps" ./tools/test-calendar.sh
ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar" \
BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0" \
DEPS="$PWD/deps" KEYSTORE="$HOME/.malayalam-clock-debug.keystore" ./tools/build-direct.sh
```
Requires Bash, Java 17+, curl, zip, unzip, keytool and official Android SDK. Direct builder preserves the library's verified-overrides.csv and Kotlin built-in metadata. See the build script for the output location.

## Tests and reference dates
See [recorded test results](../tests/results.txt). 18 reference-date comparisons passed, including 27 December 2026, month starts and 2027 New Year. Reference sources:
- https://apnapanchang.com/en/malayalam-calendar/ (12 starts of ME 1202)
- https://www.keralite.com/malayalam-calendar?date=2026-12-27&lang=en (government calendar based daily date)
- https://cosmapath.com/malayalam-calendar/ (2026 Medam, 2027 Chingam)
- https://ascent-hr.com/?pdfemb-data=eyJ1cmwiOiJodHRwczpcL1wvYXNjZW50LWhyLmNvbVwvd3AtY29udGVudFwvdXBsb2Fkc1wvMjAyNlwvMTBcL0tlcmFsYV9MaXN0LW9mLUhvbGlkYXlzLWZvci15ZWFyLTIwMjcucGRmIiwidGl0bGUiOiJLZXJhbGFfTGlzdC1vZi1Ib2xpZGF5cy1mb3IteWVhci0yMDI3IiwiaW5kZXgiOjEsInBkZklEIjo0NTc5NH0 (published 2027 Kerala holiday notification: 28 Aug, 13 Sep, 25 Dec)
- 730 dates (all of 2026 and 2027): round-trip, consecutive-day and Malayalam formatting checks. These are internal consistency checks, not independent accuracy verification of every day.
- Midnight/date rollover, DST scheduling and current labels tested on JVM, not Android.
- The original private debug build passed packaging, signature and alignment checks. Public-source builds use independent signing keys.
