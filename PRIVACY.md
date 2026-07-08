# Privacy

Field Compass is designed as a local-first Android app.

## Current model

At this alpha stage:

- no account is required,
- no cloud sync is used,
- no backend server is required,
- local state is stored on the device,
- passive signals are optional,
- the app exposes evidence and missing data rather than hiding judgments.

## Local data the app may store

Field Compass may store local information such as:

- manual check-ins,
- daily notes,
- selected doorway,
- doorway feedback,
- local event history,
- app settings,
- step snapshots,
- Health Connect snapshot summaries,
- foreground usage snapshot summaries,
- launch purpose memory,
- doorway feedback memory.

## Sensitive permissions

Depending on what the user enables, Field Compass may request or use:

- Activity Recognition for step counter access.
- Package Usage Stats for foreground usage snapshots.
- Health Connect read permissions for steps and sleep.
- Notification permission for reminders.
- Boot completed events to restore local surfaces after reboot.

These permissions should remain optional and explainable.

## Health Connect

Health Connect data is treated as local evidence.

Field Compass should show:

- whether Health Connect is enabled,
- whether permissions are confirmed,
- when the last snapshot was read,
- whether the snapshot is fresh enough for rules,
- when stale data is visible but ignored by rules.

Field Compass is not a medical app and should not interpret Health Connect data as diagnosis.

## Usage stats

Usage stats are treated as local evidence for input saturation.

The app should avoid shame framing. It should not say the user is bad for using apps. It should only ask whether recent input may be crowding out participation.

## No hidden scoring

Field Compass should not maintain hidden productivity, mood, or worth scores.

Doorway feedback memory is intended to improve fit, not rank the user.

## Future privacy checklist

Before any future network, sync, AI, analytics, crash reporting, or cloud feature is added, it should be documented here first.
