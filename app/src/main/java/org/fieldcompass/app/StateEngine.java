package org.fieldcompass.app;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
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
        ManualSignals signals = ctx.signals;

        if (ctx.restRequested()) {
            return state(
                    "rule.rest.002",
                    "Rest hint overrides expansion",
                    "A direct rest signal or custom rest hint should prevent the app from pushing harder.",
                    "Rest Is Legitimate",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.needsRest ? "You manually flagged a need for rest." : "A custom check-in is mapped to rest.",
                            ctx.fuelSatisfied() ? "Fuel is at least partially accounted for." : "Food status is still not confirmed.",
                            ctx.movementSatisfied() ? "Movement is accounted for by check-in, steps, or custom hint." : "Movement has not been checked in yet."
                    )),
                    Arrays.asList(
                            ctx.fuelSatisfied() ? "Sleep/recovery data" : "Food status",
                            "Sleep/recovery data",
                            ctx.hasNote() ? "Whether the note can be reduced to maintenance only" : "What can be maintained without force"
                    ),
                    ctx.chooseDoorway("Choose maintenance or intentional rest. Avoid big life conclusions for now.")
            );
        }

        if (signals.hungry && !ctx.fuelSatisfied()) {
            return state(
                    "rule.low_fuel.003",
                    "Hungry without fuel evidence",
                    "A hunger signal plus no fuel evidence makes body fuel the first honest missing data.",
                    "Low Fuel Possible",
                    "high",
                    evidence(ctx, Arrays.asList(
                            "You flagged hunger.",
                            "Food/fuel has not been checked in by manual or custom signal.",
                            ctx.movementSatisfied() ? "Movement is already accounted for, which may increase fuel demand." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    ctx.chooseDoorway("Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }

        if (ctx.inputSaturated()) {
            return state(
                    "rule.input_saturation.002",
                    "Input saturation detected",
                    "Manual input flags, custom hints, or high recent usage should resolve toward reducing input before analysis.",
                    "Input Saturation",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.tooMuchInput ? "You flagged too much input." : "Input saturation came from passive/custom signals.",
                            signals.overstimulated ? "You flagged overstimulation." : "Overstimulation was not manually flagged.",
                            ctx.movementSatisfied() ? "Movement is already accounted for." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList("Recent input loop", "Body arousal level", "Whether the next task is too vague"),
                    ctx.chooseDoorway(ctx.movementSatisfied()
                            ? "Reduce input and write one next physical action."
                            : "Put the phone down and walk eight minutes.")
            );
        }

        if (ctx.avoidancePresent()) {
            String name = signals.scaryTask ? "Scary Task Avoidance" : signals.vagueTask ? "Vague Task Avoidance" : "Avoidance Loop";
            return state(
                    "rule.avoidance.003",
                    "Avoidance is specific enough to shrink",
                    "Avoidance is more useful when split into vague-task, scary-task, or custom avoidance friction.",
                    name,
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.scaryTask ? "You flagged the task as scary." : signals.vagueTask ? "You flagged the task as vague." : "Avoidance came from manual or custom signal.",
                            ctx.fuelSatisfied() ? "Food/fuel is not the first obvious missing lever." : "Food status is still missing.",
                            ctx.movementSatisfied() ? "Movement is already accounted for." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList(
                            ctx.fuelSatisfied() ? "Concrete next task" : "Food status",
                            ctx.movementSatisfied() ? "Real task friction" : "Movement status",
                            ctx.hasNote() ? "Whether the note is too large" : "What reality is asking in one sentence"
                    ),
                    ctx.chooseDoorway(signals.scaryTask
                            ? "Make the task safer: do a harmless 2-minute version."
                            : signals.vagueTask
                            ? "Name the next physical action, then do only that."
                            : ctx.movementSatisfied()
                            ? "Write the next concrete step and do only that."
                            : "Move for eight minutes, then write the next concrete step.")
            );
        }

        if (signals.understimulated && !ctx.movementSatisfied()) {
            return state(
                    "rule.understimulated.002",
                    "Understimulation needs embodied momentum",
                    "Understimulation without manual, passive, or custom movement evidence needs a physical doorway first.",
                    "Understimulated / Needs Momentum",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "You flagged understimulation.",
                            "Movement is not accounted for by check-in, steps, or custom hint.",
                            "A small embodied action may create enough signal to choose the next move."
                    )),
                    Arrays.asList("Movement status", "Environment friction", "Task clarity"),
                    ctx.chooseDoorway("Walk eight minutes or clean one visible surface.")
            );
        }

        if (signals.doorwayDone && !signals.scattered && !ctx.inputSaturated() && !ctx.restRequested()) {
            return state(
                    "rule.momentum.002",
                    "Doorway completion created momentum",
                    "A completed doorway without active warning flags should be treated as local momentum, not a demand to escalate.",
                    "Participation Momentum",
                    "high",
                    evidence(ctx, Arrays.asList(
                            "You marked a doorway complete.",
                            "No scattered-attention, input-saturation, or rest-warning override is active.",
                            signals.doorwayDoneCount > 1
                                    ? "Multiple doorway completions are stored locally."
                                    : "One doorway completion is stored locally."
                    )),
                    Arrays.asList("Which doorway helped most", "Whether momentum should continue or integrate", "Doorway feedback"),
                    ctx.chooseDoorway("Keep it small: do one more concrete action, or pause and integrate.")
            );
        }

        if (ctx.clarityPresent() && ctx.fuelSatisfied() && ctx.movementSatisfied()) {
            return state(
                    "rule.launch.002",
                    "Fuel, movement, and clarity align",
                    "Manual, passive, or custom evidence suggests fuel, movement, and clarity are all present.",
                    "Good Launch Window",
                    "high",
                    evidence(ctx, Arrays.asList(
                            ctx.clarityPresent() ? "Clarity is present from manual or custom signal." : "Clarity is not present.",
                            "Fuel is accounted for by manual or custom signal.",
                            "Movement is accounted for by manual check-in, step signal, or custom hint."
                    )),
                    Arrays.asList("Calendar pressure", ctx.hasNote() ? "Exact first step from the note" : "Exact project priority"),
                    ctx.chooseDoorway(ctx.hasNote()
                            ? "Turn the note into a 20-minute build block before opening feeds."
                            : "Start a 20-minute build block before opening feeds.")
            );
        }

        if (!ctx.fuelSatisfied() && !signals.hasAnySignal()) {
            return defaultByTime(ctx);
        }

        if (!ctx.fuelSatisfied()) {
            return state(
                    "rule.low_fuel.004",
                    "Fuel status missing",
                    "Food/fuel has not been checked in, so energy judgments are low-confidence.",
                    "Low Fuel Possible",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Food/fuel has not been checked in by manual or custom signal.",
                            ctx.movementSatisfied() ? "Movement is accounted for, which may increase fuel demand." : "Movement is not yet accounted for.",
                            signals.hydrated ? "Hydration has been checked in." : "Hydration is still unknown."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    ctx.chooseDoorway("Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }

        if (!ctx.movementSatisfied()) {
            return state(
                    "rule.movement_debt.002",
                    "Fuel checked but movement missing",
                    "After fuel is checked in, lack of manual/passive/custom movement evidence makes embodied momentum the next safe lever.",
                    "Movement Debt Possible",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Fuel is accounted for by manual or custom signal.",
                            "Movement is not accounted for by manual check-in, step signal, or custom hint.",
                            ctx.environmentSupported() ? "Environment support is present." : "Environment friction may still be present."
                    )),
                    Arrays.asList("Steps", "Sedentary time", ctx.hasNote() ? "Whether the note needs embodied momentum" : "Recovery data"),
                    ctx.chooseDoorway(ctx.hasNote()
                            ? "Walk eight minutes while holding the note lightly, then act on the smallest visible doorway."
                            : "Walk eight minutes or clean one visible surface.")
            );
        }

        if (ctx.socialSatisfied() && ctx.environmentSupported() && signals.outside) {
            return state(
                    "rule.stable_base.002",
                    "Multiple stabilizers are present",
                    "Social contact, outside exposure, and environmental support suggest the base is relatively stable.",
                    "Stable Base",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Social contact is accounted for by manual or custom signal.",
                            "Outside exposure has been checked in.",
                            "Environment support is accounted for by manual or custom signal."
                    )),
                    Arrays.asList("Exact project priority", "Recovery status", "Time pressure"),
                    ctx.chooseDoorway("Use the stable base for one deliberately small build action.")
            );
        }

        return state(
                "rule.manual_active.002",
                "Compass has enough signal",
                "No override rule fired, but manual, passive, or custom signals are enough to choose a small doorway.",
                "Manual Compass Active",
                "medium",
                evidence(ctx, Arrays.asList(
                        "Signals are influencing the state engine.",
                        "Fuel and movement are both accounted for.",
                        "No rest, avoidance, input-saturation, or scattered-attention override is active."
                )),
                Arrays.asList("Calendar pressure", "Sleep/recovery data", ctx.hasNote() ? "Whether the note is still the right object" : "Current project friction"),
                ctx.chooseDoorway(ctx.hasNote()
                        ? "Choose one action that answers the note: Make, Maintain, Contact, Rest, or Capture."
                        : "Choose one verb: Make, Maintain, Contact, Rest, or Capture.")
        );
    }

    private static OperatingState defaultByTime(StateContext ctx) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour < 11) {
            return state(
                    "rule.time.morning_launch.002",
                    "Morning launch window",
                    "Earlier day windows are usually easier to shape before input loops accumulate.",
                    "Good Launch Window",
                    "low",
                    evidence(ctx, Arrays.asList(
                            "The day is still early enough to shape.",
                            "No manual check-ins have been entered yet.",
                            "The app does not yet know food, movement, or recovery status."
                    )),
                    Arrays.asList("Food status", "Movement status", ctx.hasNote() ? "Whether the note names a first action" : "What reality is asking now"),
                    ctx.chooseDoorway(ctx.hasNote()
                            ? "Check in food and movement, then answer the note before feeds."
                            : "Check in food and movement, then open the real project before feeds.")
            );
        }

        if (hour >= 21) {
            return state(
                    "rule.time.docking.002",
                    "Evening docking sequence",
                    "Late day windows are usually better for integration and setup than expansion.",
                    "Docking Sequence",
                    "low",
                    evidence(ctx, Arrays.asList(
                            "It is late in the day.",
                            "No manual check-ins have been entered yet.",
                            "Evening is usually better for integration than more input."
                    )),
                    Arrays.asList("Tomorrow's calendar", "Sleep pressure", ctx.hasNote() ? "Whether the note belongs to tomorrow" : "Current room state"),
                    ctx.chooseDoorway(ctx.hasNote()
                            ? "Convert the note into tomorrow's first object, then reduce input."
                            : "Prepare tomorrow's first object, then reduce input.")
            );
        }

        return state(
                "rule.ready.002",
                "Waiting for reality-matching signal",
                "No check-ins are active, so the app should ask for reality-matching signals before asserting too much.",
                "Manual Compass Ready",
                "low",
                evidence(ctx, Arrays.asList(
                        "The app is waiting for manual check-ins.",
                        "The state engine can react to manual, passive, and custom signals.",
                        "Passive integrations remain optional and local."
                )),
                Arrays.asList("Food status", "Movement status", ctx.hasNote() ? "Whether the note needs shrinking" : "Avoidance/scatter status"),
                ctx.chooseDoorway(ctx.hasNote()
                        ? "Tap the check-ins that match reality, then shrink the note into one action."
                        : "Tap the check-ins that match reality right now.")
        );
    }

    private static OperatingState evaluateLegacy(ManualSignals signals, String dailyNote, String selectedDoorway) {
        String doorway = selectedDoorway == null || selectedDoorway.trim().isEmpty()
                ? "Open the app so Field Compass can evaluate full local context."
                : selectedDoorway.trim();

        return state(
                "rule.legacy.002",
                "Legacy evaluation path",
                "Called without Android Context, so passive/custom signal evidence is unavailable.",
                "Manual Compass Active",
                "low",
                withSummary(signals, dailyNote, Arrays.asList("Legacy state evaluation path was used.")),
                Arrays.asList("Android context", "Passive signals", "Custom check-ins"),
                doorway
        );
    }

    private static OperatingState state(
            String ruleId,
            String ruleTitle,
            String ruleReason,
            String name,
            String confidence,
            List<String> evidence,
            List<String> missingData,
            String doorway
    ) {
        return new OperatingState(ruleId, ruleTitle, ruleReason, name, confidence, evidence, missingData, doorway);
    }

    private static List<String> evidence(StateContext ctx, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        evidence.add("Manual signal summary: " + ctx.signals.compactSummary());
        if (ctx.hasNote()) {
            evidence.add("Reality asking note: " + ctx.dailyNote);
        }
        evidence.addAll(ctx.passiveEvidence());
        evidence.addAll(baseEvidence);
        return evidence;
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
