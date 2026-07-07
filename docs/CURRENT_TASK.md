# Current Task

Manual check-ins are now interactive.

Current state:

- Android app builds and installs.
- MainActivity renders the current operating state.
- Manual buttons mutate an in-memory ManualSignals object.
- StateEngine evaluates those manual signals.
- The app now changes its state, evidence, missing data, and doorway in response to check-ins.

Current limitations:

- No persistence yet.
- Check-ins reset when the app process restarts.
- No Health Connect.
- No usage stats.
- No widget.
- No launcher behavior.
- No network access.

Next implementation target:

Add local persistence for manual check-ins.

Needed pieces:

1. Store manual signals in SharedPreferences.
2. Load previous signals on app startup.
3. Add simple "last updated" timestamp.
4. Keep reset behavior.
5. Regenerate state after loading.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
