package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

public final class LocalBackup {
    private static final int SCHEMA_VERSION = 5;

    private static final String PREF_SIGNALS = "field_compass_manual_signals";
    private static final String PREF_NOTE = "field_compass_daily_note";
    private static final String PREF_EVENTS = "field_compass_event_log";
    private static final String PREF_REMINDERS = "field_compass_reminders";
    private static final String PREF_SETTINGS = "field_compass_settings";
    private static final String PREF_DOORWAY = "field_compass_doorway";
    private static final String PREF_DAILY_FLOW = "field_compass_daily_flow";
    private static final String PREF_INTEGRATIONS = "field_compass_integrations";
    private static final String PREF_CUSTOM_CHECKINS = "field_compass_custom_checkins";
    private static final String PREF_HEALTH_CONNECT = "field_compass_health_connect";
    private static final String PREF_HEALTH_SNAPSHOT = "field_compass_health_snapshot";

    private LocalBackup() {}

    public static String exportJson(Context context) throws JSONException {
        JSONObject root = new JSONObject();

        root.put("schema_version", SCHEMA_VERSION);
        root.put("app", "Field Compass");
        root.put("practice_day", PracticeDay.currentPracticeDayLabel(context));
        root.put("exported_at", System.currentTimeMillis());

        root.put("manual_signals", prefsToJson(context, PREF_SIGNALS));
        root.put("daily_note", prefsToJson(context, PREF_NOTE));
        root.put("event_log", prefsToJson(context, PREF_EVENTS));
        root.put("reminders", prefsToJson(context, PREF_REMINDERS));
        root.put("settings", prefsToJson(context, PREF_SETTINGS));
        root.put("doorway", prefsToJson(context, PREF_DOORWAY));
        root.put("daily_flow", prefsToJson(context, PREF_DAILY_FLOW));
        root.put("integrations", prefsToJson(context, PREF_INTEGRATIONS));
        root.put("custom_checkins", prefsToJson(context, PREF_CUSTOM_CHECKINS));
        root.put("health_connect", prefsToJson(context, PREF_HEALTH_CONNECT));
        root.put("health_snapshot", prefsToJson(context, PREF_HEALTH_SNAPSHOT));

        EventLog.append(context, "backup", "Copied JSON export");
        return root.toString(2);
    }

    public static void importJson(Context context, String json) throws JSONException {
        if (json == null || json.trim().isEmpty()) {
            throw new JSONException("Import JSON is empty");
        }

        JSONObject root = new JSONObject(json);

        int version = root.optInt("schema_version", -1);
        if (version < 1 || version > SCHEMA_VERSION) {
            throw new JSONException("Unsupported schema_version: " + version);
        }

        restorePrefs(context, PREF_SIGNALS, root.optJSONObject("manual_signals"));
        restorePrefs(context, PREF_NOTE, root.optJSONObject("daily_note"));
        restorePrefs(context, PREF_EVENTS, root.optJSONObject("event_log"));
        restorePrefs(context, PREF_REMINDERS, root.optJSONObject("reminders"));

        if (version >= 2) {
            restorePrefs(context, PREF_SETTINGS, root.optJSONObject("settings"));
            restorePrefs(context, PREF_DOORWAY, root.optJSONObject("doorway"));
            restorePrefs(context, PREF_DAILY_FLOW, root.optJSONObject("daily_flow"));
        }

        if (version >= 3) {
            restorePrefs(context, PREF_INTEGRATIONS, root.optJSONObject("integrations"));
            restorePrefs(context, PREF_CUSTOM_CHECKINS, root.optJSONObject("custom_checkins"));
        }

        if (version >= 4) {
            restorePrefs(context, PREF_HEALTH_CONNECT, root.optJSONObject("health_connect"));
        }

        if (version >= 5) {
            restorePrefs(context, PREF_HEALTH_SNAPSHOT, root.optJSONObject("health_snapshot"));
        }

        if (ReminderStore.isEnabled(context)) {
            ReminderScheduler.schedule(context);
        } else {
            ReminderScheduler.cancel(context);
        }

        EventLog.append(context, "backup", "Imported JSON backup");
        FieldCompassWidgetProvider.updateAll(context);
    }

    private static JSONObject prefsToJson(Context context, String prefName) throws JSONException {
        SharedPreferences prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
        JSONObject object = new JSONObject();

        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            Object value = entry.getValue();

            if (value instanceof Boolean || value instanceof Integer || value instanceof Long || value instanceof String) {
                object.put(entry.getKey(), value);
            }
        }

        return object;
    }

    private static void restorePrefs(Context context, String prefName, JSONObject object) throws JSONException {
        if (object == null) {
            return;
        }

        SharedPreferences.Editor editor = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                .edit()
                .clear();

        java.util.Iterator<String> keys = object.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = object.get(key);

            if (value instanceof Boolean) {
                editor.putBoolean(key, (Boolean) value);
            } else if (value instanceof Integer) {
                editor.putInt(key, (Integer) value);
            } else if (value instanceof Long) {
                editor.putLong(key, (Long) value);
            } else if (value instanceof String) {
                editor.putString(key, (String) value);
            } else if (value instanceof Number) {
                long longValue = ((Number) value).longValue();

                if (longValue <= Integer.MAX_VALUE && longValue >= Integer.MIN_VALUE) {
                    editor.putInt(key, (int) longValue);
                } else {
                    editor.putLong(key, longValue);
                }
            }
        }

        editor.apply();
    }
}
