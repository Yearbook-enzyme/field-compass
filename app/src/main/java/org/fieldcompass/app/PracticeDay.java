package org.fieldcompass.app;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class PracticeDay {
    private PracticeDay() {}

    public static boolean isBeforeCurrentPracticeDay(long millis) {
        if (millis <= 0L) {
            return false;
        }

        return millis < currentPracticeDayStartMillis();
    }

    public static long currentPracticeDayStartMillis() {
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

    public static String currentPracticeDayLabel() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        return fmt.format(new Date(currentPracticeDayStartMillis()));
    }
}
