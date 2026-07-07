# Current Task

A home-screen widget now exists.

Current state:

- Android app builds and installs.
- MainActivity renders current operating state.
- Manual buttons mutate ManualSignals.
- ManualSignals is persisted with SharedPreferences.
- StateEngine evaluates check-ins.
- The app displays last updated time.
- Doorway completion is tracked locally.
- Recent local events are stored and displayed.
- Local history can be cleared.
- AppWidgetProvider shows state, confidence, doorway, and last-updated time.
- Widget updates when check-ins change.
- Widget tap opens MainActivity.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- Widget has no direct check-in buttons yet.
- No Health Connect.
- No usage stats.
- No launcher behavior.
- No import/export.

Next implementation target:

Add direct widget actions.

Needed pieces:

1. Widget buttons for "I ate", "I moved", and "Doorway done".
2. Broadcast receiver handling for widget actions.
3. Shared code path so widget actions update storage, event log, and widget.
4. Keep MainActivity in sync when opened.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
