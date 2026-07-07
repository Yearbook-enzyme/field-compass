package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public final class StateEngine {
    private StateEngine() {}

    public static OperatingState evaluate(ManualSignals signals) {
        return evaluate(signals, "");
    }

    public static OperatingState evaluate(ManualSignals signals, String dailyNote) {
        boolean hasNote = dailyNote != null && !dailyNote.trim().isEmpty();

        if (signals.doorwayDone && !signals.avoiding && !signals.scattered && !signals.needsRest) {
            return new OperatingState(
                    "Participation Momentum",
                    "high",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "You marked a doorway complete.",
                            "No avoidance, scattered-attention, or rest-warning flag is active.",
                            signals.doorwayDoneCount > 1
                                    ? "Multiple doorway completions are stored locally."
                                    : "One doorway completion is stored locally."
                    )),
                    Arrays.asList(
                            hasNote ? "Whether the note still points to the next action" : "What reality is asking now",
                            "Which doorway helped most",
                            "Whether momentum should continue or integrate"
                    ),
                    hasNote
                            ? "Use the note as the next object. Do one more small action, or pause and integrate."
                            : "Keep it small: do one more concrete action, or pause and integrate."
            );
        }

        if (signals.needsRest) {
            return new OperatingState(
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
                    "Choose maintenance or intentional rest. Avoid big life conclusions for now."
            );
        }

        if (signals.scattered || signals.avoiding) {
            return new OperatingState(
                    signals.avoiding ? "Avoidance Loop" : "Do Not Overthink Today",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            signals.avoiding ? "You flagged avoidance directly." : "You flagged scattered attention.",
                            signals.ate ? "Food is not the first obvious missing lever." : "Food status is still missing.",
                            signals.moved ? "Movement has already been used as a lever." : "Movement has not been used as a lever yet."
                    )),
                    Arrays.asList(
                            signals.ate ? "Concrete next task" : "Food status",
                            signals.moved ? "Real task friction" : "Movement status",
                            hasNote ? "Whether the note is too large" : "What reality is asking in one sentence"
                    ),
                    hasNote
                            ? "Shrink the note into one visible next step, then do only that."
                            : signals.moved
                                    ? "Write the next concrete step and do only that."
                                    : "Move for eight minutes, then write the next concrete step."
            );
        }

        if (signals.clear && signals.ate && signals.moved) {
            return new OperatingState(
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
                    hasNote
                            ? "Turn the note into a 20-minute build block before opening feeds."
                            : "Start a 20-minute build block before opening feeds."
            );
        }

        if (!signals.ate && !signals.hasAnySignal()) {
            return defaultByTime(dailyNote);
        }

        if (!signals.ate) {
            return new OperatingState(
                    "Low Fuel Possible",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "Food has not been checked in.",
                            signals.moved ? "Movement happened, which may increase fuel demand." : "Movement has not been checked in yet.",
                            signals.clear ? "You flagged clarity, but body fuel is still unknown." : "Manual state is still sparse."
                    )),
                    Arrays.asList(
                            "Food status",
                            "Hydration",
                            "Recent exertion"
                    ),
                    "Eat something dense or hydrate, then reassess before judging your energy."
            );
        }

        if (!signals.moved) {
            return new OperatingState(
                    "Movement Debt Possible",
                    "medium",
                    withSummary(signals, dailyNote, Arrays.asList(
                            "Food has been checked in.",
                            "Movement has not been checked in.",
                            signals.clear ? "You flagged clarity, so the next lever may be embodied momentum." : "No strong recovery warning is present in manual signals."
                    )),
                    Arrays.asList(
                            "Steps",
                            "Sedentary time",
                            hasNote ? "Whether the note needs embodied momentum" : "Recovery data"
                    ),
                    hasNote
                            ? "Walk eight minutes while holding the note lightly, then act on the smallest visible doorway."
                            : "Walk eight minutes or clean one visible surface."
            );
        }

        return new OperatingState(
                "Manual Compass Active",
                "medium",
                withSummary(signals, dailyNote, Arrays.asList(
                        "Manual check-ins are influencing the state engine.",
                        "Fuel and movement have both been checked in.",
                        "No rest, avoidance, or scattered-attention flag is active."
                )),
                Arrays.asList(
                        "Calendar pressure",
                        "Sleep/recovery data",
                        hasNote ? "Whether the note is still the right object" : "Current project friction"
                ),
                hasNote
                        ? "Choose one action that answers the note: Make, Maintain, Contact, Rest, or Capture."
                        : "Choose one verb: Make, Maintain, Contact, Rest, or Capture."
        );
    }

    private static OperatingState defaultByTime(String dailyNote) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean hasNote = dailyNote != null && !dailyNote.trim().isEmpty();

        if (hour < 11) {
            return new OperatingState(
                    "Good Launch Window",
                    "low",
                    noteAwareEvidence(dailyNote, Arrays.asList(
                            "The day is still early enough to shape.",
                            "No manual check-ins have been entered yet.",
                            "The app does not yet know food, movement, or recovery status."
                    )),
                    Arrays.asList(
                            "Food status",
                            "Movement status",
                            hasNote ? "Whether the note names a first action" : "What reality is asking now"
                    ),
                    hasNote
                            ? "Check in food and movement, then answer the note before feeds."
                            : "Check in food and movement, then open the real project before feeds."
            );
        }

        if (hour >= 21) {
            return new OperatingState(
                    "Docking Sequence",
                    "low",
                    noteAwareEvidence(dailyNote, Arrays.asList(
                            "It is late in the day.",
                            "No manual check-ins have been entered yet.",
                            "Evening is usually better for integration than more input."
                    )),
                    Arrays.asList(
                            "Tomorrow's calendar",
                            "Sleep pressure",
                            hasNote ? "Whether the note belongs to tomorrow" : "Current room state"
                    ),
                    hasNote
                            ? "Convert the note into tomorrow's first object, then reduce input."
                            : "Prepare tomorrow's first object, then reduce input."
            );
        }

        return new OperatingState(
                "Manual Compass Ready",
                "low",
                noteAwareEvidence(dailyNote, Arrays.asList(
                        "The app is waiting for manual check-ins.",
                        "The state engine can react to your buttons.",
                        "No sensor permissions or persistence beyond local check-ins are involved yet."
                )),
                Arrays.asList(
                        "Food status",
                        "Movement status",
                        hasNote ? "Whether the note needs shrinking" : "Avoidance/scatter status"
                ),
                hasNote
                        ? "Tap the check-ins that match reality, then shrink the note into one action."
                        : "Tap the check-ins that match reality right now."
        );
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
