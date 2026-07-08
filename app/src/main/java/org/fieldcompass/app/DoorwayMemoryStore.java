package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DoorwayMemoryStore {
    private static final String PREFS = "field_compass_doorway_memory";

    private static final String LAST_RULE = "last_rule";
    private static final String LAST_STATE = "last_state";
    private static final String LAST_DOORWAY = "last_doorway";
    private static final String LAST_FEEDBACK = "last_feedback";
    private static final String LAST_AT = "last_at";

    public static final String FEEDBACK_HELPED = "Helped";
    public static final String FEEDBACK_NEUTRAL = "Neutral";
    public static final String FEEDBACK_WRONG = "Wrong doorway";
    public static final String FEEDBACK_TOO_BIG = "Too big";
    public static final String FEEDBACK_TOO_SMALL = "Too small";

    private DoorwayMemoryStore() {}

    public static void record(Context context, String ruleId, String stateName, String doorway, String feedback) {
        String cleanRule = clean(ruleId, "unknown_rule");
        String cleanState = clean(stateName, "Unknown state");
        String cleanDoorway = normalizeDoorway(doorway);
        String cleanFeedback = clean(feedback, "");

        if (cleanDoorway.isEmpty() || cleanFeedback.isEmpty()) {
            return;
        }

        String key = key(cleanRule, cleanDoorway);
        SharedPreferences prefs = prefs(context);

        SharedPreferences.Editor edit = prefs.edit()
                .putString(LAST_RULE, cleanRule)
                .putString(LAST_STATE, cleanState)
                .putString(LAST_DOORWAY, cleanDoorway)
                .putString(LAST_FEEDBACK, cleanFeedback)
                .putLong(LAST_AT, System.currentTimeMillis())
                .putString(key + "_rule", cleanRule)
                .putString(key + "_doorway", cleanDoorway)
                .putString(key + "_state", cleanState)
                .putString(key + "_last_feedback", cleanFeedback)
                .putLong(key + "_last_at", System.currentTimeMillis());

        edit.putInt(key + "_total", prefs.getInt(key + "_total", 0) + 1);

        if (FEEDBACK_HELPED.equalsIgnoreCase(cleanFeedback)) {
            edit.putInt(key + "_helped", prefs.getInt(key + "_helped", 0) + 1);
        } else if (FEEDBACK_NEUTRAL.equalsIgnoreCase(cleanFeedback)) {
            edit.putInt(key + "_neutral", prefs.getInt(key + "_neutral", 0) + 1);
        } else if (FEEDBACK_WRONG.equalsIgnoreCase(cleanFeedback)) {
            edit.putInt(key + "_wrong", prefs.getInt(key + "_wrong", 0) + 1);
        } else if (FEEDBACK_TOO_BIG.equalsIgnoreCase(cleanFeedback)) {
            edit.putInt(key + "_too_big", prefs.getInt(key + "_too_big", 0) + 1);
        } else if (FEEDBACK_TOO_SMALL.equalsIgnoreCase(cleanFeedback)) {
            edit.putInt(key + "_too_small", prefs.getInt(key + "_too_small", 0) + 1);
        }

        edit.apply();

        EventLog.append(context, "doorway_memory", cleanFeedback + " • " + cleanState + " • " + cleanDoorway);
    }

    public static String adjustSuggestion(Context context, String ruleId, String suggested) {
        String cleanRule = clean(ruleId, "unknown_rule");
        String cleanDoorway = normalizeDoorway(suggested);

        if (cleanDoorway.isEmpty()) {
            return "";
        }

        SharedPreferences prefs = prefs(context);
        String key = key(cleanRule, cleanDoorway);

        int helped = prefs.getInt(key + "_helped", 0);
        int neutral = prefs.getInt(key + "_neutral", 0);
        int wrong = prefs.getInt(key + "_wrong", 0);
        int tooBig = prefs.getInt(key + "_too_big", 0);
        int tooSmall = prefs.getInt(key + "_too_small", 0);

        if (wrong >= helped + neutral + 1 && wrong >= 1) {
            return "Choose a different doorway than this one: " + cleanDoorway;
        }

        if (tooBig >= helped + neutral + 1 && tooBig >= 1) {
            return shrink(cleanDoorway);
        }

        if (tooSmall >= helped + neutral + 2 && tooSmall >= 2) {
            return expand(cleanDoorway);
        }

        if (helped >= 2 && helped >= wrong + tooBig) {
            return cleanDoorway + " (worked before for this state)";
        }

        return cleanDoorway;
    }

    public static List<String> evidence(Context context) {
        ArrayList<String> rows = new ArrayList<>();
        SharedPreferences prefs = prefs(context);

        String lastRule = prefs.getString(LAST_RULE, "");
        String lastState = prefs.getString(LAST_STATE, "");
        String lastDoorway = prefs.getString(LAST_DOORWAY, "");
        String lastFeedback = prefs.getString(LAST_FEEDBACK, "");
        long lastAt = prefs.getLong(LAST_AT, 0L);

        if (lastDoorway == null || lastDoorway.trim().isEmpty()) {
            return rows;
        }

        String key = key(lastRule, lastDoorway);
        int helped = prefs.getInt(key + "_helped", 0);
        int neutral = prefs.getInt(key + "_neutral", 0);
        int wrong = prefs.getInt(key + "_wrong", 0);
        int tooBig = prefs.getInt(key + "_too_big", 0);
        int tooSmall = prefs.getInt(key + "_too_small", 0);
        int total = prefs.getInt(key + "_total", 0);

        rows.add("Doorway memory last feedback: " + safe(lastFeedback, "unknown")
                + " for " + safe(lastState, safe(lastRule, "unknown state"))
                + " • " + safe(lastDoorway, "unknown doorway")
                + (lastAt > 0L ? " • " + SignalStore.formatLastUpdated(lastAt) : "") + ".");

        rows.add("Doorway memory counts for that pairing: helped " + helped
                + ", neutral " + neutral
                + ", wrong " + wrong
                + ", too big " + tooBig
                + ", too small " + tooSmall
                + " • total " + total + ".");

        return rows;
    }

    public static String summary(Context context) {
        SharedPreferences prefs = prefs(context);

        String lastState = prefs.getString(LAST_STATE, "");
        String lastDoorway = prefs.getString(LAST_DOORWAY, "");
        String lastFeedback = prefs.getString(LAST_FEEDBACK, "");
        long lastAt = prefs.getLong(LAST_AT, 0L);

        if (lastDoorway == null || lastDoorway.trim().isEmpty()) {
            return "No doorway feedback memory yet.";
        }

        return "Last memory: " + safe(lastFeedback, "unknown feedback")
                + " • " + safe(lastState, "unknown state")
                + " • " + safe(lastDoorway, "unknown doorway")
                + (lastAt > 0L ? "\nUpdated: " + SignalStore.formatLastUpdated(lastAt) : "");
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
        EventLog.append(context, "doorway_memory", "Cleared doorway feedback memory");
    }

    private static String shrink(String doorway) {
        String lower = doorway.toLowerCase(Locale.US);

        if (lower.contains("walk")) {
            return "Walk 2 minutes.";
        }

        if (lower.contains("20-minute") || lower.contains("20 minute")) {
            return "Open it for 5 minutes only.";
        }

        if (lower.contains("10 minutes") || lower.contains("10-minute")) {
            return "Open it for 2 minutes only.";
        }

        if (lower.contains("message")) {
            return "Write a one-sentence draft without sending yet.";
        }

        if (lower.contains("clean")) {
            return "Clear one object from one visible surface.";
        }

        if (lower.contains("write")) {
            return "Write only the next physical action.";
        }

        if (lower.contains("eat")) {
            return "Take one bite or prepare one dense snack.";
        }

        if (lower.contains("reduce input")) {
            return "Put the phone face down for 2 minutes.";
        }

        if (lower.contains("prepare tomorrow")) {
            return "Place one object for tomorrow.";
        }

        if (lower.contains("rest")) {
            return "Lie down for 3 minutes without deciding anything.";
        }

        return "Do the smallest visible version of: " + doorway;
    }

    private static String expand(String doorway) {
        String lower = doorway.toLowerCase(Locale.US);

        if (lower.contains("walk")) {
            return "Walk 12 minutes or until your state visibly changes.";
        }

        if (lower.contains("write")) {
            return "Write the next action, then do the first 5 minutes.";
        }

        if (lower.contains("clean")) {
            return "Clean one visible surface for 10 minutes.";
        }

        if (lower.contains("message")) {
            return "Send one useful message, then choose the next contact if obvious.";
        }

        if (lower.contains("open project")) {
            return "Open project for 20 minutes before checking feeds.";
        }

        return "Do a slightly larger version of: " + doorway;
    }

    private static String key(String ruleId, String doorway) {
        return "pair_" + safeKey(ruleId) + "__" + safeKey(normalizeDoorway(doorway));
    }

    private static String normalizeDoorway(String doorway) {
        if (doorway == null) {
            return "";
        }

        String clean = doorway.trim();

        int marker = clean.indexOf(" (worked before");
        if (marker >= 0) {
            clean = clean.substring(0, marker).trim();
        }

        if (clean.startsWith("Choose a different doorway than this one: ")) {
            clean = clean.substring("Choose a different doorway than this one: ".length()).trim();
        }

        if (clean.startsWith("Do the smallest visible version of: ")) {
            clean = clean.substring("Do the smallest visible version of: ".length()).trim();
        }

        if (clean.startsWith("Do a slightly larger version of: ")) {
            clean = clean.substring("Do a slightly larger version of: ".length()).trim();
        }

        return clean;
    }

    private static String safeKey(String value) {
        return clean(value, "unknown")
                .toLowerCase(Locale.US)
                .replaceAll("[^a-z0-9]+", "_");
    }

    private static String clean(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }

        return value.trim();
    }

    private static String safe(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
