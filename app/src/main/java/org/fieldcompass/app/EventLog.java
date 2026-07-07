package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class EventLog {
    private static final String PREFS = "field_compass_event_log";
    private static final String RAW_EVENTS = "raw_events";
    private static final int MAX_EVENTS = 30;

    private EventLog() {}

    public static void append(Context context, String label) {
        long now = System.currentTimeMillis();
        String cleanLabel = sanitize(label);
        String entry = now + "|" + cleanLabel;

        ArrayList<String> entries = new ArrayList<>();
        entries.add(entry);
        entries.addAll(rawEntries(context));

        while (entries.size() > MAX_EVENTS) {
            entries.remove(entries.size() - 1);
        }

        saveRawEntries(context, entries);
    }

    public static List<String> recentLabels(Context context) {
        ArrayList<String> labels = new ArrayList<>();
        SimpleDateFormat fmt = new SimpleDateFormat("EEE h:mm a", Locale.getDefault());

        for (String entry : rawEntries(context)) {
            int split = entry.indexOf('|');
            if (split <= 0 || split >= entry.length() - 1) {
                continue;
            }

            try {
                long millis = Long.parseLong(entry.substring(0, split));
                String label = entry.substring(split + 1);
                labels.add(fmt.format(new Date(millis)) + " — " + label);
            } catch (NumberFormatException ignored) {
                // Ignore malformed local history rows.
            }
        }

        if (labels.isEmpty()) {
            labels.add("No local history yet");
        }

        return labels;
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(RAW_EVENTS).apply();
    }

    private static ArrayList<String> rawEntries(Context context) {
        String raw = prefs(context).getString(RAW_EVENTS, "");
        ArrayList<String> entries = new ArrayList<>();

        if (raw == null || raw.trim().isEmpty()) {
            return entries;
        }

        String[] lines = raw.split("\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                entries.add(trimmed);
            }
        }

        return entries;
    }

    private static void saveRawEntries(Context context, List<String> entries) {
        StringBuilder builder = new StringBuilder();

        for (String entry : entries) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(entry);
        }

        prefs(context).edit().putString(RAW_EVENTS, builder.toString()).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String sanitize(String value) {
        return value
                .replace("|", "/")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }
}
