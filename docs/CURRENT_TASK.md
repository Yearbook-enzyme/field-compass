# Current Task

App shortcuts and day rollover now exist.

Current state:

- Android app builds and installs.
- MainActivity renders current operating state.
- Manual buttons mutate ManualSignals through CompassActions.
- Widget buttons mutate ManualSignals through the same CompassActions path.
- App shortcuts expose quick actions for Ate, Moved, Done, Reset, and Open.
- ManualSignals is persisted with SharedPreferences.
- Stale check-ins roll over after the local 4 AM practice-day boundary.
- StateEngine evaluates check-ins.
- The app displays last updated time.
- Doorway completion is tracked locally.
- Recent local events are stored and displayed.
- Local history can be cleared.
- AppWidgetProvider shows state, doorway, and last-updated time.
- Widget actions support Ate, Moved, and Done.
- Widget tap opens MainActivity.
- MainActivity reloads persisted state on resume.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- Widget support depends on launcher behavior.
- Shortcuts depend on launcher support.
- No notifications.
- No Health Connect.
- No usage stats.
- No launcher behavior.
- No import/export.

Next implementation target:

Add an on-device daily compass note.

Needed pieces:

1. A freeform note field for "what is reality asking?"
2. Persist the note locally.
3. Include note updates in local history.
4. Include the note in evidence or doorway framing.
5. Keep note clearable and local-only.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
