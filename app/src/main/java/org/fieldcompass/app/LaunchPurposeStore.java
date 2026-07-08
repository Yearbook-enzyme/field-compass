package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class LaunchPurposeStore {
    private static final String PREFS = "field_compass_launch_purpose";
    private static final String PURPOSE = "purpose";
    private static final String LAST_TARGET = "last_target";
    private static final String LAST_LAUNCH = "last_launch";

    public static final String PURPOSE_MAKE = "Make";
    public static final String PURPOSE_MAINTAIN = "Maintain";
    public static final String PURPOSE_CONTACT = "Contact";
    public static final String PURPOSE_REST = "Rest";
    public static final String PURPOSE_CAPTURE = "Capture";
    public static final String PURPOSE_CONSUME = "Consume";

    private LaunchPurposeStore() {}

    public static String purpose(Context context) {
        return clean(prefs(context).getString(PURPOSE, PURPOSE_MAKE), PURPOSE_MAKE);
    }

    public static void setPurpose(Context context, String purpose) {
        String clean = clean(purpose, PURPOSE_MAKE);
        prefs(context).edit().putString(PURPOSE, clean).apply();
        EventLog.append(context, "launch_purpose", "Purpose set: " + clean);
    }

    public static void recordLaunch(Context context, String target) {
        String cleanTarget = clean(target, "unknown target");
        prefs(context).edit()
                .putString(LAST_TARGET, cleanTarget)
                .putLong(LAST_LAUNCH, System.currentTimeMillis())
                .apply();

        EventLog.append(context, "intentional_launch", purpose(context) + " → " + cleanTarget);
    }

    public static String summary(Context context) {
        SharedPreferences prefs = prefs(context);
        String purpose = purpose(context);
        String target = prefs.getString(LAST_TARGET, "");
        long last = prefs.getLong(LAST_LAUNCH, 0L);

        StringBuilder out = new StringBuilder();
        out.append("Selected purpose: ").append(purpose);

        if (target != null && !target.trim().isEmpty()) {
            out.append("\nLast launch: ").append(target.trim());
            if (last > 0L) {
                out.append(" • ").append(SignalStore.formatLastUpdated(last));
            }
        }

        return out.toString();
    }

    private static String clean(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }

        return value.trim();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
