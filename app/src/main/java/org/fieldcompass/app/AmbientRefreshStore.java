package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class AmbientRefreshStore {
    private static final String PREFS = "field_compass_ambient_refresh";

    private static final String LAST_REFRESH = "last_refresh";
    private static final String LAST_USAGE_REFRESH = "last_usage_refresh";
    private static final String LAST_STEP_REFRESH = "last_step_refresh";
    private static final String LAST_HEALTH_REFRESH = "last_health_refresh";
    private static final String LAST_REASON = "last_reason";
    private static final String LAST_SUMMARY = "last_summary";

    private AmbientRefreshStore() {}

    public static boolean due(Context context, long minIntervalMillis) {
        return dueKey(context, LAST_REFRESH, minIntervalMillis);
    }

    public static boolean usageDue(Context context, long minIntervalMillis) {
        return dueKey(context, LAST_USAGE_REFRESH, minIntervalMillis);
    }

    public static boolean stepDue(Context context, long minIntervalMillis) {
        return dueKey(context, LAST_STEP_REFRESH, minIntervalMillis);
    }

    public static boolean healthDue(Context context, long minIntervalMillis) {
        return dueKey(context, LAST_HEALTH_REFRESH, minIntervalMillis);
    }

    public static void markRefresh(Context context, String reason, String summary) {
        prefs(context).edit()
                .putLong(LAST_REFRESH, System.currentTimeMillis())
                .putString(LAST_REASON, clean(reason))
                .putString(LAST_SUMMARY, clean(summary))
                .apply();
    }

    public static void markUsage(Context context) {
        prefs(context).edit().putLong(LAST_USAGE_REFRESH, System.currentTimeMillis()).apply();
    }

    public static void markStep(Context context) {
        prefs(context).edit().putLong(LAST_STEP_REFRESH, System.currentTimeMillis()).apply();
    }

    public static void markHealth(Context context) {
        prefs(context).edit().putLong(LAST_HEALTH_REFRESH, System.currentTimeMillis()).apply();
    }

    public static String summary(Context context) {
        SharedPreferences prefs = prefs(context);
        long last = prefs.getLong(LAST_REFRESH, 0L);
        String reason = prefs.getString(LAST_REASON, "");
        String lastSummary = prefs.getString(LAST_SUMMARY, "");

        if (last <= 0L) {
            return "No ambient refresh yet.";
        }

        StringBuilder out = new StringBuilder();
        out.append("Last refresh: ").append(SignalStore.formatLastUpdated(last));

        if (reason != null && !reason.trim().isEmpty()) {
            out.append("\nReason: ").append(reason.trim());
        }

        if (lastSummary != null && !lastSummary.trim().isEmpty()) {
            out.append("\n").append(lastSummary.trim());
        }

        return out.toString();
    }

    private static boolean dueKey(Context context, String key, long minIntervalMillis) {
        long last = prefs(context).getLong(key, 0L);
        return last <= 0L || System.currentTimeMillis() - last >= minIntervalMillis;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
