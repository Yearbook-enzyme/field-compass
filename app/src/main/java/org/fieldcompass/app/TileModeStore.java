package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class TileModeStore {
    private static final String PREFS = "field_compass_tile_mode";
    private static final String MODE_INDEX = "mode_index";

    public static final int MODE_REFRESH = 0;
    public static final int MODE_OPEN = 1;
    public static final int MODE_ATE = 2;
    public static final int MODE_MOVED = 3;
    public static final int MODE_DONE = 4;
    public static final int MODE_REDUCE_INPUT = 5;

    private static final int MODE_COUNT = 6;

    private TileModeStore() {}

    public static int currentMode(Context context) {
        return clamp(prefs(context).getInt(MODE_INDEX, MODE_REFRESH));
    }

    public static int advance(Context context) {
        int next = (currentMode(context) + 1) % MODE_COUNT;
        prefs(context).edit().putInt(MODE_INDEX, next).apply();
        EventLog.append(context, "tile_mode", "Next tile mode: " + labelForMode(next));
        return next;
    }

    public static void setMode(Context context, int mode) {
        int clean = clamp(mode);
        prefs(context).edit().putInt(MODE_INDEX, clean).apply();
        EventLog.append(context, "tile_mode", "Tile mode set: " + labelForMode(clean));
    }

    public static String currentLabel(Context context) {
        return labelForMode(currentMode(context));
    }

    public static String subtitle(Context context) {
        return "Tap: " + currentLabel(context);
    }

    public static String summary(Context context) {
        return "Next tile tap: " + currentLabel(context)
                + "\nCycle: Refresh → Open → Ate → Moved → Doorway done → Reduce input"
                + "\nEach tap performs the current mode, then advances to the next one.";
    }

    public static String labelForMode(int mode) {
        switch (clamp(mode)) {
            case MODE_OPEN:
                return "Open";
            case MODE_ATE:
                return "Ate";
            case MODE_MOVED:
                return "Moved";
            case MODE_DONE:
                return "Doorway done";
            case MODE_REDUCE_INPUT:
                return "Reduce input";
            case MODE_REFRESH:
            default:
                return "Refresh";
        }
    }

    private static int clamp(int mode) {
        if (mode < 0 || mode >= MODE_COUNT) {
            return MODE_REFRESH;
        }
        return mode;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
