# Current Task

Passive and custom signals now affect rules through StateContext.

Current state:

- Android app builds and installs.
- `StateContext` combines manual signals, passive signals, custom hints, daily note, and selected doorway.
- Step signal can satisfy movement evidence at 1200+ steps since local baseline.
- Usage signal can contribute to input saturation at 100+ foreground minutes.
- Custom check-ins can map to state hints.
- Custom check-ins can map to doorway hints.
- StateEngine uses integration-aware evaluation when called with Android Context.
- MainActivity, widgets, notifications, and summaries use integration-aware evaluation.
- Custom check-ins are local, exportable, and included in summaries.
- Health Connect is still not integrated.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- Passive thresholds are hardcoded.
- Custom hints are typed text, not picker UI.
- Custom check-ins do not yet have automatic learning suggestions.
- Health Connect is not integrated yet.
- StateEngine is still one large class.
- Local history is still stored as a SharedPreferences string.

Next implementation target:

Split StateEngine into a maintainable rule architecture.

Needed pieces:

1. StateRule interface.
2. StateRuleRegistry list.
3. StateContext stays as the input.
4. Each rule becomes a small class.
5. Preserve current rule IDs and behavior.
6. Add a rule-debug section that shows rule order and first match.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
