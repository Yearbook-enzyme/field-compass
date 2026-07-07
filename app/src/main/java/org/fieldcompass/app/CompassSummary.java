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
        out.append("Practice day: ").append(PracticeDay.currentPracticeDayLabel()).append("\n");
        out.append("State: ").append(state.name).append("\n");
        out.append("Confidence: ").append(state.confidence).append("\n");
        out.append("Last updated: ").append(SignalStore.formatLastUpdated(signals.lastUpdatedMillis)).append("\n");
        out.append("Manual signals: ").append(signals.compactSummary()).append("\n\n");

        out.append("## Reality asking note\n");
        if (note != null && note.hasText()) {
            out.append(note.cleanText()).append("\n");
            out.append("Note updated: ").append(DailyNoteStore.formatLastUpdated(note.lastUpdatedMillis)).append("\n");
        } else {
            out.append("No daily note saved.\n");
        }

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
