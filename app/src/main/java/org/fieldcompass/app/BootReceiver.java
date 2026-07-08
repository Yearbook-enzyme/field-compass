package org.fieldcompass.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }

        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            if (ReminderStore.isEnabled(context)) {
                ReminderScheduler.schedule(context);
            }

            AmbientRefreshCoordinator.refreshFromContext(context, "system_" + action);
            FieldCompassWidgetProvider.updateAll(context);
            EventLog.append(context, "system", "Restored background surfaces after " + action);
        }
    }
}
