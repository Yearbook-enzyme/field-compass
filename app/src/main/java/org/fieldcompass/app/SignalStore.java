package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class SignalStore {
    private static final String PREFS = "field_compass_manual_signals";

    private static final String ATE = "ate";
    private static final String MOVED = "moved";
    private static final String NEEDS_REST = "needs_rest";
    private static final String SCATTERED = "scattered";
    private static final String AVOIDING = "avoiding";
    private static final String CLEAR = "clear";
    private static final String DOORWAY_DONE = "doorway_done";
    private static final String DOORWAY_DONE_COUNT = "doorway_done_count";
    private static final String LAST_UPDATED = "last_updated";
    private static final String LAST_DOORWAY_DONE = "last_doorway_done";

    private static final String HYDRATED = "hydrated";
    private static final String OUTSIDE = "outside";
    private static final String CLEAN_SURFACE = "clean_surface";
    private static final String SOCIAL_CONTACT = "social_contact";
    private static final String TOO_MUCH_INPUT = "too_much_input";
    private static final String HUNGRY = "hungry";
    private static final String OVERSTIMULATED = "overstimulated";
    private static final String UNDERSTIMULATED = "understimulated";
    private static final String VAGUE_TASK = "vague_task";
    private static final String SCARY_TASK = "scary_task";

    private SignalStore() {}

    public static ManualSignals load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        ManualSignals signals = new ManualSignals();
        signals.ate = prefs.getBoolean(ATE, false);
        signals.moved = prefs.getBoolean(MOVED, false);
        signals.needsRest = prefs.getBoolean(NEEDS_REST, false);
        signals.scattered = prefs.getBoolean(SCATTERED, false);
        signals.avoiding = prefs.getBoolean(AVOIDING, false);
        signals.clear = prefs.getBoolean(CLEAR, false);
        signals.doorwayDone = prefs.getBoolean(DOORWAY_DONE, false);
        signals.doorwayDoneCount = prefs.getInt(DOORWAY_DONE_COUNT, 0);
        signals.lastUpdatedMillis = prefs.getLong(LAST_UPDATED, 0L);
        signals.lastDoorwayDoneMillis = prefs.getLong(LAST_DOORWAY_DONE, 0L);

        signals.hydrated = prefs.getBoolean(HYDRATED, false);
        signals.outside = prefs.getBoolean(OUTSIDE, false);
        signals.cleanSurface = prefs.getBoolean(CLEAN_SURFACE, false);
        signals.socialContact = prefs.getBoolean(SOCIAL_CONTACT, false);
        signals.tooMuchInput = prefs.getBoolean(TOO_MUCH_INPUT, false);
        signals.hungry = prefs.getBoolean(HUNGRY, false);
        signals.overstimulated = prefs.getBoolean(OVERSTIMULATED, false);
        signals.understimulated = prefs.getBoolean(UNDERSTIMULATED, false);
        signals.vagueTask = prefs.getBoolean(VAGUE_TASK, false);
        signals.scaryTask = prefs.getBoolean(SCARY_TASK, false);

        if (SettingsStore.rolloverCheckins(context)
                && signals.hasAnySignal()
                && PracticeDay.isBeforeCurrentPracticeDay(context, signals.lastUpdatedMillis)) {
            signals.reset();
            save(context, signals);
            EventLog.append(context, "rollover", "Rolled over stale check-ins");
        }

        return signals;
    }

    public static void save(Context context, ManualSignals signals) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(ATE, signals.ate)
                .putBoolean(MOVED, signals.moved)
                .putBoolean(NEEDS_REST, signals.needsRest)
                .putBoolean(SCATTERED, signals.scattered)
                .putBoolean(AVOIDING, signals.avoiding)
                .putBoolean(CLEAR, signals.clear)
                .putBoolean(DOORWAY_DONE, signals.doorwayDone)
                .putInt(DOORWAY_DONE_COUNT, signals.doorwayDoneCount)
                .putLong(LAST_UPDATED, signals.lastUpdatedMillis)
                .putLong(LAST_DOORWAY_DONE, signals.lastDoorwayDoneMillis)
                .putBoolean(HYDRATED, signals.hydrated)
                .putBoolean(OUTSIDE, signals.outside)
                .putBoolean(CLEAN_SURFACE, signals.cleanSurface)
                .putBoolean(SOCIAL_CONTACT, signals.socialContact)
                .putBoolean(TOO_MUCH_INPUT, signals.tooMuchInput)
                .putBoolean(HUNGRY, signals.hungry)
                .putBoolean(OVERSTIMULATED, signals.overstimulated)
                .putBoolean(UNDERSTIMULATED, signals.understimulated)
                .putBoolean(VAGUE_TASK, signals.vagueTask)
                .putBoolean(SCARY_TASK, signals.scaryTask)
                .apply();
    }

    public static String formatLastUpdated(long millis) {
        if (millis <= 0L) {
            return "Never";
        }

        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault());
        return fmt.format(new Date(millis));
    }
}
