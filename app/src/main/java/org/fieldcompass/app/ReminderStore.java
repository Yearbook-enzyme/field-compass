package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class ReminderStore {
    private static final String PREFS = "field_compass_reminders";
    private static final String ENABLED = "enabled";
    private static final String LAST_SENT = "last_sent";

    public static final long INTERVAL_MILLIS = 2L * 60L * 60L * 1000L;
    public static final long FIRST_DELAY_MILLIS = 60L * 60L * 1000L;
    public static final long QUIET_AFTER_DOORWAY_MILLIS = 90L * 60L * 1000L;

    private ReminderStore() {}

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(ENABLED, enabled).apply();
    }

    public static long lastSentMillis(Context context) {
        return prefs(context).getLong(LAST_SENT, 0L);
    }

    public static void markSent(Context context) {
        prefs(context).edit().putLong(LAST_SENT, System.currentTimeMillis()).apply();
    }

    public static boolean isQuietAfterDoorway(ManualSignals signals) {
        if (signals.lastDoorwayDoneMillis <= 0L) {
            return false;
        }

        long elapsed = System.currentTimeMillis() - signals.lastDoorwayDoneMillis;
        return elapsed >= 0L && elapsed < QUIET_AFTER_DOORWAY_MILLIS;
    }

    public static String statusLabel(Context context) {
        return isEnabled(context)
                ? "Enabled — about every 2 hours, quiet after doorway completion"
                : "Disabled";
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
