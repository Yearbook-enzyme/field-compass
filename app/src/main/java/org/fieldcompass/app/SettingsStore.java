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
    private static final String STEP_MOVEMENT_THRESHOLD = "step_movement_threshold";
    private static final String USAGE_INPUT_THRESHOLD = "usage_input_threshold";
    private static final String SHOW_RULE_DEBUG = "show_rule_debug";

    private SettingsStore() {}

    public static int practiceDayStartHour(Context context) {
        return clamp(prefs(context).getInt(PRACTICE_DAY_START_HOUR, 4), 0, 23);
    }

    public static void setPracticeDayStartHour(Context context, int hour) {
        prefs(context).edit().putInt(PRACTICE_DAY_START_HOUR, clamp(hour, 0, 23)).apply();
        EventLog.append(context, "settings", "Practice day starts at " + practiceDayStartHour(context) + ":00");
    }

    public static boolean rolloverCheckins(Context context) {
        return prefs(context).getBoolean(ROLLOVER_CHECKINS, true);
    }

    public static void setRolloverCheckins(Context context, boolean value) {
        prefs(context).edit().putBoolean(ROLLOVER_CHECKINS, value).apply();
        EventLog.append(context, "settings", "Check-in rollover " + (value ? "enabled" : "disabled"));
    }

    public static boolean rolloverDailyNote(Context context) {
        return prefs(context).getBoolean(ROLLOVER_DAILY_NOTE, false);
    }

    public static void setRolloverDailyNote(Context context, boolean value) {
        prefs(context).edit().putBoolean(ROLLOVER_DAILY_NOTE, value).apply();
        EventLog.append(context, "settings", "Daily note rollover " + (value ? "enabled" : "disabled"));
    }

    public static boolean compactMode(Context context) {
        return prefs(context).getBoolean(COMPACT_MODE, false);
    }

    public static void setCompactMode(Context context, boolean value) {
        prefs(context).edit().putBoolean(COMPACT_MODE, value).apply();
        EventLog.append(context, "settings", "Compact mode " + (value ? "enabled" : "disabled"));
    }

    public static int reminderIntervalMinutes(Context context) {
        return clamp(prefs(context).getInt(REMINDER_INTERVAL_MINUTES, 120), 60, 720);
    }

    public static void setReminderIntervalMinutes(Context context, int minutes) {
        prefs(context).edit().putInt(REMINDER_INTERVAL_MINUTES, clamp(minutes, 60, 720)).apply();
        EventLog.append(context, "settings", "Reminder interval set to " + reminderIntervalMinutes(context) + " minutes");
    }

    public static int quietAfterDoorwayMinutes(Context context) {
        return clamp(prefs(context).getInt(QUIET_AFTER_DOORWAY_MINUTES, 90), 0, 720);
    }

    public static void setQuietAfterDoorwayMinutes(Context context, int minutes) {
        prefs(context).edit().putInt(QUIET_AFTER_DOORWAY_MINUTES, clamp(minutes, 0, 720)).apply();
        EventLog.append(context, "settings", "Quiet after doorway set to " + quietAfterDoorwayMinutes(context) + " minutes");
    }

    public static int stepMovementThreshold(Context context) {
        return clamp(prefs(context).getInt(STEP_MOVEMENT_THRESHOLD, 1200), 0, 20000);
    }

    public static void setStepMovementThreshold(Context context, int steps) {
        prefs(context).edit().putInt(STEP_MOVEMENT_THRESHOLD, clamp(steps, 0, 20000)).apply();
        EventLog.append(context, "settings", "Step movement threshold set to " + stepMovementThreshold(context));
    }

    public static int usageInputThresholdMinutes(Context context) {
        return clamp(prefs(context).getInt(USAGE_INPUT_THRESHOLD, 100), 0, 720);
    }

    public static void setUsageInputThresholdMinutes(Context context, int minutes) {
        prefs(context).edit().putInt(USAGE_INPUT_THRESHOLD, clamp(minutes, 0, 720)).apply();
        EventLog.append(context, "settings", "Usage input threshold set to " + usageInputThresholdMinutes(context) + " minutes");
    }

    public static boolean showRuleDebug(Context context) {
        return prefs(context).getBoolean(SHOW_RULE_DEBUG, true);
    }

    public static void setShowRuleDebug(Context context, boolean value) {
        prefs(context).edit().putBoolean(SHOW_RULE_DEBUG, value).apply();
        EventLog.append(context, "settings", "Rule debug " + (value ? "shown" : "hidden"));
    }

    public static void resetRuleTuning(Context context) {
        prefs(context).edit()
                .putInt(STEP_MOVEMENT_THRESHOLD, 1200)
                .putInt(USAGE_INPUT_THRESHOLD, 100)
                .putBoolean(SHOW_RULE_DEBUG, true)
                .apply();
        EventLog.append(context, "settings", "Rule tuning reset");
    }

    public static String summary(Context context) {
        return "Practice day starts " + practiceDayStartHour(context) + ":00"
                + " • check-ins " + (rolloverCheckins(context) ? "roll over" : "stay")
                + " • note " + (rolloverDailyNote(context) ? "rolls over" : "stays")
                + " • reminders every " + reminderIntervalMinutes(context) + "m"
                + " • quiet after doorway " + quietAfterDoorwayMinutes(context) + "m"
                + " • step threshold " + stepMovementThreshold(context)
                + " • usage threshold " + usageInputThresholdMinutes(context) + "m"
                + " • debug " + (showRuleDebug(context) ? "shown" : "hidden");
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
