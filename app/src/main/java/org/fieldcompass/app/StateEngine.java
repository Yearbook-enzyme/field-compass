package org.fieldcompass.app;

import android.content.Context;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

public final class StateEngine {
    private StateEngine() {}

    public static OperatingState evaluate(ManualSignals signals) {
        return evaluate(signals, "", "");
    }

    public static OperatingState evaluate(ManualSignals signals, String dailyNote) {
        return evaluate(signals, dailyNote, "");
    }

    public static OperatingState evaluate(ManualSignals signals, String dailyNote, String selectedDoorway) {
        return evaluateLegacy(signals, dailyNote, selectedDoorway);
    }

    public static OperatingState evaluate(Context context, ManualSignals signals, String dailyNote, String selectedDoorway) {
        return evaluate(new StateContext(context, signals, dailyNote, selectedDoorway));
    }

    public static OperatingState evaluate(StateContext ctx) {
        return StateRuleRegistry.evaluate(ctx);
    }

    private static OperatingState evaluateLegacy(ManualSignals signals, String dailyNote, String selectedDoorway) {
        String doorway = selectedDoorway == null || selectedDoorway.trim().isEmpty()
                ? "Open the app so Field Compass can evaluate full local context."
                : selectedDoorway.trim();

        return new OperatingState(
                "rule.legacy.003",
                "Legacy evaluation path",
                "Called without Android Context, so passive/custom signal evidence is unavailable.",
                "Manual Compass Active",
                "low",
                withSummary(signals, dailyNote, Arrays.asList("Legacy state evaluation path was used.")),
                Arrays.asList("Android context", "Passive signals", "Custom check-ins"),
                doorway
        );
    }

    private static List<String> withSummary(ManualSignals signals, String dailyNote, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        evidence.add("Manual signal summary: " + signals.compactSummary());
        if (dailyNote != null && !dailyNote.trim().isEmpty()) {
            evidence.add("Reality asking note: " + dailyNote.trim());
        }
        evidence.addAll(baseEvidence);
        return evidence;
    }
}
