# Contributing to Malayalam Clock

Malayalam Clock is an Apache-2.0, offline Android home-screen widget. Thank you for helping improve it.

## Issue-first workflow

All human- and agent-authored changes, including documentation, configuration and CI changes, must go through an issue-linked pull request. Never push changes directly to `main`.

1. Search existing issues; create an issue if none covers the work. Describe the problem, intended scope and acceptance criteria.
2. Branch from the latest `main`, using an issue-numbered name such as `fix/42-midnight-refresh`, `feat/43-widget-size`, or `docs/44-guide`.
3. Make a focused change with appropriate tests and documentation. Avoid unrelated formatting, dependency upgrades and version bumps.
4. Open a PR targeting `main`. Include a summary, test results, verification limitations and `Closes #42` (use the actual issue number).
5. Apply exactly one of the release labels below. Other labels (for example, `documentation` or `dependencies`) are allowed.
6. Wait for the required CI checks to pass for the current PR head: **Require exactly one version label** and **Test and build debug APK**. Resolve failures before merge.
7. Request maintainer review for ordinary PRs; do not self-merge without the maintainer's authorization. Prefer squash merging. Existing Dependabot automation is limited to eligible Dependabot PRs with successful CI and exactly one version label; workflow changes require manual review and merge.

## Release labels

| Label | Meaning | Example from 0.1.0 |
| --- | --- | --- |
| `major` | Breaking or incompatible change | 1.0.0 |
| `minor` | Backward-compatible feature | 0.2.0 |
| `patch` | Fix, maintenance or documentation | 0.1.1 |

Choose a label according to the effect on the app; do not use multiple release labels. Dependabot can apply its own Semantic Versioning labels for dependency updates. If a dependency PR has no label or an ambiguous label, correct it before merging; do not bypass the check.

Release Drafter uses the highest applicable increment since the last published release. The first public draft is 0.1.0. Do not manually bump source versions, create release tags or publish a draft merely to complete a PR. Only the maintainer publishes a release. Publication triggers the signed APK build and upload.

## Build and test

Use JDK 17, the committed Gradle wrapper, Android SDK platform 35 and Build Tools 35.0.0 (unless an issue explicitly updates the toolchain).

```sh
./gradlew --no-daemon :app:calendarCheck
./gradlew --no-daemon :app:assembleDebug
```

CI also verifies the debug APK signature and alignment and uploads the debug APK and test results. A successful build is not proof of Android device behavior. For widget changes, test on a real device or emulator where possible, and report what remains unverified (particularly midnight refresh, reboot, time-zone changes, launcher placement and seconds resuming after lock).

See [README.md](README.md) for installation, [maintainer notes](docs/maintainer.md) for standalone builds, release configuration and calendar reference sources, and [AGENTS.md](AGENTS.md) for repository-specific guidance.

## Privacy, signing and license

Keep the widget offline and minimal. Do not add analytics, network permissions, account requirements or background services without a specifically approved issue. Never commit keystores, credentials, API tokens, signing secrets or generated build artifacts. Use the protected `release` environment and existing GitHub Actions signing secret names; do not publish or expose their values. Retain the Apache-2.0 license and required third-party notices.
