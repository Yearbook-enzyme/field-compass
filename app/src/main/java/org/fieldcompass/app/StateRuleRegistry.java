package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StateRuleRegistry {
    private static final List<StateRule> RULES = buildRules();

    private StateRuleRegistry() {}

    public static OperatingState evaluate(StateContext ctx) {
        for (StateRule rule : RULES) {
            if (rule.matches(ctx)) {
                return rule.build(ctx);
            }
        }

        return fallback(ctx);
    }

    public static List<StateRule> rules() {
        return RULES;
    }

    public static int indexOf(String ruleId) {
        for (int i = 0; i < RULES.size(); i++) {
            if (RULES.get(i).id().equals(ruleId)) {
                return i;
            }
        }

        return -1;
    }

    private static List<StateRule> buildRules() {
        ArrayList<StateRule> rules = new ArrayList<>();

        rules.add(new StateRules.RestRule());
        rules.add(new StateRules.HungryLowFuelRule());
        rules.add(new StateRules.InputSaturationRule());
        rules.add(new StateRules.AvoidanceRule());
        rules.add(new StateRules.UnderstimulatedRule());
        rules.add(new StateRules.MomentumRule());
        rules.add(new StateRules.LaunchRule());
        rules.add(new StateRules.MorningLaunchRule());
        rules.add(new StateRules.EveningDockingRule());
        rules.add(new StateRules.ReadyRule());
        rules.add(new StateRules.LowFuelMissingRule());
        rules.add(new StateRules.MovementDebtRule());
        rules.add(new StateRules.StableBaseRule());
        rules.add(new StateRules.ManualActiveRule());

        return Collections.unmodifiableList(rules);
    }

    private static OperatingState fallback(StateContext ctx) {
        return new OperatingState(
                "rule.fallback.001",
                "Fallback rule",
                "No registered rule matched, which should be rare.",
                "Manual Compass Active",
                "low",
                StateRules.evidence(ctx, java.util.Arrays.asList(
                        "No registered rule matched.",
                        "This is a safe fallback rather than a hidden failure."
                )),
                java.util.Arrays.asList(
                        "Rule registry coverage",
                        "Manual signal state",
                        "Passive signal state"
                ),
                ctx.chooseDoorwayForRule("rule.fallback.001", "Tap the check-ins that match reality, then choose one small doorway.")
        );
    }
}
