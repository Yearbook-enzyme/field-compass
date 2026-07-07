# Current Task

The UI is now action-first and less debug-scroll heavy.

Current state:

- Android app builds and installs.
- The top of the app shows an At a Glance section with state, confidence, practice day, doorway, note, and last updated time.
- Quick check-ins are near the top.
- The daily note is near the top.
- Evidence and missing data are grouped below the action loop.
- Local history is grouped below evidence.
- Reminder and backup features are grouped under Tools / Backup.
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
- JSON export/import can back up and restore local SharedPreferences data.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- Widget support depends on launcher behavior.
- Shortcuts depend on launcher support.
- Reminder timing is inexact.
- JSON import/export is clipboard-based only.
- No Health Connect.
- No usage stats.
- No launcher behavior.

Next implementation target:

Add a small rule-debug screen or state explanation mode.

Needed pieces:

1. Show which rule fired in StateEngine.
2. Attach stable rule IDs to states.
3. Include rule ID in copied compass summary.
4. Make it easier to tune rules without guessing.
5. Keep user-facing explanation gentle and non-technical by default.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
