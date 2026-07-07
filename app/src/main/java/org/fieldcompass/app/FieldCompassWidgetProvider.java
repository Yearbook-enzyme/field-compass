package org.fieldcompass.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public final class FieldCompassWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_TOGGLE_ATE = "org.fieldcompass.app.action.TOGGLE_ATE";
    public static final String ACTION_TOGGLE_MOVED = "org.fieldcompass.app.action.TOGGLE_MOVED";
    public static final String ACTION_DOORWAY_DONE = "org.fieldcompass.app.action.DOORWAY_DONE";

    private static final int REQ_OPEN = 1;
    private static final int REQ_ATE = 2;
    private static final int REQ_MOVED = 3;
    private static final int REQ_DONE = 4;

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (ACTION_TOGGLE_ATE.equals(action)) {
            CompassActions.toggleAte(context);
            updateAll(context);
            return;
        }

        if (ACTION_TOGGLE_MOVED.equals(action)) {
            CompassActions.toggleMoved(context);
            updateAll(context);
            return;
        }

        if (ACTION_DOORWAY_DONE.equals(action)) {
            CompassActions.markDoorwayDone(context);
            updateAll(context);
            return;
        }

        super.onReceive(context, intent);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        updateWidgets(context, manager, appWidgetIds);
    }

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        ComponentName component = new ComponentName(context, FieldCompassWidgetProvider.class);
        int[] ids = manager.getAppWidgetIds(component);

        if (ids != null && ids.length > 0) {
            updateWidgets(context, manager, ids);
        }
    }

    private static void updateWidgets(Context context, AppWidgetManager manager, int[] ids) {
        ManualSignals signals = SignalStore.load(context);
        OperatingState state = StateEngine.evaluate(signals);

        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.field_compass_widget);

            views.setTextViewText(R.id.widget_state, state.name);
            views.setTextViewText(R.id.widget_doorway, "Doorway: " + state.doorway);
            views.setTextViewText(R.id.widget_updated, "Updated: " + SignalStore.formatLastUpdated(signals.lastUpdatedMillis));
            views.setTextViewText(R.id.widget_ate, signals.ate ? "✓ Ate" : "Ate");
            views.setTextViewText(R.id.widget_moved, signals.moved ? "✓ Moved" : "Moved");
            views.setTextViewText(R.id.widget_done, signals.doorwayDone ? "✓ Done" : "Done");

            views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context));
            views.setOnClickPendingIntent(R.id.widget_ate, broadcastIntent(context, ACTION_TOGGLE_ATE, REQ_ATE));
            views.setOnClickPendingIntent(R.id.widget_moved, broadcastIntent(context, ACTION_TOGGLE_MOVED, REQ_MOVED));
            views.setOnClickPendingIntent(R.id.widget_done, broadcastIntent(context, ACTION_DOORWAY_DONE, REQ_DONE));

            manager.updateAppWidget(id, views);
        }
    }

    private static PendingIntent openAppIntent(Context context) {
        Intent openIntent = new Intent(context, MainActivity.class);
        return PendingIntent.getActivity(
                context,
                REQ_OPEN,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static PendingIntent broadcastIntent(Context context, String action, int requestCode) {
        Intent intent = new Intent(context, FieldCompassWidgetProvider.class);
        intent.setAction(action);

        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
