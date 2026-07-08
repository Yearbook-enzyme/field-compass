# v0.5-alpha.1 Patch

This patch starts the next direction:

1. Health Connect read architecture
2. Quick Settings tile action cycle
3. Launcher mode prototype

## Health Connect read architecture

This patch does not yet add the AndroidX Health Connect client dependency. It adds:

- `HealthConnectReadPlan`
- read-attempt event route
- launcher-mode Health Connect entry point
- documentation for the real dependency patch

The actual data read patch should add:

```kotlin
implementation("androidx.health.connect:connect-client:<current-version>")
```

and implement permission and read flow for:

- steps
- sleep sessions
- exercise sessions
- possibly resting/vitals signals when available

## Quick Settings tile action cycle

The Quick Settings tile now has modes:

1. Open
2. Ate
3. Moved
4. Doorway done
5. Reduce input

Each tap performs the current mode and advances to the next mode.

The subtitle shows the current state and the next tap action on supported Android versions.

## Launcher mode prototype

A separate `LauncherActivity` is registered with HOME intent.

This lets Android offer "Field Compass Launcher Mode" as a home app.

This is intentionally minimal:

- shows current state
- shows doorway
- quick check-ins
- reduce input action
- open full app
- open home settings

The normal app remains the control surface.
