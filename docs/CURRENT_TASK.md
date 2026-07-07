# Current Task

A shared action path now exists.

Current state:

- Android app builds and installs.
- MainActivity renders current operating state.
- Manual buttons mutate ManualSignals through CompassActions.
- Widget buttons mutate ManualSignals through the same CompassActions path.
- ManualSignals is persisted with SharedPreferences.
- StateEngine evaluates check-ins.
- The app displays last updated time.
- Doorway completion is tracked locally.
- Recent local events are stored and displayed.
- Local history can be cleared.
- AppWidgetProvider shows state, doorway, and last-updated time.
- Widget actions support "Ate", "Moved", and "Done".
- Widget tap opens MainActivity.
- MainActivity reloads persisted state on resume.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- Widget support depends on launcher behavior.
- No app shortcuts yet.
- No notifications.
- No Health Connect.
- No usage stats.
- No launcher behavior.
- No import/export.

Next implementation target:

Add Android app shortcuts.

Needed pieces:

1. Static shortcuts for "I ate", "I moved", "Doorway done", and "Open compass".
2. Shortcut receiver or activity intent path.
3. Shared CompassActions path for shortcut actions.
4. Confirm actions update local state and event history.
5. Keep all actions local-only.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
