# Local Data Model

Field Compass currently uses SharedPreferences only. There is no account, no cloud sync, no Firebase, and no network requirement.

## ManualSignals

Preference file:

- `field_compass_manual_signals`

Fields:

- `ate`
- `moved`
- `needs_rest`
- `scattered`
- `avoiding`
- `clear`
- `doorway_done`
- `doorway_done_count`
- `last_updated`

Manual check-ins roll over after the local 4 AM practice-day boundary.

## Daily note

Preference file:

- `field_compass_daily_note`

Fields:

- `note`
- `last_updated`

The daily note rolls over after the local 4 AM practice-day boundary.

Prompt:

> What is reality asking right now?

## Event log

Preference file:

- `field_compass_event_log`

Fields:

- `raw_events`

The event log is a newline-separated local string of timestamped event labels. It is capped at 30 events.

## Compass summary

The app can copy a local plain-text summary to the clipboard. The summary includes:

- practice day
- current state
- confidence
- last updated time
- manual signals
- daily note
- doorway
- evidence
- missing data
- recent local history

This is meant for debugging, reflection, or sending context to a coding assistant.
