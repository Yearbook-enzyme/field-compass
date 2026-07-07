# Current Task

A local daily compass note and copyable summary now exist.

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
- No notifications.
- No Health Connect.
- No usage stats.
- No launcher behavior.
- No import/export file yet.

Next implementation target:

Add gentle local notifications.

Needed pieces:

1. Notification channel.
2. User-controlled reminder toggle.
3. A lightweight reminder receiver.
4. Reminder text based on current state and daily note.
5. No nagging if a doorway was recently completed.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
