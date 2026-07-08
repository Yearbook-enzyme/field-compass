package org.fieldcompass.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public final class ReminderScheduler {
    private static final int REQUEST_REMINDER = 5001;

    private ReminderScheduler() {}

    public static void enable(Context context) {
        ReminderStore.setEnabled(context, true);
        schedule(context);
        EventLog.append(context, "reminder", "Enabled gentle reminders");
    }

    public static void disable(Context context) {
        ReminderStore.setEnabled(context, false);
        cancel(context);
        EventLog.append(context, "reminder", "Disabled gentle reminders");
    }

    public static void schedule(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        long firstAt = System.currentTimeMillis() + ReminderStore.FIRST_DELAY_MILLIS;

        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                firstAt,
                ReminderStore.intervalMillis(context),
                reminderIntent(context)
        );
    }

    public static void cancel(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(reminderIntent(context));
        }
    }

    private static PendingIntent reminderIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ReminderReceiver.ACTION_REMINDER);

        return PendingIntent.getBroadcast(
                context,
                REQUEST_REMINDER,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
