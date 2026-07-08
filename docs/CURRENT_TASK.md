# Current Task

v0.3 core architecture is now implemented.

Current state:

- Android app builds and installs.
- Rule IDs, rule titles, and rule reasons are attached to OperatingState.
- StateEngine considers expanded manual signals.
- Settings can tune practice-day boundary, rollover behavior, reminder interval, quiet-after-doorway duration, and compact mode.
- Doorway presets can be selected.
- Doorway feedback can be recorded.
- Daily start and daily close notes exist.
- Event history entries include lightweight event types.
- JSON backup/export uses schema v2 and includes settings, doorway state, and daily flow.
- Reminder timing uses local settings.
- Practice-day boundary is configurable.
- MainActivity shows rule explanation information.
- Manual buttons mutate ManualSignals through CompassActions.
- Widget buttons mutate ManualSignals through the same CompassActions path.
- App shortcuts expose quick actions for Ate, Moved, Done, Reset, and Open.
- Daily note asks: "What is reality asking right now?"
- Compass summary can be copied to the clipboard.
- Optional gentle local reminders can be enabled or disabled.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- UI is still plain Android views.
- StateEngine is still one large class.
- Local history is still stored as a SharedPreferences string.
- Widget support depends on launcher behavior.
- Shortcuts depend on launcher support.
- Reminder timing is inexact.
- No Health Connect yet.
- No usage stats yet.
- No quick settings tile yet.
- No deep links yet.

Next implementation target:

Split StateEngine into a more maintainable rule architecture.

Needed pieces:

1. StateContext object.
2. StateRule interface.
3. RuleResult or OperatingState builder.
4. One class per major rule family.
5. Preserve current rule IDs.
6. Keep behavior stable while making rules easier to tune.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
