package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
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

        if (signals.hasAnySignal() && isBeforeCurrentPracticeDay(signals.lastUpdatedMillis)) {
            signals.reset();
            save(context, signals);
            EventLog.append(context, "Rolled over stale check-ins");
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
                .apply();
    }

    public static String formatLastUpdated(long millis) {
        if (millis <= 0L) {
            return "Never";
        }

        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault());
        return fmt.format(new Date(millis));
    }

    private static boolean isBeforeCurrentPracticeDay(long millis) {
        if (millis <= 0L) {
            return false;
        }

        return millis < currentPracticeDayStartMillis();
    }

    private static long currentPracticeDayStartMillis() {
        Calendar boundary = Calendar.getInstance();

        if (boundary.get(Calendar.HOUR_OF_DAY) < 4) {
            boundary.add(Calendar.DAY_OF_YEAR, -1);
        }

        boundary.set(Calendar.HOUR_OF_DAY, 4);
        boundary.set(Calendar.MINUTE, 0);
        boundary.set(Calendar.SECOND, 0);
        boundary.set(Calendar.MILLISECOND, 0);

        return boundary.getTimeInMillis();
    }
}
