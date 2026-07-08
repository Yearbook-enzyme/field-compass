package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class IntegrationStore {
    private static final String PREFS = "field_compass_integrations";

    private static final String STEP_BASELINE_RAW = "step_baseline_raw";
    private static final String STEP_LAST_RAW = "step_last_raw";
    private static final String STEP_DELTA = "step_delta";
    private static final String STEP_LAST_SAMPLE = "step_last_sample";
    private static final String STEP_AVAILABLE = "step_available";

    private static final String USAGE_LAST_SAMPLE = "usage_last_sample";
    private static final String USAGE_FOREGROUND_MINUTES = "usage_foreground_minutes";
    private static final String USAGE_TOP = "usage_top";
    private static final String USAGE_PERMISSION_SEEN = "usage_permission_seen";

    private IntegrationStore() {}

    public static void saveStepSnapshot(Context context, long rawValue, boolean available) {
        SharedPreferences prefs = prefs(context);
        long baseline = prefs.getLong(STEP_BASELINE_RAW, 0L);

        if (baseline <= 0L && rawValue > 0L) {
            baseline = rawValue;
        }

        long delta = Math.max(0L, rawValue - baseline);

        prefs.edit()
                .putBoolean(STEP_AVAILABLE, available)
                .putLong(STEP_BASELINE_RAW, baseline)
                .putLong(STEP_LAST_RAW, rawValue)
                .putInt(STEP_DELTA, (int) Math.min(Integer.MAX_VALUE, delta))
                .putLong(STEP_LAST_SAMPLE, System.currentTimeMillis())
                .apply();
    }

    public static void saveStepUnavailable(Context context) {
        prefs(context).edit()
                .putBoolean(STEP_AVAILABLE, false)
                .putLong(STEP_LAST_SAMPLE, System.currentTimeMillis())
                .apply();
    }

    public static void resetStepBaseline(Context context) {
        SharedPreferences prefs = prefs(context);
        long lastRaw = prefs.getLong(STEP_LAST_RAW, 0L);

        prefs.edit()
                .putLong(STEP_BASELINE_RAW, lastRaw)
                .putInt(STEP_DELTA, 0)
                .putLong(STEP_LAST_SAMPLE, System.currentTimeMillis())
                .apply();

        EventLog.append(context, "integration", "Reset step baseline");
    }

    public static int stepsSinceBaseline(Context context) {
        return prefs(context).getInt(STEP_DELTA, 0);
    }

    public static boolean hasStepSample(Context context) {
        return prefs(context).getLong(STEP_LAST_SAMPLE, 0L) > 0L;
    }

    public static long stepLastSampleMillis(Context context) {
        return prefs(context).getLong(STEP_LAST_SAMPLE, 0L);
    }

    public static String stepSummary(Context context) {
        SharedPreferences prefs = prefs(context);
        boolean available = prefs.getBoolean(STEP_AVAILABLE, true);
        long sampled = prefs.getLong(STEP_LAST_SAMPLE, 0L);
        int delta = prefs.getInt(STEP_DELTA, 0);

        if (!available) {
            return "Step counter sensor not available on this device.";
        }

        if (sampled <= 0L) {
            return "No step sample yet.";
        }

        return delta + " steps since local baseline • sampled " + SignalStore.formatLastUpdated(sampled);
    }

    public static void saveUsageSnapshot(Context context, int foregroundMinutes, String topPackages) {
        prefs(context).edit()
                .putInt(USAGE_FOREGROUND_MINUTES, Math.max(0, foregroundMinutes))
                .putString(USAGE_TOP, topPackages == null ? "" : topPackages)
                .putLong(USAGE_LAST_SAMPLE, System.currentTimeMillis())
                .putBoolean(USAGE_PERMISSION_SEEN, true)
                .apply();
    }

    public static int usageForegroundMinutes(Context context) {
        return prefs(context).getInt(USAGE_FOREGROUND_MINUTES, 0);
    }

    public static boolean hasUsageSample(Context context) {
        return prefs(context).getLong(USAGE_LAST_SAMPLE, 0L) > 0L;
    }

    public static long usageLastSampleMillis(Context context) {
        return prefs(context).getLong(USAGE_LAST_SAMPLE, 0L);
    }

    public static String usageTop(Context context) {
        return prefs(context).getString(USAGE_TOP, "");
    }

    public static String usageSummary(Context context) {
        SharedPreferences prefs = prefs(context);
        long sampled = prefs.getLong(USAGE_LAST_SAMPLE, 0L);
        int minutes = prefs.getInt(USAGE_FOREGROUND_MINUTES, 0);
        String top = prefs.getString(USAGE_TOP, "");

        if (sampled <= 0L) {
            return "No usage snapshot yet.";
        }

        String base = minutes + " foreground minutes in sampled window • sampled " + SignalStore.formatLastUpdated(sampled);
        if (top != null && !top.trim().isEmpty()) {
            return base + "\nTop: " + top;
        }

        return base;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
