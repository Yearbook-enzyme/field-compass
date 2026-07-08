package org.fieldcompass.app;

import android.content.Context;

import java.util.List;

public final class CompassSummary {
    private CompassSummary() {}

    public static String build(
            Context context,
            ManualSignals signals,
            DailyNoteStore.DailyNote note,
            OperatingState state
    ) {
        StringBuilder out = new StringBuilder();

        out.append("# Field Compass Snapshot\n\n");
        out.append("Practice day: ").append(PracticeDay.currentPracticeDayLabel(context)).append("\n");
        out.append("State: ").append(state.name).append("\n");
        out.append("Rule: ").append(state.ruleId).append(" — ").append(state.ruleTitle).append("\n");
        out.append("Rule order: ").append(StateRuleRegistry.indexOf(state.ruleId) + 1).append(" / ").append(StateRuleRegistry.rules().size()).append("\n");
        out.append("Rule reason: ").append(state.ruleReason).append("\n");
        out.append("Confidence: ").append(state.confidence).append("\n");
        out.append("Last updated: ").append(SignalStore.formatLastUpdated(signals.lastUpdatedMillis)).append("\n");
        out.append("Manual signals: ").append(signals.compactSummary()).append("\n");
        out.append("Custom signals: ").append(CustomCheckinStore.summary(context)).append("\n");
        out.append("Step signal: ").append(IntegrationStore.stepSummary(context)).append("\n");
        out.append("Usage signal: ").append(IntegrationStore.usageSummary(context)).append("\n");
        out.append("Doorway preference: ").append(DoorwayStore.summary(context)).append("\n");
        out.append("Settings: ").append(SettingsStore.summary(context)).append("\n\n");

        out.append("## Reality asking note\n");
        if (note != null && note.hasText()) {
            out.append(note.cleanText()).append("\n");
            out.append("Note updated: ").append(DailyNoteStore.formatLastUpdated(note.lastUpdatedMillis)).append("\n");
        } else {
            out.append("No daily note saved.\n");
        }

        out.append("\n## Daily flow\n");
        out.append(DailyFlowStore.summary(context)).append("\n");

        out.append("\n## Doorway\n");
        out.append(state.doorway).append("\n");

        out.append("\n## Evidence\n");
        appendList(out, state.evidence);

        out.append("\n## Missing Data\n");
        appendList(out, state.missingData);

        out.append("\n## Recent Local History\n");
        appendList(out, EventLog.recentLabels(context));

        return out.toString();
    }

    private static void appendList(StringBuilder out, List<String> items) {
        for (String item : items) {
            out.append("- ").append(item).append("\n");
        }
    }
}
