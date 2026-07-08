package org.fieldcompass.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public final class NotificationHelper {
    private static final String CHANNEL_ID = "field_compass_reminders";
    private static final String CHANNEL_NAME = "Field Compass reminders";
    public static final int NOTIFICATION_ID = 7001;

    private NotificationHelper() {}

    public static void showReminderIfUseful(Context context, boolean force) {
        if (!force && !ReminderStore.isEnabled(context)) {
            return;
        }

        ManualSignals signals = SignalStore.load(context);
        if (!force && ReminderStore.isQuietAfterDoorway(context, signals)) {
            return;
        }

        DailyNoteStore.DailyNote note = DailyNoteStore.load(context);
        OperatingState state = StateEngine.evaluate(context, signals, note.cleanText(), DoorwayStore.selected(context));

        show(context, state, note);
    }

    private static void show(Context context, OperatingState state, DailyNoteStore.DailyNote note) {
        if (!canPostNotifications(context)) {
            return;
        }

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }

        createChannel(manager);

        String title = "Field Compass: " + state.name;
        String text = note.hasText()
                ? shorten("Note: " + note.cleanText(), 120)
                : shorten("Doorway: " + state.doorway, 120);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        builder.setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text + "\n\n" + state.doorway))
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true)
                .addAction(android.R.drawable.ic_menu_upload, "Ate", actionIntent(context, CompassActions.ACTION_TOGGLE_ATE, 8101))
                .addAction(android.R.drawable.ic_menu_directions, "Moved", actionIntent(context, CompassActions.ACTION_TOGGLE_MOVED, 8102))
                .addAction(android.R.drawable.ic_menu_agenda, "Done", actionIntent(context, CompassActions.ACTION_DOORWAY_DONE, 8103))
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Reduce input", actionIntent(context, ReminderActionReceiver.ACTION_REDUCE_INPUT, 8104));

        manager.notify(NOTIFICATION_ID, builder.build());
        ReminderStore.markSent(context);
        EventLog.append(context, "reminder", "Sent gentle reminder");
        FieldCompassWidgetProvider.updateAll(context);
    }

    private static void createChannel(NotificationManager manager) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Gentle local reminders to return to the current doorway.");
            manager.createNotificationChannel(channel);
        }
    }

    private static PendingIntent openAppIntent(Context context) {
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        return PendingIntent.getActivity(
                context,
                8001,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static PendingIntent actionIntent(Context context, String action, int requestCode) {
        Intent intent = new Intent(context, ReminderActionReceiver.class);
        intent.setAction(action);

        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static boolean canPostNotifications(Context context) {
        if (Build.VERSION.SDK_INT < 33) {
            return true;
        }

        return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    private static String shorten(String value, int maxChars) {
        if (value == null) {
            return "";
        }

        String clean = value.replace("\n", " ").trim();
        if (clean.length() <= maxChars) {
            return clean;
        }

        return clean.substring(0, Math.max(0, maxChars - 1)) + "…";
    }
}
