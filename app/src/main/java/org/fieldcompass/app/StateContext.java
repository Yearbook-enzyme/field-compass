package org.fieldcompass.app;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public final class StateContext {
    private static final long USAGE_EVIDENCE_MAX_AGE_MS = 2L * 60L * 60L * 1000L;
    private static final long HEALTH_EVIDENCE_MAX_AGE_MS = 12L * 60L * 60L * 1000L;
    private static final long STEP_EVIDENCE_MAX_AGE_MS = 4L * 60L * 60L * 1000L;

    public final Context appContext;
    public final ManualSignals signals;
    public final String dailyNote;
    public final String selectedDoorway;
    public final int stepsSinceBaseline;
    public final int usageForegroundMinutes;
    public final boolean usageSnapshotFresh;
    public final boolean healthSnapshotFresh;
    public final String usageTop;
    public final String usagePreviousApp;
    public final int movementStepsThreshold;
    public final int inputSaturationMinutesThreshold;

    public StateContext(Context context, ManualSignals signals, String dailyNote, String selectedDoorway) {
        this.appContext = context.getApplicationContext();
        this.signals = signals;
        this.dailyNote = dailyNote == null ? "" : dailyNote.trim();
        this.selectedDoorway = selectedDoorway == null ? "" : selectedDoorway.trim();
        this.stepsSinceBaseline = IntegrationStore.stepsSinceBaseline(appContext);
        this.usageForegroundMinutes = IntegrationStore.usageForegroundMinutes(appContext);
        this.usageSnapshotFresh = IntegrationStore.usageSnapshotFresh(appContext, USAGE_EVIDENCE_MAX_AGE_MS);
        this.healthSnapshotFresh = HealthSnapshotStore.fresh(appContext, HEALTH_EVIDENCE_MAX_AGE_MS);
        this.usageTop = IntegrationStore.usageTop(appContext);
        this.usagePreviousApp = IntegrationStore.usagePreviousApp(appContext);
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
                || HealthSnapshotStore.steps24hForRules(appContext, HEALTH_EVIDENCE_MAX_AGE_MS) >= movementStepsThreshold
                || hasCustomHint(CustomCheckinStore.HINT_MOVEMENT);
    }

    public boolean fuelSatisfied() {
        return signals.ate || hasCustomHint(CustomCheckinStore.HINT_FUEL);
    }

    public boolean restRequested() {
        long sleepMinutes = HealthSnapshotStore.sleepMinutesForRules(appContext, HEALTH_EVIDENCE_MAX_AGE_MS);
        boolean shortSleepSnapshot = sleepMinutes >= 0 && sleepMinutes < 360;

        return signals.needsRest || shortSleepSnapshot || hasCustomHint(CustomCheckinStore.HINT_REST);
    }

    public boolean clarityPresent() {
        return signals.clear || hasCustomHint(CustomCheckinStore.HINT_CLARITY);
    }

    public boolean inputSaturated() {
        return signals.tooMuchInput
                || signals.overstimulated
                || (usageSnapshotFresh && usageForegroundMinutes >= inputSaturationMinutesThreshold)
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
        return chooseDoorwayForRule("unknown_rule", suggested);
    }

    public String chooseDoorwayForRule(String ruleId, String suggested) {
        if (hasSelectedDoorway()) {
            return selectedDoorway;
        }

        String customDoorway = CustomCheckinStore.firstActiveDoorwayHint(appContext);
        if (customDoorway != null && !customDoorway.trim().isEmpty()) {
            return customDoorway.trim();
        }

        return DoorwayMemoryStore.adjustSuggestion(appContext, ruleId, suggested);
    }

    public List<String> passiveEvidence() {
        ArrayList<String> evidence = new ArrayList<>();

        if (IntegrationStore.hasStepSample(appContext)) {
            boolean stepFresh = freshMillis(IntegrationStore.stepLastSampleMillis(appContext), STEP_EVIDENCE_MAX_AGE_MS);
            if (!stepFresh) {
                evidence.add("Step counter snapshot is stale: " + SignalStore.formatLastUpdated(IntegrationStore.stepLastSampleMillis(appContext)) + ".");
            } else if (stepsSinceBaseline >= movementStepsThreshold) {
                evidence.add("Step signal suggests movement: " + stepsSinceBaseline + " steps since local baseline.");
            } else {
                evidence.add("Step signal is below movement threshold: " + stepsSinceBaseline + " / " + movementStepsThreshold + " steps.");
            }
        }

        if (IntegrationStore.hasUsageSample(appContext)) {
            if (!usageSnapshotFresh) {
                evidence.add("Usage snapshot is stale and ignored by rules: sampled " + SignalStore.formatLastUpdated(IntegrationStore.usageLastSampleMillis(appContext)) + ".");
            } else if (usageForegroundMinutes >= inputSaturationMinutesThreshold) {
                evidence.add("Usage signal suggests input saturation: " + usageForegroundMinutes + " foreground minutes in the sampled window.");
            } else {
                evidence.add("Usage signal is below input-saturation threshold: " + usageForegroundMinutes + " / " + inputSaturationMinutesThreshold + " minutes.");
            }

            if (usagePreviousApp != null && !usagePreviousApp.trim().isEmpty()) {
                evidence.add("Previous foreground app before Field Compass: " + usagePreviousApp);
            }

            if (usageTop != null && !usageTop.trim().isEmpty()) {
                evidence.add("Top usage snapshot: " + usageTop);
            }
        }

        evidence.addAll(HealthSnapshotStore.evidence(appContext, HEALTH_EVIDENCE_MAX_AGE_MS));

        evidence.addAll(DoorwayMemoryStore.evidence(appContext));

        String custom = CustomCheckinStore.summary(appContext);
        if (!"No custom check-ins".equals(custom)) {
            evidence.add("Custom check-ins: " + custom);
        }

        if (evidence.isEmpty()) {
            evidence.add("No passive, health, or custom signal is currently contributing.");
        }

        return evidence;
    }

    public List<String> signalFreshness() {
        ArrayList<String> rows = new ArrayList<>();

        if (signals.lastUpdatedMillis > 0L) {
            boolean rolled = PracticeDay.isBeforeCurrentPracticeDay(appContext, signals.lastUpdatedMillis);
            rows.add("Manual check-ins: " + SignalStore.formatLastUpdated(signals.lastUpdatedMillis) + (rolled ? " — from before current practice day." : " — current practice day."));
        } else {
            rows.add("Manual check-ins: no check-in timestamp yet.");
        }

        DailyNoteStore.DailyNote note = DailyNoteStore.load(appContext);
        if (note.hasText()) {
            boolean rolled = PracticeDay.isBeforeCurrentPracticeDay(appContext, note.lastUpdatedMillis);
            rows.add("Daily note: " + DailyNoteStore.formatLastUpdated(note.lastUpdatedMillis) + (rolled ? " — from before current practice day." : " — current practice day."));
        } else {
            rows.add("Daily note: no active note.");
        }

        if (IntegrationStore.hasStepSample(appContext)) {
            long last = IntegrationStore.stepLastSampleMillis(appContext);
            rows.add("Step counter: " + SignalStore.formatLastUpdated(last) + (freshMillis(last, STEP_EVIDENCE_MAX_AGE_MS) ? " — fresh." : " — stale."));
        } else {
            rows.add("Step counter: no sample yet.");
        }

        if (IntegrationStore.hasUsageSample(appContext)) {
            long last = IntegrationStore.usageLastSampleMillis(appContext);
            rows.add("App usage: " + SignalStore.formatLastUpdated(last) + (IntegrationStore.usageSnapshotFresh(appContext, USAGE_EVIDENCE_MAX_AGE_MS) ? " — fresh enough for rules." : " — stale and ignored by rules."));
        } else {
            rows.add("App usage: no usable sample yet.");
        }

        rows.addAll(HealthSnapshotStore.freshnessRows(appContext, HEALTH_EVIDENCE_MAX_AGE_MS));
        rows.add("Freshness policy: stale passive snapshots remain visible as evidence, but should not steer rules.");

        return rows;
    }

    private static boolean freshMillis(long last, long maxAgeMillis) {
        return last > 0L && System.currentTimeMillis() - last <= maxAgeMillis;
    }
}
