# Rule Engine

Field Compass now uses a rule registry.

## Key files

- `StateContext.java`
- `StateRule.java`
- `StateRules.java`
- `StateRuleRegistry.java`
- `StateEngine.java`
- `RuleDebug.java`

## Flow

1. MainActivity builds a `StateContext`.
2. `StateEngine.evaluate(StateContext)` calls `StateRuleRegistry.evaluate`.
3. The registry checks rules in order.
4. The first matching rule returns an `OperatingState`.
5. The UI shows the matched rule ID, rule reason, and rule-debug list.

## Rule order

Rule order matters. Stronger override states come first.

Current order:

1. Rest
2. Hungry low fuel
3. Input saturation
4. Avoidance
5. Understimulated
6. Momentum
7. Launch
8. Morning launch
9. Evening docking
10. Ready
11. Low fuel missing
12. Movement debt
13. Stable base
14. Manual active fallback

## Debug view

The app's "Why This State?" section includes a "Rule debug" list.

Rows show:

- rule order
- rule ID
- whether it matched
- whether it would have matched later
- rule title

This makes rule tuning easier without needing logcat.
