package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class CustomCheckinStore {
    private static final String PREFS = "field_compass_custom_checkins";
    private static final int SLOT_COUNT = 4;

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

    public static void setLabel(Context context, int slot, String label) {
        String clean = label == null ? "" : label.trim();
        if (clean.isEmpty()) {
            clean = "Custom " + slot;
        }

        prefs(context).edit().putString(labelKey(slot), clean).apply();
        EventLog.append(context, "custom_checkin", "Renamed slot " + slot + " to " + clean);
    }

    public static void toggle(Context context, int slot) {
        boolean next = !active(context, slot);
        prefs(context).edit().putBoolean(activeKey(slot), next).apply();
        EventLog.append(context, "custom_checkin", (next ? "Checked: " : "Unchecked: ") + label(context, slot));
    }

    public static List<String> activeLabels(Context context) {
        ArrayList<String> labels = new ArrayList<>();

        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot)) {
                labels.add(label(context, slot));
            }
        }

        if (labels.isEmpty()) {
            labels.add("No custom check-ins active");
        }

        return labels;
    }

    public static String summary(Context context) {
        ArrayList<String> labels = new ArrayList<>();

        for (int slot = 1; slot <= SLOT_COUNT; slot++) {
            if (active(context, slot)) {
                labels.add(label(context, slot));
            }
        }

        if (labels.isEmpty()) {
            return "No custom check-ins";
        }

        return String.join(" · ", labels);
    }

    private static String labelKey(int slot) {
        return "label_" + slot;
    }

    private static String activeKey(int slot) {
        return "active_" + slot;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
