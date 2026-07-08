package org.fieldcompass.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DailyNoteStore {
    private static final String PREFS = "field_compass_daily_note";
    private static final String NOTE = "note";
    private static final String LAST_UPDATED = "last_updated";

    public static final class DailyNote {
        public final String text;
        public final long lastUpdatedMillis;

        public DailyNote(String text, long lastUpdatedMillis) {
            this.text = text == null ? "" : text;
            this.lastUpdatedMillis = lastUpdatedMillis;
        }

        public boolean hasText() {
            return !text.trim().isEmpty();
        }

        public String cleanText() {
            return text.trim();
        }
    }

    private DailyNoteStore() {}

    public static DailyNote load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String note = prefs.getString(NOTE, "");
        long updated = prefs.getLong(LAST_UPDATED, 0L);

        if (SettingsStore.rolloverDailyNote(context)
                && updated > 0L
                && PracticeDay.isBeforeCurrentPracticeDay(context, updated)) {
            clear(context);
            EventLog.append(context, "rollover", "Rolled over daily note");
            return new DailyNote("", 0L);
        }

        return new DailyNote(note, updated);
    }

    public static DailyNote save(Context context, String noteText) {
        String clean = noteText == null ? "" : noteText.trim();
        long now = System.currentTimeMillis();

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(NOTE, clean)
                .putLong(LAST_UPDATED, now)
                .apply();

        EventLog.append(context, "note", clean.isEmpty() ? "Cleared daily note" : "Saved daily note");
        FieldCompassWidgetProvider.updateAll(context);

        return new DailyNote(clean, now);
    }

    public static DailyNote clear(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(NOTE)
                .remove(LAST_UPDATED)
                .apply();

        FieldCompassWidgetProvider.updateAll(context);
        return new DailyNote("", 0L);
    }

    public static String formatLastUpdated(long millis) {
        if (millis <= 0L) {
            return "Never";
        }

        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault());
        return fmt.format(new Date(millis));
    }
}
