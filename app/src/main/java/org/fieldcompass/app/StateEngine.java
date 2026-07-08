package org.fieldcompass.app;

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
        boolean hasNote = dailyNote != null && !dailyNote.trim().isEmpty();
        boolean hasSelectedDoorway = selectedDoorway != null && !selectedDoorway.trim().isEmpty();

        if (signals.needsRest) {
            return state(
                    "rule.rest.001",
                    "Rest flag overrides expansion",
                    "A direct rest signal should prevent the app from pushing harder.",
                    "Rest Is Legitimate",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You manually flagged a need for rest.",
                            signals.ate ? "Fuel is at least partially accounted for." : "Food status is still not confirmed.",
                            signals.moved ? "Movement has already happened, so more force may not be the next lever." : "Movement has not been checked in yet."
                    )),
                    Arrays.asList(
                            signals.ate ? "Sleep/recovery data" : "Food status",
                            "Sleep/recovery data",
                            hasNote ? "Whether the note can be reduced to maintenance only" : "What can be maintained without force"
                    ),
                    chooseDoorway(selectedDoorway, "Choose maintenance or intentional rest. Avoid big life conclusions for now.")
            );
        }

        if (signals.hungry && !signals.ate) {
            return state(
                    "rule.low_fuel.002",
                    "Hungry without fuel check",
                    "A hunger signal plus no food check-in makes body fuel the first honest missing data.",
                    "Low Fuel Possible",
                    "high",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You flagged hunger.",
                            "Food has not been checked in.",
                            signals.moved ? "Movement happened, which may increase fuel demand." : "Movement has not been checked in yet."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    chooseDoorway(selectedDoorway, "Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }

        if (signals.tooMuchInput || signals.overstimulated) {
            return state(
                    "rule.input_saturation.001",
                    "Input saturation detected",
                    "Too much input or overstimulation should resolve toward reducing input before analysis.",
                    "Input Saturation",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            signals.tooMuchInput ? "You flagged too much input." : "You flagged overstimulation.",
                            signals.moved ? "Movement has already been used as a lever." : "Movement has not been used as a lever yet.",
                            hasNote ? "A daily note exists, so the next move should be concrete rather than more input." : "No daily note exists yet."
                    )),
                    Arrays.asList("Recent app/input loop", "Body arousal level", "Whether the next task is too vague"),
                    chooseDoorway(selectedDoorway, signals.moved ? "Reduce input and write one next physical action." : "Put the phone down and walk eight minutes.")
            );
        }

        if (signals.vagueTask || signals.scaryTask || signals.avoiding) {
            String name = signals.scaryTask ? "Scary Task Avoidance" : signals.vagueTask ? "Vague Task Avoidance" : "Avoidance Loop";
            return state(
                    "rule.avoidance.002",
                    "Avoidance is specific enough to shrink",
                    "Avoidance is more useful when split into vague-task or scary-task friction.",
                    name,
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            signals.scaryTask ? "You flagged the task as scary." : signals.vagueTask ? "You flagged the task as vague." : "You flagged avoidance directly.",
                            signals.ate ? "Food is not the first obvious missing lever." : "Food status is still missing.",
                            signals.moved ? "Movement has already been used as a lever." : "Movement has not been used as a lever yet."
                    )),
                    Arrays.asList(
                            signals.ate ? "Concrete next task" : "Food status",
                            signals.moved ? "Real task friction" : "Movement status",
                            hasNote ? "Whether the note is too large" : "What reality is asking in one sentence"
                    ),
                    chooseDoorway(selectedDoorway, signals.scaryTask
                            ? "Make the task safer: do a harmless 2-minute version."
                            : signals.vagueTask
                            ? "Name the next physical action, then do only that."
                            : signals.moved
                            ? "Write the next concrete step and do only that."
                            : "Move for eight minutes, then write the next concrete step.")
            );
        }

        if (signals.understimulated && !signals.moved) {
            return state(
                    "rule.understimulated.001",
                    "Understimulation needs embodied momentum",
                    "Understimulation without movement often needs a small physical doorway before more thinking.",
                    "Understimulated / Needs Momentum",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You flagged understimulation.",
                            "Movement has not been checked in.",
                            "A small embodied action may create enough signal to choose the next move."
                    )),
                    Arrays.asList("Movement status", "Environment friction", "Task clarity"),
                    chooseDoorway(selectedDoorway, "Walk eight minutes or clean one visible surface.")
            );
        }

        if (signals.doorwayDone && !signals.scattered && !signals.tooMuchInput && !signals.needsRest) {
            return state(
                    "rule.momentum.001",
                    "Doorway completion created momentum",
                    "A completed doorway without active warning flags should be treated as local momentum, not a demand to escalate.",
                    "Participation Momentum",
                    "high",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You marked a doorway complete.",
                            "No scattered-attention, input-saturation, or rest-warning flag is active.",
                            signals.doorwayDoneCount > 1
                                    ? "Multiple doorway completions are stored locally."
                                    : "One doorway completion is stored locally."
                    )),
                    Arrays.asList(
                            "Which doorway helped most",
                            "Whether momentum should continue or integrate",
                            "Doorway feedback"
                    ),
                    chooseDoorway(selectedDoorway, "Keep it small: do one more concrete action, or pause and integrate.")
            );
        }

        if (signals.clear && signals.ate && signals.moved) {
            return state(
                    "rule.launch.001",
                    "Fuel, movement, and clarity align",
                    "When fuel, movement, and clarity are all checked in, the app should point toward a build window.",
                    "Good Launch Window",
                    "high",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You flagged clarity.",
                            "Fuel has been checked in.",
                            "Movement has been checked in."
                    )),
                    Arrays.asList(
                            "Calendar pressure",
                            hasNote ? "Exact first step from the note" : "Exact project priority"
                    ),
                    chooseDoorway(selectedDoorway, hasNote
                            ? "Turn the note into a 20-minute build block before opening feeds."
                            : "Start a 20-minute build block before opening feeds.")
            );
        }

        if (!signals.ate && !signals.hasAnySignal()) {
            return defaultByTime(dailyNote, selectedDoorway);
        }

        if (!signals.ate) {
            return state(
                    "rule.low_fuel.001",
                    "Food status missing",
                    "Food has not been checked in, so energy judgments are low-confidence.",
                    "Low Fuel Possible",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "Food has not been checked in.",
                            signals.moved ? "Movement happened, which may increase fuel demand." : "Movement has not been checked in yet.",
                            signals.hydrated ? "Hydration has been checked in." : "Hydration is still unknown."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    chooseDoorway(selectedDoorway, "Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }

        if (!signals.moved) {
            return state(
                    "rule.movement_debt.001",
                    "Food checked but movement missing",
                    "After food is checked in, lack of movement often makes embodied momentum the next safe lever.",
                    "Movement Debt Possible",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "Food has been checked in.",
                            "Movement has not been checked in.",
                            signals.cleanSurface ? "A clean surface has already been checked in." : "Environment friction may still be present."
                    )),
                    Arrays.asList("Steps", "Sedentary time", hasNote ? "Whether the note needs embodied momentum" : "Recovery data"),
                    chooseDoorway(selectedDoorway, hasNote
                            ? "Walk eight minutes while holding the note lightly, then act on the smallest visible doorway."
                            : "Walk eight minutes or clean one visible surface.")
            );
        }

        if (signals.socialContact && signals.cleanSurface && signals.outside) {
            return state(
                    "rule.stable_base.001",
                    "Multiple stabilizers are present",
                    "Social contact, outside exposure, and environmental maintenance suggest the base is relatively stable.",
                    "Stable Base",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "Social contact has been checked in.",
                            "Outside exposure has been checked in.",
                            "Clean surface has been checked in."
                    )),
                    Arrays.asList("Exact project priority", "Recovery status", "Time pressure"),
                    chooseDoorway(selectedDoorway, "Use the stable base for one deliberately small build action.")
            );
        }

        return state(
                "rule.manual_active.001",
                "Manual compass has enough signal",
                "No override rule fired, but enough check-ins exist to choose a small doorway.",
                "Manual Compass Active",
                "medium",
                withSummary(signals, dailyNote, Arrays.asList(
                        "Manual check-ins are influencing the state engine.",
                        "Fuel and movement have both been checked in.",
                        "No rest, avoidance, input-saturation, or scattered-attention override is active."
                )),
                Arrays.asList(
                        "Calendar pressure",
                        "Sleep/recovery data",
                        hasNote ? "Whether the note is still the right object" : "Current project friction"
                ),
                chooseDoorway(selectedDoorway, hasNote
                        ? "Choose one action that answers the note: Make, Maintain, Contact, Rest, or Capture."
                        : "Choose one verb: Make, Maintain, Contact, Rest, or Capture.")
        );
    }

    private static OperatingState defaultByTime(String dailyNote, String selectedDoorway) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean hasNote = dailyNote != null && !dailyNote.trim().isEmpty();

        if (hour < 11) {
            return state(
                    "rule.time.morning_launch.001",
                    "Morning launch window",
                    "Earlier day windows are usually easier to shape before input loops accumulate.",
                    "Good Launch Window",
                    "low",
                    noteAwareEvidence(dailyNote, Arrays.asList(
                            "The day is still early enough to shape.",
                            "No manual check-ins have been entered yet.",
                            "The app does not yet know food, movement, or recovery status."
                    )),
                    Arrays.asList("Food status", "Movement status", hasNote ? "Whether the note names a first action" : "What reality is asking now"),
                    chooseDoorway(selectedDoorway, hasNote
                            ? "Check in food and movement, then answer the note before feeds."
                            : "Check in food and movement, then open the real project before feeds.")
            );
        }

        if (hour >= 21) {
            return state(
                    "rule.time.docking.001",
                    "Evening docking sequence",
                    "Late day windows are usually better for integration and setup than expansion.",
                    "Docking Sequence",
                    "low",
                    noteAwareEvidence(dailyNote, Arrays.asList(
                            "It is late in the day.",
                            "No manual check-ins have been entered yet.",
                            "Evening is usually better for integration than more input."
                    )),
                    Arrays.asList("Tomorrow's calendar", "Sleep pressure", hasNote ? "Whether the note belongs to tomorrow" : "Current room state"),
                    chooseDoorway(selectedDoorway, hasNote
                            ? "Convert the note into tomorrow's first object, then reduce input."
                            : "Prepare tomorrow's first object, then reduce input.")
            );
        }

        return state(
                "rule.ready.001",
                "Waiting for manual signal",
                "No check-ins are active, so the app should ask for reality-matching signals before asserting too much.",
                "Manual Compass Ready",
                "low",
                noteAwareEvidence(dailyNote, Arrays.asList(
                        "The app is waiting for manual check-ins.",
                        "The state engine can react to your buttons.",
                        "No sensor permissions or persistence beyond local check-ins are involved yet."
                )),
                Arrays.asList("Food status", "Movement status", hasNote ? "Whether the note needs shrinking" : "Avoidance/scatter status"),
                chooseDoorway(selectedDoorway, hasNote
                        ? "Tap the check-ins that match reality, then shrink the note into one action."
                        : "Tap the check-ins that match reality right now.")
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

    private static String chooseDoorway(String selectedDoorway, String suggested) {
        if (selectedDoorway != null && !selectedDoorway.trim().isEmpty()) {
            return selectedDoorway.trim();
        }
        return suggested;
    }

    private static List<String> withSummary(ManualSignals signals, String dailyNote, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        evidence.add("Manual signal summary: " + signals.compactSummary());
        evidence.addAll(noteAwareEvidence(dailyNote, baseEvidence));
        return evidence;
    }

    private static List<String> noteAwareEvidence(String dailyNote, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        if (dailyNote != null && !dailyNote.trim().isEmpty()) {
            evidence.add("Reality asking note: " + dailyNote.trim());
        }
        evidence.addAll(baseEvidence);
        return evidence;
    }
}
