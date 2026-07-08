# Current Task

The state engine is now rule-registry based.

Current state:

- Android app builds and installs.
- `StateRule` interface exists.
- `StateRules` contains individual rule classes.
- `StateRuleRegistry` owns rule order.
- `StateEngine` delegates context-aware evaluation to the registry.
- `RuleDebug` shows rule order and match status.
- MainActivity displays rule debug under "Why This State?"
- Compass summaries include rule order.
- Passive/custom signals still affect rules through `StateContext`.
- Step signal can satisfy movement evidence at 1200+ steps since local baseline.
- Usage signal can contribute to input saturation at 100+ foreground minutes.
- Custom check-ins can map to state hints and doorway hints.
- No network, account, Firebase, or proprietary analytics.

Current limitations:

- Rule classes are grouped in one Java file instead of one file per rule.
- Passive thresholds are still hardcoded.
- Custom hints are typed text, not picker UI.
- Health Connect is not integrated yet.
- Local history is still stored as a SharedPreferences string.

Next implementation target:

Make rule tuning more user-friendly.

Needed pieces:

1. Add local settings for passive thresholds.
2. Add hint-picker buttons or preset controls for custom check-ins.
3. Add a compact rule-debug toggle.
4. Add a "why not another state?" explanation.
5. Keep rule behavior explainable and local.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
