package org.fieldcompass.app;

import android.content.Context;

public final class HealthConnectReadPlan {
    private HealthConnectReadPlan() {}

    public static String status(Context context) {
        return "Health Connect read path planned: steps, sleep sessions, exercise sessions, and resting/vitals signals when available. "
                + "Actual reads require adding the AndroidX Health Connect SDK dependency and permission contract.";
    }

    public static void markReadAttempt(Context context) {
        HealthConnectStore.markOpened(context, "Health Connect read attempted; dependency bridge not installed yet.");
        EventLog.append(context, "health_connect", "Read attempt routed to foundation");
    }
}
