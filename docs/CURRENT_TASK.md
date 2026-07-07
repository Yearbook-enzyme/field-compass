# Current Task

A lightweight local history timeline now exists.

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
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- Local history is a simple SharedPreferences string, not a database.
- No Health Connect.
- No usage stats.
- No widget.
- No launcher behavior.
- No import/export.

Next implementation target:

Add a home-screen widget.

Needed pieces:

1. AppWidgetProvider.
2. Widget layout showing state, confidence, and doorway.
3. Refresh widget when check-ins change.
4. Widget tap opens MainActivity.
5. Keep widget local-only.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
