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
    private static final String USAGE_STATUS = "usage_status";
    private static final String USAGE_WINDOW_MINUTES = "usage_window_minutes";
    private static final String USAGE_PREVIOUS_APP = "usage_previous_app";

    private static final String STATUS_UNKNOWN = "unknown";
    private static final String STATUS_SAMPLED = "sampled";
    private static final String STATUS_PERMISSION_MISSING = "permission_missing";
    private static final String STATUS_UNAVAILABLE = "unavailable";
    private static final String STATUS_EMPTY = "empty";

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
        saveUsageSnapshot(context, foregroundMinutes, topPackages, "", 240);
    }

    public static void saveUsageSnapshot(Context context, int foregroundMinutes, String topPackages, String previousApp, int windowMinutes) {
        prefs(context).edit()
                .putInt(USAGE_FOREGROUND_MINUTES, Math.max(0, foregroundMinutes))
                .putString(USAGE_TOP, topPackages == null ? "" : topPackages)
                .putString(USAGE_PREVIOUS_APP, previousApp == null ? "" : previousApp)
                .putInt(USAGE_WINDOW_MINUTES, Math.max(1, windowMinutes))
                .putLong(USAGE_LAST_SAMPLE, System.currentTimeMillis())
                .putBoolean(USAGE_PERMISSION_SEEN, true)
                .putString(USAGE_STATUS, STATUS_SAMPLED)
                .apply();
    }

    public static void saveUsagePermissionMissing(Context context) {
        prefs(context).edit()
                .putBoolean(USAGE_PERMISSION_SEEN, true)
                .putString(USAGE_STATUS, STATUS_PERMISSION_MISSING)
                .putLong(USAGE_LAST_SAMPLE, System.currentTimeMillis())
                .apply();
    }

    public static void saveUsageUnavailable(Context context) {
        prefs(context).edit()
                .putString(USAGE_STATUS, STATUS_UNAVAILABLE)
                .putLong(USAGE_LAST_SAMPLE, System.currentTimeMillis())
                .apply();
    }

    public static void saveUsageEmpty(Context context, int windowMinutes) {
        prefs(context).edit()
                .putInt(USAGE_FOREGROUND_MINUTES, 0)
                .putString(USAGE_TOP, "")
                .putString(USAGE_PREVIOUS_APP, "")
                .putInt(USAGE_WINDOW_MINUTES, Math.max(1, windowMinutes))
                .putString(USAGE_STATUS, STATUS_EMPTY)
                .putLong(USAGE_LAST_SAMPLE, System.currentTimeMillis())
                .apply();
    }

    public static int usageForegroundMinutes(Context context) {
        return prefs(context).getInt(USAGE_FOREGROUND_MINUTES, 0);
    }

    public static boolean hasUsageSample(Context context) {
        return STATUS_SAMPLED.equals(usageStatus(context))
                && prefs(context).getLong(USAGE_LAST_SAMPLE, 0L) > 0L;
    }

    public static boolean usageSnapshotFresh(Context context, long maxAgeMillis) {
        long sampled = prefs(context).getLong(USAGE_LAST_SAMPLE, 0L);
        return hasUsageSample(context)
                && sampled > 0L
                && System.currentTimeMillis() - sampled <= maxAgeMillis;
    }

    public static long usageLastSampleMillis(Context context) {
        return prefs(context).getLong(USAGE_LAST_SAMPLE, 0L);
    }

    public static String usageTop(Context context) {
        return prefs(context).getString(USAGE_TOP, "");
    }

    public static String usagePreviousApp(Context context) {
        return prefs(context).getString(USAGE_PREVIOUS_APP, "");
    }

    public static String usageStatus(Context context) {
        return prefs(context).getString(USAGE_STATUS, STATUS_UNKNOWN);
    }

    public static String usageSummary(Context context) {
        SharedPreferences prefs = prefs(context);
        long sampled = prefs.getLong(USAGE_LAST_SAMPLE, 0L);
        int minutes = prefs.getInt(USAGE_FOREGROUND_MINUTES, 0);
        int window = prefs.getInt(USAGE_WINDOW_MINUTES, 240);
        String top = prefs.getString(USAGE_TOP, "");
        String previous = prefs.getString(USAGE_PREVIOUS_APP, "");
        String status = prefs.getString(USAGE_STATUS, STATUS_UNKNOWN);

        if (STATUS_PERMISSION_MISSING.equals(status)) {
            return "Usage access not granted. Open usage access to enable foreground/app evidence.";
        }

        if (STATUS_UNAVAILABLE.equals(status)) {
            return "UsageStatsManager unavailable on this device.";
        }

        if (sampled <= 0L || STATUS_UNKNOWN.equals(status)) {
            return "No usage snapshot yet.";
        }

        if (STATUS_EMPTY.equals(status)) {
            return "No usage stats returned in last " + window + "m • sampled " + SignalStore.formatLastUpdated(sampled);
        }

        String base = minutes + " foreground minutes in last " + window + "m • sampled " + SignalStore.formatLastUpdated(sampled);
        StringBuilder out = new StringBuilder(base);

        if (previous != null && !previous.trim().isEmpty()) {
            out.append("\nPrevious foreground app: ").append(previous);
        }

        if (top != null && !top.trim().isEmpty()) {
            out.append("\nTop: ").append(top);
        }

        return out.toString();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
