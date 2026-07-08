package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class HealthConnectStore {
    private static final String PREFS = "field_compass_health_connect";
    private static final String FOUNDATION_ENABLED = "foundation_enabled";
    private static final String LAST_OPENED = "last_opened";
    private static final String LAST_NOTE = "last_note";

    private HealthConnectStore() {}

    public static boolean foundationEnabled(Context context) {
        return prefs(context).getBoolean(FOUNDATION_ENABLED, false);
    }

    public static void setFoundationEnabled(Context context, boolean enabled) {
        prefs(context).edit()
                .putBoolean(FOUNDATION_ENABLED, enabled)
                .putString(LAST_NOTE, enabled
                        ? "Health Connect foundation enabled. Data reads are not implemented yet."
                        : "Health Connect foundation disabled.")
                .apply();
        EventLog.append(context, "health_connect", enabled ? "Enabled foundation" : "Disabled foundation");
    }

    public static void markOpened(Context context, String note) {
        prefs(context).edit()
                .putLong(LAST_OPENED, System.currentTimeMillis())
                .putString(LAST_NOTE, note == null ? "" : note)
                .apply();
        EventLog.append(context, "health_connect", note == null || note.trim().isEmpty() ? "Opened settings" : note);
    }

    public static String summary(Context context) {
        long last = prefs(context).getLong(LAST_OPENED, 0L);
        String note = prefs(context).getString(LAST_NOTE, "");

        String status = foundationEnabled(context)
                ? "Foundation enabled; no Health Connect data reads yet."
                : "Foundation disabled.";

        if (last > 0L) {
            status += "\nLast opened: " + SignalStore.formatLastUpdated(last);
        }

        if (note != null && !note.trim().isEmpty()) {
            status += "\nNote: " + note;
        }

        return status;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
