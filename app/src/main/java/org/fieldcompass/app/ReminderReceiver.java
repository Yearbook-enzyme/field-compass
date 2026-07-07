package org.fieldcompass.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class ReminderReceiver extends BroadcastReceiver {
    public static final String ACTION_REMINDER = "org.fieldcompass.app.action.REMINDER";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? "" : intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            if (ReminderStore.isEnabled(context)) {
                ReminderScheduler.schedule(context);
            }
            return;
        }

        if (ACTION_REMINDER.equals(action)) {
            NotificationHelper.showReminderIfUseful(context, false);
        }
    }
}
