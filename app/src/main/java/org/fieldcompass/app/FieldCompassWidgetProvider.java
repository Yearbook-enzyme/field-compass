package org.fieldcompass.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

public final class FieldCompassWidgetProvider extends AppWidgetProvider {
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
            views.setTextViewText(R.id.widget_confidence, "Confidence: " + state.confidence);
            views.setTextViewText(R.id.widget_doorway, "Doorway: " + state.doorway);
            views.setTextViewText(R.id.widget_updated, "Updated: " + SignalStore.formatLastUpdated(signals.lastUpdatedMillis));

            Intent openIntent = new Intent(context, MainActivity.class);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

            manager.updateAppWidget(id, views);
        }
    }
}
