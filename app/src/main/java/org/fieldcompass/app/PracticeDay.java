package org.fieldcompass.app;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class PracticeDay {
    private PracticeDay() {}

    public static boolean isBeforeCurrentPracticeDay(Context context, long millis) {
        if (millis <= 0L) {
            return false;
        }

        return millis < currentPracticeDayStartMillis(context);
    }

    public static boolean isBeforeCurrentPracticeDay(long millis) {
        if (millis <= 0L) {
            return false;
        }

        return millis < currentPracticeDayStartMillis(4);
    }

    public static long currentPracticeDayStartMillis(Context context) {
        return currentPracticeDayStartMillis(SettingsStore.practiceDayStartHour(context));
    }

    public static long currentPracticeDayStartMillis() {
        return currentPracticeDayStartMillis(4);
    }

    private static long currentPracticeDayStartMillis(int startHour) {
        Calendar boundary = Calendar.getInstance();

        if (boundary.get(Calendar.HOUR_OF_DAY) < startHour) {
            boundary.add(Calendar.DAY_OF_YEAR, -1);
        }

        boundary.set(Calendar.HOUR_OF_DAY, startHour);
        boundary.set(Calendar.MINUTE, 0);
        boundary.set(Calendar.SECOND, 0);
        boundary.set(Calendar.MILLISECOND, 0);

        return boundary.getTimeInMillis();
    }

    public static String currentPracticeDayLabel(Context context) {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        return fmt.format(new Date(currentPracticeDayStartMillis(context)));
    }

    public static String currentPracticeDayLabel() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        return fmt.format(new Date(currentPracticeDayStartMillis()));
    }
}
