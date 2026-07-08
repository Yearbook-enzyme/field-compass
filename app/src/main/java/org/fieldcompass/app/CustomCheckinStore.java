package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class CustomCheckinStore {
    private static final String PREFS = "field_compass_custom_checkins";
    private static final int SLOT_COUNT = 4;

    public static final String HINT_NONE = "none";
    public static final String HINT_FUEL = "fuel";
    public static final String HINT_MOVEMENT = "movement";
    public static final String HINT_REST = "rest";
    public static final String HINT_INPUT = "input";
    public static final String HINT_AVOIDANCE = "avoidance";
    public static final String HINT_CLARITY = "clarity";
    public static final String HINT_SOCIAL = "social";
    public static final String HINT_ENVIRONMENT = "environment";
    public static final String HINT_BODY = "body";

    private CustomCheckinStore() {}

    public static int slotCount() {
        return SLOT_COUNT;
    }

    public static String label(Context context, int slot) {
        return prefs(context).getString(labelKey(slot), "Custom " + slot);
    }

    public static boolean active(Context context, int slot) {
        return prefs(context).getBoolean(activeKey(slot), false);
    }

    public static String stateHint(Context context, int slot) {
        return normalizeHint(prefs(context).getString(stateHintKey(slot), HINT_NONE));
    }

    public static String doorwayHint(Context context, int slot) {
        return prefs(context).getString(doorwayHintKey(slot), "");
    }

    public static void setLabel(Context context, int slot, String label) {
        String clean = label == null ? "" : label.trim();
        if (clean.isEmpty()) {
            clean = "Custom " + slot;
        }

        prefs(context).edit().putString(labelKey(slot), clean).apply();
        EventLog.append(context, "custom_checkin", "Renamed slot " + slot + " to " + clean);
    }

    public static void setStateHint(Context context, int slot, String hint) {
        String clean = normalizeHint(hint);
        prefs(context).edit().putString(stateHintKey(slot), clean).apply();
        EventLog.append(context, "custom_checkin", "Slot " + slot + " state hint: " + clean);
    }

    public static void setDoorwayHint(Context context, int slot, String hint) {
        String clean = hint == null ? "" : hint.trim();
        prefs(context).edit().putString(doorwayHintKey(slot), clean).apply();
        EventLog.append(context, "custom_checkin", "Slot " + slot + " doorway hint updated");
    }

    public static void toggle(Context context, int slot) {
        boolean next = !active(context, slot);
        prefs(context).edit().putBoolean(activeKey(slot), next).apply();
        EventLog.append(context, "custom_checkin", (next ? "Checked: " : "Unchecked: ") + label(context, slot));
    }

    public static boolean hasActiveHint(Context context, String hint) {
        String normalized = normalizeHint(hint);

        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot) && normalized.equals(stateHint(context, slot))) {
                return true;
            }
        }

        return false;
    }

    public static List<String> activeLabels(Context context) {
        ArrayList<String> labels = new ArrayList<>();

        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot)) {
                String hint = stateHint(context, slot);
                labels.add(label(context, slot) + (HINT_NONE.equals(hint) ? "" : " → " + hint));
            }
        }

        if (labels.isEmpty()) {
            labels.add("No custom check-ins active");
        }

        return labels;
    }

    public static String firstActiveDoorwayHint(Context context) {
        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot)) {
                String hint = doorwayHint(context, slot);
                if (hint != null && !hint.trim().isEmpty()) {
                    return hint.trim();
                }
            }
        }

        return "";
    }

    public static String summary(Context context) {
        ArrayList<String> labels = new ArrayList<>();

        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot)) {
                String hint = stateHint(context, slot);
                String label = label(context, slot);
                if (!HINT_NONE.equals(hint)) {
                    label += "→" + hint;
                }
                labels.add(label);
            }
        }

        if (labels.isEmpty()) {
            return "No custom check-ins";
        }

        return String.join(" · ", labels);
    }

    public static String hintHelp() {
        return "Hints: none, fuel, movement, rest, input, avoidance, clarity, social, environment, body";
    }

    public static String normalizeHint(String hint) {
        if (hint == null) {
            return HINT_NONE;
        }

        String clean = hint.trim().toLowerCase();

        if (clean.equals(HINT_FUEL)
                || clean.equals(HINT_MOVEMENT)
                || clean.equals(HINT_REST)
                || clean.equals(HINT_INPUT)
                || clean.equals(HINT_AVOIDANCE)
                || clean.equals(HINT_CLARITY)
                || clean.equals(HINT_SOCIAL)
                || clean.equals(HINT_ENVIRONMENT)
                || clean.equals(HINT_BODY)) {
            return clean;
        }

        return HINT_NONE;
    }

    private static String labelKey(int slot) {
        return "label_" + slot;
    }

    private static String activeKey(int slot) {
        return "active_" + slot;
    }

    private static String stateHintKey(int slot) {
        return "state_hint_" + slot;
    }

    private static String doorwayHintKey(int slot) {
        return "doorway_hint_" + slot;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
