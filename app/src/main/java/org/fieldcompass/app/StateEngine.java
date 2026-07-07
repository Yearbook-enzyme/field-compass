package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public final class StateEngine {
    private StateEngine() {}

    public static OperatingState evaluate(ManualSignals signals) {
        if (signals.doorwayDone && !signals.avoiding && !signals.scattered && !signals.needsRest) {
            return new OperatingState(
                    "Participation Momentum",
                    "high",
                    withSummary(signals, Arrays.asList(
                            "You marked a doorway complete.",
                            "No avoidance, scattered-attention, or rest-warning flag is active.",
                            signals.doorwayDoneCount > 1
                                    ? "Multiple doorway completions are stored locally."
                                    : "One doorway completion is stored locally."
                    )),
                    Arrays.asList(
                            "Which doorway helped most",
                            "Whether momentum should continue or integrate"
                    ),
                    "Keep it small: do one more concrete action, or pause and integrate."
            );
        }

        if (signals.needsRest) {
            return new OperatingState(
                    "Rest Is Legitimate",
                    "medium",
                    withSummary(signals, Arrays.asList(
                            "You manually flagged a need for rest.",
                            signals.ate ? "Fuel is at least partially accounted for." : "Food status is still not confirmed.",
                            signals.moved ? "Movement has already happened, so more force may not be the next lever." : "Movement has not been checked in yet."
                    )),
                    Arrays.asList(
                            signals.ate ? "Sleep/recovery data" : "Food status",
                            "Sleep/recovery data",
                            "Current pressure load"
                    ),
                    "Choose maintenance or intentional rest. Avoid big life conclusions for now."
            );
        }

        if (signals.scattered || signals.avoiding) {
            return new OperatingState(
                    signals.avoiding ? "Avoidance Loop" : "Do Not Overthink Today",
                    "medium",
                    withSummary(signals, Arrays.asList(
                            signals.avoiding ? "You flagged avoidance directly." : "You flagged scattered attention.",
                            signals.ate ? "Food is not the first obvious missing lever." : "Food status is still missing.",
                            signals.moved ? "Movement has already been used as a lever." : "Movement has not been used as a lever yet."
                    )),
                    Arrays.asList(
                            signals.ate ? "Concrete next task" : "Food status",
                            signals.moved ? "Real task friction" : "Movement status",
                            "Whether the current task is too vague"
                    ),
                    signals.moved
                            ? "Write the next concrete step and do only that."
                            : "Move for eight minutes, then write the next concrete step."
            );
        }

        if (signals.clear && signals.ate && signals.moved) {
            return new OperatingState(
                    "Good Launch Window",
                    "high",
                    withSummary(signals, Arrays.asList(
                            "You flagged clarity.",
                            "Fuel has been checked in.",
                            "Movement has been checked in."
                    )),
                    Arrays.asList(
                            "Calendar pressure",
                            "Exact project priority"
                    ),
                    "Start a 20-minute build block before opening feeds."
            );
        }

        if (!signals.ate && !signals.hasAnySignal()) {
            return defaultByTime();
        }

        if (!signals.ate) {
            return new OperatingState(
                    "Low Fuel Possible",
                    "medium",
                    withSummary(signals, Arrays.asList(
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
                    withSummary(signals, Arrays.asList(
                            "Food has been checked in.",
                            "Movement has not been checked in.",
                            signals.clear ? "You flagged clarity, so the next lever may be embodied momentum." : "No strong recovery warning is present in manual signals."
                    )),
                    Arrays.asList(
                            "Steps",
                            "Sedentary time",
                            "Recovery data"
                    ),
                    "Walk eight minutes or clean one visible surface."
            );
        }

        return new OperatingState(
                "Manual Compass Active",
                "medium",
                withSummary(signals, Arrays.asList(
                        "Manual check-ins are influencing the state engine.",
                        "Fuel and movement have both been checked in.",
                        "No rest, avoidance, or scattered-attention flag is active."
                )),
                Arrays.asList(
                        "Calendar pressure",
                        "Sleep/recovery data",
                        "Current project friction"
                ),
                "Choose one verb: Make, Maintain, Contact, Rest, or Capture."
        );
    }

    private static OperatingState defaultByTime() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour < 11) {
            return new OperatingState(
                    "Good Launch Window",
                    "low",
                    Arrays.asList(
                            "The day is still early enough to shape.",
                            "No manual check-ins have been entered yet.",
                            "The app does not yet know food, movement, or recovery status."
                    ),
                    Arrays.asList(
                            "Food status",
                            "Movement status",
                            "Calendar pressure"
                    ),
                    "Check in food and movement, then open the real project before feeds."
            );
        }

        if (hour >= 21) {
            return new OperatingState(
                    "Docking Sequence",
                    "low",
                    Arrays.asList(
                            "It is late in the day.",
                            "No manual check-ins have been entered yet.",
                            "Evening is usually better for integration than more input."
                    ),
                    Arrays.asList(
                            "Tomorrow's calendar",
                            "Sleep pressure",
                            "Current room state"
                    ),
                    "Prepare tomorrow's first object, then reduce input."
            );
        }

        return new OperatingState(
                "Manual Compass Ready",
                "low",
                Arrays.asList(
                        "The app is waiting for manual check-ins.",
                        "The state engine can react to your buttons.",
                        "No sensor permissions or persistence beyond local check-ins are involved yet."
                ),
                Arrays.asList(
                        "Food status",
                        "Movement status",
                        "Avoidance/scatter status"
                ),
                "Tap the check-ins that match reality right now."
        );
    }

    private static List<String> withSummary(ManualSignals signals, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        evidence.add("Manual signal summary: " + signals.compactSummary());
        evidence.addAll(baseEvidence);
        return evidence;
    }
}
