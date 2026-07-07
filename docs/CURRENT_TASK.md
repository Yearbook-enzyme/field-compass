# Current Task

Manual check-ins now persist locally.

Current state:

- Android app builds and installs.
- MainActivity renders current operating state.
- Manual buttons mutate ManualSignals.
- ManualSignals is persisted with SharedPreferences.
- StateEngine evaluates check-ins.
- The app displays last updated time.
- Doorway completion is tracked locally.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- No history timeline yet.
- No Health Connect.
- No usage stats.
- No widget.
- No launcher behavior.
- No import/export.

Next implementation target:

Add a simple local history timeline.

Needed pieces:

1. Append notable events to local storage.
2. Show recent events in the UI.
3. Track events like check-in toggled, doorway done, reset.
4. Keep history lightweight and local.
5. Add a clear-history button.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
