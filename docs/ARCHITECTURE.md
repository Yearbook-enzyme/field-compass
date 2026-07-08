# Architecture

Field Compass is currently a Java Android app with programmatic UI.

## High-level flow

```text
ManualSignals
    +
DailyNote
    +
DoorwayStore
    +
CustomCheckins
    +
Passive Signals
    - steps
    - usage
    - Health Connect
    - freshness
    +
DoorwayMemory
    ↓
StateContext
    ↓
StateRuleRegistry
    ↓
OperatingState
    ↓
UI surfaces
    - MainActivity
    - LauncherActivity
    - Quick Settings tile
    - widget
    - reminders
```

## Stores

Stores hold local facts.

Important stores include:

- `SignalStore`
- `DailyNoteStore`
- `DoorwayStore`
- `DoorwayMemoryStore`
- `CustomCheckinStore`
- `IntegrationStore`
- `HealthConnectStore`
- `HealthSnapshotStore`
- `AmbientRefreshStore`
- `LaunchPurposeStore`
- `SettingsStore`
- `EventLog`

## StateContext

`StateContext` decides which facts are currently usable.

This is where freshness matters.

Example:

- fresh usage snapshot can influence input saturation,
- stale usage snapshot is shown as evidence but ignored by rules,
- fresh Health Connect sleep can suggest rest,
- stale Health Connect sleep should not steer rules.

## Rules

`StateRuleRegistry` evaluates rules in order.

Rules should stay simple and explainable.

Each rule produces an `OperatingState` with:

- rule id,
- rule title,
- rule reason,
- state name,
- confidence,
- evidence,
- missing data,
- doorway.

## Doorway memory

Doorway memory is local correction memory.

It records feedback by rule/doorway pairing:

- Helped
- Neutral
- Wrong doorway
- Too big
- Too small

This should adjust doorway fit, not score the user.

## Surfaces

### MainActivity

Main control surface.

Shows:

- state,
- check-ins,
- platform integrations,
- custom check-ins,
- doorway presets,
- note,
- daily flow,
- why this state,
- history,
- settings,
- tools.

### LauncherActivity

Optional home-layer prototype.

Shows:

- current state,
- doorway,
- intentional launch purpose,
- direct doors,
- launchable app pad,
- quick check-ins,
- evidence/freshness,
- escape hatches.

### FieldCompassTileService

Quick Settings tile remote.

Can cycle through modes:

- Refresh
- Open
- Ate
- Moved
- Doorway done
- Reduce input

### Widget / reminders

Lightweight surfaces for keeping the current doorway/check-in loop close to the user.

## Design rule

Stores remember local facts.

`StateContext` decides what facts are usable.

Rules choose a humble hypothesis.

UI shows evidence and missing data.

The user remains the final judge.
