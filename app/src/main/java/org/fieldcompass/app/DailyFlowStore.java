package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class DailyFlowStore {
    private static final String PREFS = "field_compass_daily_flow";
    private static final String START_NOTE = "start_note";
    private static final String CLOSE_NOTE = "close_note";
    private static final String START_UPDATED = "start_updated";
    private static final String CLOSE_UPDATED = "close_updated";

    private DailyFlowStore() {}

    public static String startNote(Context context) {
        return prefs(context).getString(START_NOTE, "");
    }

    public static String closeNote(Context context) {
        return prefs(context).getString(CLOSE_NOTE, "");
    }

    public static void saveStart(Context context, String text) {
        prefs(context).edit()
                .putString(START_NOTE, clean(text))
                .putLong(START_UPDATED, System.currentTimeMillis())
                .apply();
        EventLog.append(context, "daily_start", "Saved daily start");
    }

    public static void saveClose(Context context, String text) {
        prefs(context).edit()
                .putString(CLOSE_NOTE, clean(text))
                .putLong(CLOSE_UPDATED, System.currentTimeMillis())
                .apply();
        EventLog.append(context, "daily_close", "Saved daily close");
    }

    public static String summary(Context context) {
        String start = startNote(context);
        String close = closeNote(context);
        return "Start: " + (start.trim().isEmpty() ? "none" : start)
                + "\nClose: " + (close.trim().isEmpty() ? "none" : close);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
