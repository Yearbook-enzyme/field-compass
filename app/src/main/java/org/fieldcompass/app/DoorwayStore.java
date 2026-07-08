package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class DoorwayStore {
    private static final String PREFS = "field_compass_doorway";
    private static final String SELECTED = "selected";
    private static final String LAST_FEEDBACK = "last_feedback";
    private static final String LAST_UPDATED = "last_updated";

    public static final String[] PRESETS = new String[]{
            "Walk 8 minutes",
            "Eat dense food",
            "Drink water",
            "Clean one visible surface",
            "Write the next physical action",
            "Message one person",
            "Open project for 10 minutes",
            "Rest intentionally",
            "Reduce input",
            "Prepare tomorrow's first object"
    };

    private DoorwayStore() {}

    public static String selected(Context context) {
        return prefs(context).getString(SELECTED, "");
    }

    public static String selectedOrSuggested(Context context, String suggested) {
        String selected = selected(context);
        return selected.trim().isEmpty() ? suggested : selected;
    }

    public static void select(Context context, String doorway) {
        String clean = doorway == null ? "" : doorway.trim();
        prefs(context).edit()
                .putString(SELECTED, clean)
                .putLong(LAST_UPDATED, System.currentTimeMillis())
                .apply();
        EventLog.append(context, "doorway", clean.isEmpty() ? "Cleared selected doorway" : "Selected doorway: " + clean);
        FieldCompassWidgetProvider.updateAll(context);
    }

    public static void clearSelected(Context context) {
        select(context, "");
    }

    public static String lastFeedback(Context context) {
        return prefs(context).getString(LAST_FEEDBACK, "");
    }

    public static void setFeedback(Context context, String feedback) {
        String clean = feedback == null ? "" : feedback.trim();
        prefs(context).edit()
                .putString(LAST_FEEDBACK, clean)
                .putLong(LAST_UPDATED, System.currentTimeMillis())
                .apply();
        EventLog.append(context, "doorway_feedback", clean.isEmpty() ? "Cleared doorway feedback" : "Doorway feedback: " + clean);
    }

    public static String summary(Context context) {
        String selected = selected(context);
        String feedback = lastFeedback(context);

        if (selected.trim().isEmpty() && feedback.trim().isEmpty()) {
            return "No selected doorway or feedback yet.";
        }

        return "Selected: " + (selected.trim().isEmpty() ? "none" : selected)
                + " • Last feedback: " + (feedback.trim().isEmpty() ? "none" : feedback)
                + "\n" + DoorwayMemoryStore.summary(context);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
