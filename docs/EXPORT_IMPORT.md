# Local JSON Export / Import

Field Compass can export and import its local data as JSON.

## Export

The app has a "Copy JSON export" button. It copies a local JSON object to the clipboard.

Current exported sections:

- `manual_signals`
- `daily_note`
- `event_log`
- `reminders`

The export also includes:

- `schema_version`
- `app`
- `practice_day`
- `exported_at`

## Import

Paste a Field Compass JSON export into the import box and tap "Import JSON backup".

Import restores:

- manual check-ins
- daily note
- local event log
- reminder enabled/disabled state

After import:

- widgets update
- reminders are scheduled or canceled based on imported settings
- an "Imported JSON backup" event is written

## Safety notes

- Import is local-only.
- No network is used.
- Unsupported schema versions are rejected.
- This is intentionally simple and should eventually move to a more robust backup model.
