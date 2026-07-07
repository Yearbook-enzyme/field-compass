package org.fieldcompass.app;

import java.util.Arrays;
import java.util.Calendar;

public final class StateEngine {
    private StateEngine() {}

    public static OperatingState currentDemoState() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour < 11) {
            return new OperatingState(
                    "Good Launch Window",
                    "medium",
                    Arrays.asList(
                            "The day is still early enough to shape.",
                            "No passive loop has been detected in this demo build.",
                            "The next useful move should happen before feed-checking."
                    ),
                    Arrays.asList(
                            "Sleep data",
                            "Food status",
                            "Calendar pressure"
                    ),
                    "Open the real project and write the next concrete step."
            );
        }

        if (hour >= 21) {
            return new OperatingState(
                    "Docking Sequence",
                    "low",
                    Arrays.asList(
                            "It is late in the day.",
                            "This demo build does not yet know recovery or food status.",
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
                "Manual Compass Demo",
                "low",
                Arrays.asList(
                        "The app skeleton is running.",
                        "The state engine is currently using simple demo rules.",
                        "The next build will add manual check-ins."
                ),
                Arrays.asList(
                        "Food status",
                        "Movement status",
                        "Avoidance/scatter status"
                ),
                "Choose one participatory verb: Move, Make, Maintain, Contact, or Rest."
        );
    }
}
