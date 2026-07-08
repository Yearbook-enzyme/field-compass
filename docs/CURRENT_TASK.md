# Current Task

v0.4-alpha.3 adds ambient control surfaces and cleaner background structure.

Current state:

- Android app builds and installs.
- Quick Settings tile service exists.
- Compact mode changes the UI layout.
- Event history uses structured JSON with legacy migration.
- Boot handling moved into `BootReceiver`.
- ReminderReceiver handles reminder alarms only.
- Ambient architecture doc exists.
- Existing widget, shortcuts, reminders, notification actions, deep links, and Health Connect foundation remain.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- Quick Settings tile only opens the app.
- Compact mode is still simple.
- Structured history is stored in SharedPreferences, not SQLite.
- Health Connect reads are still not implemented.
- Future launcher behavior is documented but not implemented.

Next implementation target:

After testing v0.4-alpha.3, tag and release it.

Then choose between:

1. Quick Settings tile actions/cycle modes
2. actual Health Connect reads
3. Tasker/NFC integration docs and test actions
4. structured history insights
5. launcher mode prototype

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
