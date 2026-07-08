package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class SettingsStore {
    private static final String PREFS = "field_compass_settings";

    private static final String PRACTICE_DAY_START_HOUR = "practice_day_start_hour";
    private static final String ROLLOVER_CHECKINS = "rollover_checkins";
    private static final String ROLLOVER_DAILY_NOTE = "rollover_daily_note";
    private static final String COMPACT_MODE = "compact_mode";
    private static final String REMINDER_INTERVAL_MINUTES = "reminder_interval_minutes";
    private static final String QUIET_AFTER_DOORWAY_MINUTES = "quiet_after_doorway_minutes";

    private SettingsStore() {}

    public static int practiceDayStartHour(Context context) {
        int value = prefs(context).getInt(PRACTICE_DAY_START_HOUR, 4);
        if (value < 0 || value > 23) {
            return 4;
        }
        return value;
    }

    public static void setPracticeDayStartHour(Context context, int hour) {
        int safe = Math.max(0, Math.min(23, hour));
        prefs(context).edit().putInt(PRACTICE_DAY_START_HOUR, safe).apply();
        EventLog.append(context, "settings", "Practice-day boundary set to " + safe + ":00");
    }

    public static boolean rolloverCheckins(Context context) {
        return prefs(context).getBoolean(ROLLOVER_CHECKINS, true);
    }

    public static void setRolloverCheckins(Context context, boolean value) {
        prefs(context).edit().putBoolean(ROLLOVER_CHECKINS, value).apply();
        EventLog.append(context, "settings", value ? "Enabled check-in rollover" : "Disabled check-in rollover");
    }

    public static boolean rolloverDailyNote(Context context) {
        return prefs(context).getBoolean(ROLLOVER_DAILY_NOTE, true);
    }

    public static void setRolloverDailyNote(Context context, boolean value) {
        prefs(context).edit().putBoolean(ROLLOVER_DAILY_NOTE, value).apply();
        EventLog.append(context, "settings", value ? "Enabled daily-note rollover" : "Disabled daily-note rollover");
    }

    public static boolean compactMode(Context context) {
        return prefs(context).getBoolean(COMPACT_MODE, false);
    }

    public static void setCompactMode(Context context, boolean value) {
        prefs(context).edit().putBoolean(COMPACT_MODE, value).apply();
        EventLog.append(context, "settings", value ? "Enabled compact mode" : "Disabled compact mode");
    }

    public static int reminderIntervalMinutes(Context context) {
        int value = prefs(context).getInt(REMINDER_INTERVAL_MINUTES, 120);
        if (value < 30 || value > 720) {
            return 120;
        }
        return value;
    }

    public static void setReminderIntervalMinutes(Context context, int minutes) {
        int safe = Math.max(30, Math.min(720, minutes));
        prefs(context).edit().putInt(REMINDER_INTERVAL_MINUTES, safe).apply();
        EventLog.append(context, "settings", "Reminder interval set to " + safe + " minutes");
    }

    public static int quietAfterDoorwayMinutes(Context context) {
        int value = prefs(context).getInt(QUIET_AFTER_DOORWAY_MINUTES, 90);
        if (value < 0 || value > 720) {
            return 90;
        }
        return value;
    }

    public static void setQuietAfterDoorwayMinutes(Context context, int minutes) {
        int safe = Math.max(0, Math.min(720, minutes));
        prefs(context).edit().putInt(QUIET_AFTER_DOORWAY_MINUTES, safe).apply();
        EventLog.append(context, "settings", "Quiet-after-doorway set to " + safe + " minutes");
    }

    public static String summary(Context context) {
        return "Practice day starts at " + practiceDayStartHour(context) + ":00"
                + " • reminders every " + reminderIntervalMinutes(context) + " min"
                + " • quiet after doorway " + quietAfterDoorwayMinutes(context) + " min";
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
