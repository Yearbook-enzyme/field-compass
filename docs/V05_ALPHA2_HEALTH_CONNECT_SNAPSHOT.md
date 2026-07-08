# v0.5-alpha.2 Health Connect Snapshot

This patch adds the first real Health Connect snapshot path.

## What it reads

On Android 14+ using the framework Health Connect API:

- aggregated steps over the last 24 hours
- raw sleep sessions over the last 36 hours

## Why framework API first?

Field Compass is currently Java-only. The Android 14+ framework `HealthConnectManager` exposes Java-friendly async methods:

- `aggregate(...)`
- `readRecords(...)`

This lets us add a real local read path without converting the app to Kotlin or adding coroutine plumbing.

## Permission flow

The app declares:

- `android.permission.health.READ_STEPS`
- `android.permission.health.READ_SLEEP`

It also adds a Health Connect permissions rationale activity.

If reads fail because permissions are not granted, the app opens Health Connect permission/settings UI.

## Rule integration

Health snapshots feed `StateContext.passiveEvidence()`.

Current rule effects:

- Health Connect steps can satisfy movement.
- Short recent sleep snapshot can request rest.

## Guardrails

- local snapshot only
- no account
- no network
- no cloud
- no medical diagnosis
- no hidden score
- health data appears as evidence, not identity

## Limitations

- Android 14+ framework path only.
- AndroidX Health Connect dependency is still not added.
- Reads are foreground/user-triggered.
- Sleep is a simple sum of session durations over the sampled window.
- No source attribution yet.
