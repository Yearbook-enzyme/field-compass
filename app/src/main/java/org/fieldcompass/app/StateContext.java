package org.fieldcompass.app;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public final class StateContext {
    public final Context appContext;
    public final ManualSignals signals;
    public final String dailyNote;
    public final String selectedDoorway;
    public final int stepsSinceBaseline;
    public final int usageForegroundMinutes;
    public final String usageTop;
    public final int movementStepsThreshold;
    public final int inputSaturationMinutesThreshold;

    public StateContext(Context context, ManualSignals signals, String dailyNote, String selectedDoorway) {
        this.appContext = context.getApplicationContext();
        this.signals = signals;
        this.dailyNote = dailyNote == null ? "" : dailyNote.trim();
        this.selectedDoorway = selectedDoorway == null ? "" : selectedDoorway.trim();
        this.stepsSinceBaseline = IntegrationStore.stepsSinceBaseline(appContext);
        this.usageForegroundMinutes = IntegrationStore.usageForegroundMinutes(appContext);
        this.usageTop = IntegrationStore.usageTop(appContext);
        this.movementStepsThreshold = SettingsStore.stepMovementThreshold(appContext);
        this.inputSaturationMinutesThreshold = SettingsStore.usageInputThresholdMinutes(appContext);
    }

    public boolean hasNote() {
        return !dailyNote.trim().isEmpty();
    }

    public boolean hasSelectedDoorway() {
        return !selectedDoorway.trim().isEmpty();
    }

    public boolean hasCustomHint(String hint) {
        return CustomCheckinStore.hasActiveHint(appContext, hint);
    }

    public boolean movementSatisfied() {
        return signals.moved
                || stepsSinceBaseline >= movementStepsThreshold
                || HealthSnapshotStore.steps24h(appContext) >= movementStepsThreshold
                || hasCustomHint(CustomCheckinStore.HINT_MOVEMENT);
    }

    public boolean fuelSatisfied() {
        return signals.ate || hasCustomHint(CustomCheckinStore.HINT_FUEL);
    }

    public boolean restRequested() {
        long sleepMinutes = HealthSnapshotStore.sleepMinutes(appContext);
        boolean shortSleepSnapshot = sleepMinutes >= 0 && sleepMinutes < 360;

        return signals.needsRest || shortSleepSnapshot || hasCustomHint(CustomCheckinStore.HINT_REST);
    }

    public boolean clarityPresent() {
        return signals.clear || hasCustomHint(CustomCheckinStore.HINT_CLARITY);
    }

    public boolean inputSaturated() {
        return signals.tooMuchInput
                || signals.overstimulated
                || usageForegroundMinutes >= inputSaturationMinutesThreshold
                || hasCustomHint(CustomCheckinStore.HINT_INPUT);
    }

    public boolean avoidancePresent() {
        return signals.avoiding
                || signals.vagueTask
                || signals.scaryTask
                || hasCustomHint(CustomCheckinStore.HINT_AVOIDANCE);
    }

    public boolean socialSatisfied() {
        return signals.socialContact || hasCustomHint(CustomCheckinStore.HINT_SOCIAL);
    }

    public boolean environmentSupported() {
        return signals.cleanSurface || hasCustomHint(CustomCheckinStore.HINT_ENVIRONMENT);
    }

    public boolean bodySignalPresent() {
        return signals.hungry || signals.needsRest || hasCustomHint(CustomCheckinStore.HINT_BODY);
    }

    public String chooseDoorway(String suggested) {
        if (hasSelectedDoorway()) {
            return selectedDoorway;
        }

        String customDoorway = CustomCheckinStore.firstActiveDoorwayHint(appContext);
        if (customDoorway != null && !customDoorway.trim().isEmpty()) {
            return customDoorway.trim();
        }

        return suggested;
    }

    public List<String> passiveEvidence() {
        ArrayList<String> evidence = new ArrayList<>();

        if (IntegrationStore.hasStepSample(appContext)) {
            if (stepsSinceBaseline >= movementStepsThreshold) {
                evidence.add("Step signal suggests movement: " + stepsSinceBaseline + " steps since local baseline.");
            } else {
                evidence.add("Step signal is below movement threshold: " + stepsSinceBaseline + " / " + movementStepsThreshold + " steps.");
            }
        }

        if (IntegrationStore.hasUsageSample(appContext)) {
            if (usageForegroundMinutes >= inputSaturationMinutesThreshold) {
                evidence.add("Usage signal suggests input saturation: " + usageForegroundMinutes + " foreground minutes in the sampled window.");
            } else {
                evidence.add("Usage signal is below input-saturation threshold: " + usageForegroundMinutes + " / " + inputSaturationMinutesThreshold + " minutes.");
            }

            if (usageTop != null && !usageTop.trim().isEmpty()) {
                evidence.add("Top usage snapshot: " + usageTop);
            }
        }

        evidence.addAll(HealthSnapshotStore.evidence(appContext));

        String custom = CustomCheckinStore.summary(appContext);
        if (!"No custom check-ins".equals(custom)) {
            evidence.add("Custom check-ins: " + custom);
        }

        if (evidence.isEmpty()) {
            evidence.add("No passive, health, or custom signal is currently contributing.");
        }

        return evidence;
    }
}
