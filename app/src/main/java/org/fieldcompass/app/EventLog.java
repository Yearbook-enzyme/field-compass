package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class EventLog {
    private static final String PREFS = "field_compass_event_log";
    private static final String KEY_EVENTS_JSON = "events_json";
    private static final String KEY_LEGACY_EVENTS = "events";
    private static final int MAX_EVENTS = 80;

    private EventLog() {}

    public static void append(Context context, String label) {
        append(context, "event", label);
    }

    public static void append(Context context, String type, String label) {
        if (context == null) {
            return;
        }

        String cleanType = clean(type, "event");
        String cleanLabel = clean(label, "");
        if (cleanLabel.isEmpty()) {
            return;
        }

        JSONArray events = loadEvents(context);

        JSONObject object = new JSONObject();
        try {
            object.put("time", System.currentTimeMillis());
            object.put("type", cleanType);
            object.put("label", cleanLabel);
        } catch (JSONException ignored) {
            return;
        }

        JSONArray next = new JSONArray();
        next.put(object);

        for (int i = 0; i < events.length() && i < MAX_EVENTS - 1; i++) {
            JSONObject item = events.optJSONObject(i);
            if (item != null) {
                next.put(item);
            }
        }

        prefs(context).edit()
                .putString(KEY_EVENTS_JSON, next.toString())
                .apply();
    }

    public static List<String> recentLabels(Context context) {
        ArrayList<String> rows = new ArrayList<>();
        JSONArray events = loadEvents(context);

        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);

        for (int i = 0; i < events.length(); i++) {
            JSONObject item = events.optJSONObject(i);
            if (item == null) {
                continue;
            }

            long time = item.optLong("time", 0L);
            String type = item.optString("type", "event");
            String label = item.optString("label", "");

            if (label.trim().isEmpty()) {
                continue;
            }

            String prefix = time > 0L ? format.format(new Date(time)) : "unknown time";
            rows.add(prefix + " — " + type + ": " + label);
        }

        if (rows.isEmpty()) {
            rows.add("No local history yet");
        }

        return rows;
    }

    public static String rawExport(Context context) {
        return loadEvents(context).toString();
    }

    public static void clear(Context context) {
        prefs(context).edit()
                .remove(KEY_EVENTS_JSON)
                .remove(KEY_LEGACY_EVENTS)
                .apply();
    }

    private static JSONArray loadEvents(Context context) {
        SharedPreferences prefs = prefs(context);
        String raw = prefs.getString(KEY_EVENTS_JSON, "");

        if (raw != null && raw.trim().startsWith("[")) {
            try {
                return new JSONArray(raw);
            } catch (JSONException ignored) {
                // Fall through to legacy migration.
            }
        }

        JSONArray migrated = migrateLegacy(prefs.getString(KEY_LEGACY_EVENTS, ""));
        if (migrated.length() > 0) {
            prefs.edit().putString(KEY_EVENTS_JSON, migrated.toString()).apply();
        }

        return migrated;
    }

    private static JSONArray migrateLegacy(String raw) {
        JSONArray array = new JSONArray();

        if (raw == null || raw.trim().isEmpty()) {
            return array;
        }

        String[] lines = raw.split("\\n");
        long now = System.currentTimeMillis();

        for (int i = 0; i < lines.length && i < MAX_EVENTS; i++) {
            String line = lines[i] == null ? "" : lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }

            JSONObject object = new JSONObject();
            try {
                object.put("time", now - (long) i * 1000L);
                object.put("type", "legacy");
                object.put("label", line);
                array.put(object);
            } catch (JSONException ignored) {
                // Skip malformed legacy entries.
            }
        }

        return array;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String clean(String value, String fallback) {
        if (value == null) {
            return fallback;
        }

        String clean = value.trim();
        return clean.isEmpty() ? fallback : clean;
    }
}
