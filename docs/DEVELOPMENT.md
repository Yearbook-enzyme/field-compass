# Development Setup

## Requirements

Field Compass is an Android Gradle project.

You need:

- JDK 17,
- Android SDK,
- Gradle wrapper from the repo,
- adb for installing/debugging on-device.

On Logan's NixOS setup, the repo uses `direnv`/Nix to load the Android environment.

## Build

```bash
./gradlew clean assembleDebug
```

## Install debug APK

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Common development loop

```bash
git status
./gradlew clean assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then test on-device.

## Useful checks

```bash
git log --oneline --decorate -10
git diff --stat
git branch --show-current
```

## Current versioning pattern

The alpha line uses tags like:

```text
v0.5-alpha.2
v0.5-alpha.3
v0.5-alpha.4
```

Development branches use names like:

```text
work/ambient-refresh-alpha3
work/freshness-hardening-alpha4
work/qs-tile-v2-alpha5
work/launcher-mode-v1-alpha6
work/doorway-feedback-memory-alpha7
```

## Build philosophy

Keep slices small.

Prefer:

- one bounded behavior change,
- build,
- install,
- phone test,
- commit,
- tag/release only after test.

## UI note

The current UI is Java programmatic UI.

That is acceptable for alpha. A later Compose migration may make sense, but it is not necessary yet.
