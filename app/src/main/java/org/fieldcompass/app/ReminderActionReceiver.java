package org.fieldcompass.app;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class ReminderActionReceiver extends BroadcastReceiver {
    public static final String ACTION_REDUCE_INPUT = "org.fieldcompass.app.action.REDUCE_INPUT";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }

        String action = intent.getAction();

        if (ACTION_REDUCE_INPUT.equals(action)) {
            DoorwayStore.select(context, "Reduce input and write one next physical action.");
            EventLog.append(context, "notification_action", "Reduce input");
        } else {
            CompassActions.perform(context, action);
            EventLog.append(context, "notification_action", action);
        }

        FieldCompassWidgetProvider.updateAll(context);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(NotificationHelper.NOTIFICATION_ID);
        }
    }
}
