# Current Task

Gentle local reminders now exist.

Current state:

- Android app builds and installs.
- MainActivity renders current operating state.
- Manual buttons mutate ManualSignals through CompassActions.
- Widget buttons mutate ManualSignals through the same CompassActions path.
- App shortcuts expose quick actions for Ate, Moved, Done, Reset, and Open.
- ManualSignals is persisted with SharedPreferences.
- Stale check-ins roll over after the local 4 AM practice-day boundary.
- Daily note asks: "What is reality asking right now?"
- Daily note is persisted locally and rolls over after the 4 AM practice-day boundary.
- StateEngine can use the daily note as evidence and doorway framing.
- Compass summary can be copied to the clipboard.
- Optional gentle local reminders can be enabled or disabled.
- A test reminder can be sent immediately.
- Reminders are quiet for 90 minutes after doorway completion.
- Reminders use local AlarmManager scheduling and local notifications.
- Reminders re-schedule after reboot if enabled.
- Doorway completion is tracked locally.
- Recent local events are stored and displayed.
- Local history can be cleared.
- Widget tap opens MainActivity.
- MainActivity reloads persisted state on resume.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- Widget support depends on launcher behavior.
- Shortcuts depend on launcher support.
- Reminder timing is inexact.
- No Health Connect.
- No usage stats.
- No launcher behavior.
- No import/export file yet.

Next implementation target:

Add JSON export/import for local data.

Needed pieces:

1. Build a local JSON export string.
2. Copy export to clipboard.
3. Add import field and import button.
4. Restore ManualSignals, DailyNote, EventLog, and Reminder settings where safe.
5. Keep export/import local-only.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
