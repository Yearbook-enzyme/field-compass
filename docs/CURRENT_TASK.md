# Current Task

Platform integrations and custom manual logging are now started.

Current state:

- Android app builds and installs.
- Step-counter sampling is implemented through Android SensorManager.
- Activity Recognition permission is requested when needed.
- UsageStats sampling is implemented through Android UsageStatsManager.
- Usage Access settings can be opened from the app.
- Passive signals are stored locally and included in compass summaries.
- Four user-renamable custom check-ins exist.
- Custom check-ins are local, exportable, and included in summaries.
- JSON backup/export uses schema v3 and includes integrations and custom check-ins.
- Health Connect is documented as a later integration boundary.
- Rule IDs, rule titles, and rule reasons are attached to OperatingState.
- StateEngine considers expanded manual signals.
- Settings can tune practice-day boundary, rollover behavior, reminder interval, quiet-after-doorway duration, and compact mode.
- Doorway presets can be selected.
- Doorway feedback can be recorded.
- Daily start and daily close notes exist.
- Event history entries include lightweight event types.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- Step-counter sampling is manual and may require walking before an event arrives.
- Usage stats require manual permission through Android settings.
- Passive signals are displayed and exported but not heavily used by StateEngine yet.
- Custom check-ins do not yet influence rules automatically.
- Health Connect is not integrated yet.
- UI is still plain Android views.
- StateEngine is still one large class.
- Local history is still stored as a SharedPreferences string.

Next implementation target:

Use passive and custom signals more intelligently.

Needed pieces:

1. Add integration-aware rule context.
2. Let high step activity satisfy movement evidence.
3. Let high usage time contribute to input saturation evidence.
4. Let custom check-ins optionally map to state hints or doorway hints.
5. Keep all mappings local and user-editable.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
