package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class HealthSnapshotStore {
    private static final String PREFS = "field_compass_health_snapshot";

    private static final String LAST_READ_MILLIS = "last_read_millis";
    private static final String LAST_STATUS = "last_status";
    private static final String STEPS_24H = "steps_24h";
    private static final String SLEEP_MINUTES = "sleep_minutes";
    private static final String SLEEP_SESSION_COUNT = "sleep_session_count";
    private static final String SLEEP_WINDOW_HOURS = "sleep_window_hours";
    private static final String HEALTH_AVAILABLE = "health_available";
    private static final String PERMISSIONS_LIKELY_GRANTED = "permissions_likely_granted";

    public static final long DEFAULT_RULE_FRESHNESS_MS = 12L * 60L * 60L * 1000L;

    private HealthSnapshotStore() {}

    public static void saveStatus(Context context, String status) {
        prefs(context).edit()
                .putLong(LAST_READ_MILLIS, System.currentTimeMillis())
                .putString(LAST_STATUS, clean(status))
                .apply();
    }

    public static void saveAvailability(Context context, boolean available, String status) {
        prefs(context).edit()
                .putBoolean(HEALTH_AVAILABLE, available)
                .putLong(LAST_READ_MILLIS, System.currentTimeMillis())
                .putString(LAST_STATUS, clean(status))
                .apply();
    }

    public static void savePermissionState(Context context, boolean likelyGranted, String status) {
        prefs(context).edit()
                .putBoolean(PERMISSIONS_LIKELY_GRANTED, likelyGranted)
                .putLong(LAST_READ_MILLIS, System.currentTimeMillis())
                .putString(LAST_STATUS, clean(status))
                .apply();
    }

    public static void saveSteps24h(Context context, long steps) {
        prefs(context).edit()
                .putLong(STEPS_24H, Math.max(0L, steps))
                .putLong(LAST_READ_MILLIS, System.currentTimeMillis())
                .putBoolean(HEALTH_AVAILABLE, true)
                .putBoolean(PERMISSIONS_LIKELY_GRANTED, true)
                .putString(LAST_STATUS, "Read Health Connect steps snapshot.")
                .apply();

        EventLog.append(context, "health_connect", "Steps 24h: " + Math.max(0L, steps));
    }

    public static void saveSleep(Context context, long sleepMinutes, int sessionCount, int windowHours) {
        prefs(context).edit()
                .putLong(SLEEP_MINUTES, Math.max(0L, sleepMinutes))
                .putInt(SLEEP_SESSION_COUNT, Math.max(0, sessionCount))
                .putInt(SLEEP_WINDOW_HOURS, Math.max(1, windowHours))
                .putLong(LAST_READ_MILLIS, System.currentTimeMillis())
                .putBoolean(HEALTH_AVAILABLE, true)
                .putBoolean(PERMISSIONS_LIKELY_GRANTED, true)
                .putString(LAST_STATUS, "Read Health Connect sleep snapshot.")
                .apply();

        EventLog.append(context, "health_connect", "Sleep " + Math.max(0L, sleepMinutes) + "m across " + Math.max(0, sessionCount) + " sessions");
    }

    public static long steps24h(Context context) {
        return prefs(context).getLong(STEPS_24H, -1L);
    }

    public static long steps24hForRules(Context context, long maxAgeMillis) {
        return fresh(context, maxAgeMillis) ? steps24h(context) : -1L;
    }

    public static long sleepMinutes(Context context) {
        return prefs(context).getLong(SLEEP_MINUTES, -1L);
    }

    public static long sleepMinutesForRules(Context context, long maxAgeMillis) {
        return fresh(context, maxAgeMillis) ? sleepMinutes(context) : -1L;
    }

    public static long lastReadMillis(Context context) {
        return prefs(context).getLong(LAST_READ_MILLIS, 0L);
    }

    public static boolean hasSnapshot(Context context) {
        SharedPreferences prefs = prefs(context);
        return prefs.getLong(STEPS_24H, -1L) >= 0L || prefs.getLong(SLEEP_MINUTES, -1L) >= 0L;
    }

    public static boolean fresh(Context context, long maxAgeMillis) {
        long last = lastReadMillis(context);
        return last > 0L && System.currentTimeMillis() - last <= maxAgeMillis;
    }

    public static boolean stale(Context context, long maxAgeMillis) {
        return hasSnapshot(context) && !fresh(context, maxAgeMillis);
    }

    public static String summary(Context context) {
        SharedPreferences prefs = prefs(context);

        long last = prefs.getLong(LAST_READ_MILLIS, 0L);
        String status = prefs.getString(LAST_STATUS, "No Health Connect snapshot yet.");
        long steps = prefs.getLong(STEPS_24H, -1L);
        long sleep = prefs.getLong(SLEEP_MINUTES, -1L);
        int sessions = prefs.getInt(SLEEP_SESSION_COUNT, 0);
        int window = prefs.getInt(SLEEP_WINDOW_HOURS, 36);
        boolean available = prefs.getBoolean(HEALTH_AVAILABLE, false);
        boolean granted = prefs.getBoolean(PERMISSIONS_LIKELY_GRANTED, false);

        StringBuilder out = new StringBuilder();
        out.append("Health Connect: ").append(available ? "available" : "not confirmed");
        out.append(" • permissions: ").append(granted ? "read worked" : "not confirmed");
        out.append("\n").append(status);

        if (steps >= 0L) {
            out.append("\nSteps last 24h: ").append(steps);
        }

        if (sleep >= 0L) {
            out.append("\nSleep last ").append(window).append("h: ").append(sleep).append("m across ").append(sessions).append(" session(s)");
        }

        if (last > 0L) {
            out.append("\nLast snapshot: ").append(SignalStore.formatLastUpdated(last));
            out.append(fresh(context, DEFAULT_RULE_FRESHNESS_MS)
                    ? "\nFreshness: usable by rules"
                    : "\nFreshness: stale; visible as evidence only");
        }

        return out.toString();
    }

    public static List<String> evidence(Context context) {
        return evidence(context, DEFAULT_RULE_FRESHNESS_MS);
    }

    public static List<String> evidence(Context context, long maxAgeMillis) {
        ArrayList<String> rows = new ArrayList<>();
        SharedPreferences prefs = prefs(context);

        long steps = prefs.getLong(STEPS_24H, -1L);
        long sleep = prefs.getLong(SLEEP_MINUTES, -1L);
        int sessions = prefs.getInt(SLEEP_SESSION_COUNT, 0);
        long last = prefs.getLong(LAST_READ_MILLIS, 0L);
        boolean fresh = fresh(context, maxAgeMillis);

        if (steps >= 0L) {
            rows.add("Health Connect steps snapshot: " + steps + " steps in the last 24h" + (fresh ? "." : " — stale, ignored by rules."));
        }

        if (sleep >= 0L) {
            rows.add("Health Connect sleep snapshot: " + sleep + " minutes across " + sessions + " session(s) in the sampled window" + (fresh ? "." : " — stale, ignored by rules."));
        }

        if (last > 0L) {
            rows.add("Health Connect snapshot age: " + SignalStore.formatLastUpdated(last) + (fresh ? " — usable by rules." : " — stale evidence only."));
        }

        return rows;
    }

    public static List<String> freshnessRows(Context context, long maxAgeMillis) {
        ArrayList<String> rows = new ArrayList<>();
        long last = lastReadMillis(context);

        if (last <= 0L) {
            rows.add("Health Connect: no snapshot yet.");
        } else if (fresh(context, maxAgeMillis)) {
            rows.add("Health Connect: fresh enough for rules • " + SignalStore.formatLastUpdated(last));
        } else {
            rows.add("Health Connect: stale and ignored by rules • " + SignalStore.formatLastUpdated(last));
        }

        return rows;
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
        EventLog.append(context, "health_connect", "Cleared Health Connect snapshot");
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
