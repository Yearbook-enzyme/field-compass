package org.fieldcompass.app;

import android.content.Context;

public final class CompassActions {
    private CompassActions() {}

    public static ManualSignals toggleAte(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.ate = !signals.ate;
        return save(context, signals, signals.ate ? "Checked: ate" : "Unchecked: ate");
    }

    public static ManualSignals toggleMoved(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.moved = !signals.moved;
        return save(context, signals, signals.moved ? "Checked: moved" : "Unchecked: moved");
    }

    public static ManualSignals toggleNeedsRest(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.needsRest = !signals.needsRest;
        return save(context, signals, signals.needsRest ? "Checked: needs rest" : "Unchecked: needs rest");
    }

    public static ManualSignals toggleScattered(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.scattered = !signals.scattered;
        return save(context, signals, signals.scattered ? "Checked: scattered" : "Unchecked: scattered");
    }

    public static ManualSignals toggleAvoiding(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.avoiding = !signals.avoiding;
        return save(context, signals, signals.avoiding ? "Checked: avoiding" : "Unchecked: avoiding");
    }

    public static ManualSignals toggleClear(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.clear = !signals.clear;
        return save(context, signals, signals.clear ? "Checked: clear" : "Unchecked: clear");
    }

    public static ManualSignals markDoorwayDone(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.doorwayDone = true;
        signals.doorwayDoneCount += 1;
        signals.scattered = false;
        signals.avoiding = false;
        return save(context, signals, "Doorway completed");
    }

    public static ManualSignals resetCheckIns(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.reset();
        return save(context, signals, "Reset check-ins");
    }

    public static void clearHistory(Context context) {
        EventLog.clear(context);
        FieldCompassWidgetProvider.updateAll(context);
    }

    private static ManualSignals save(Context context, ManualSignals signals, String eventLabel) {
        signals.touch();
        SignalStore.save(context, signals);
        EventLog.append(context, eventLabel);
        FieldCompassWidgetProvider.updateAll(context);
        return signals;
    }
}
