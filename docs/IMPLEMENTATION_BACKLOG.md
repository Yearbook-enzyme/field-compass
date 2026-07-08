# Implementation Backlog

## Implemented in v0.3 core patch

- Rule IDs and rule reasons
- Expanded manual signals
- Settings section
- Doorway presets
- Doorway feedback
- Daily start and close notes
- More structured event log entries
- JSON backup schema v2
- Settings-aware reminder timing
- 4 AM boundary made configurable

## Next high-value items

1. Split `StateEngine` into individual rule objects.
2. Add a dedicated rule-debug screen.
3. Add notification action buttons.
4. Add a Quick Settings tile.
5. Add share-target support for sending text into the daily note.
6. Add deep links such as `fieldcompass://checkin/ate`.
7. Move local history from SharedPreferences string to JSON array or SQLite.
8. Add a doorway effectiveness view.
9. Add an "I only have 2 minutes" mode.
10. Add Health Connect only after the manual model feels useful.
