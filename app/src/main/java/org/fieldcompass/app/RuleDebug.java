package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.List;

public final class RuleDebug {
    private RuleDebug() {}

    public static List<String> explain(StateContext ctx, OperatingState state) {
        ArrayList<String> rows = new ArrayList<>();

        int matchedIndex = StateRuleRegistry.indexOf(state.ruleId);
        rows.add("Matched #" + (matchedIndex >= 0 ? matchedIndex + 1 : "?") + ": " + state.ruleId);

        int index = 1;
        for (StateRule rule : StateRuleRegistry.rules()) {
            boolean matched;
            try {
                matched = rule.matches(ctx);
            } catch (Exception e) {
                rows.add(index + ". " + rule.id() + " — error while checking: " + e.getClass().getSimpleName());
                index++;
                continue;
            }

            String marker = rule.id().equals(state.ruleId) ? "MATCH" : matched ? "would match later" : "no";
            rows.add(index + ". " + rule.id() + " — " + marker + " — " + rule.title());
            index++;
        }

        return rows;
    }
}
