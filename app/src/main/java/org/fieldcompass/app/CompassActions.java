package org.fieldcompass.app;

import android.content.Context;

public final class CompassActions {
    public static final String ACTION_TOGGLE_ATE = "org.fieldcompass.app.action.TOGGLE_ATE";
    public static final String ACTION_TOGGLE_MOVED = "org.fieldcompass.app.action.TOGGLE_MOVED";
    public static final String ACTION_DOORWAY_DONE = "org.fieldcompass.app.action.DOORWAY_DONE";
    public static final String ACTION_RESET_CHECKINS = "org.fieldcompass.app.action.RESET_CHECKINS";

    private CompassActions() {}

    public static ManualSignals toggleAte(Context context) { ManualSignals s = SignalStore.load(context); s.ate = !s.ate; return save(context, s, "checkin", s.ate ? "Checked: ate" : "Unchecked: ate"); }
    public static ManualSignals toggleMoved(Context context) { ManualSignals s = SignalStore.load(context); s.moved = !s.moved; return save(context, s, "checkin", s.moved ? "Checked: moved" : "Unchecked: moved"); }
    public static ManualSignals toggleNeedsRest(Context context) { ManualSignals s = SignalStore.load(context); s.needsRest = !s.needsRest; return save(context, s, "checkin", s.needsRest ? "Checked: needs rest" : "Unchecked: needs rest"); }
    public static ManualSignals toggleScattered(Context context) { ManualSignals s = SignalStore.load(context); s.scattered = !s.scattered; return save(context, s, "checkin", s.scattered ? "Checked: scattered" : "Unchecked: scattered"); }
    public static ManualSignals toggleAvoiding(Context context) { ManualSignals s = SignalStore.load(context); s.avoiding = !s.avoiding; return save(context, s, "checkin", s.avoiding ? "Checked: avoiding" : "Unchecked: avoiding"); }
    public static ManualSignals toggleClear(Context context) { ManualSignals s = SignalStore.load(context); s.clear = !s.clear; return save(context, s, "checkin", s.clear ? "Checked: clear" : "Unchecked: clear"); }

    public static ManualSignals toggleHydrated(Context context) { ManualSignals s = SignalStore.load(context); s.hydrated = !s.hydrated; return save(context, s, "checkin", s.hydrated ? "Checked: hydrated" : "Unchecked: hydrated"); }
    public static ManualSignals toggleOutside(Context context) { ManualSignals s = SignalStore.load(context); s.outside = !s.outside; return save(context, s, "checkin", s.outside ? "Checked: outside" : "Unchecked: outside"); }
    public static ManualSignals toggleCleanSurface(Context context) { ManualSignals s = SignalStore.load(context); s.cleanSurface = !s.cleanSurface; return save(context, s, "checkin", s.cleanSurface ? "Checked: clean surface" : "Unchecked: clean surface"); }
    public static ManualSignals toggleSocialContact(Context context) { ManualSignals s = SignalStore.load(context); s.socialContact = !s.socialContact; return save(context, s, "checkin", s.socialContact ? "Checked: social contact" : "Unchecked: social contact"); }
    public static ManualSignals toggleTooMuchInput(Context context) { ManualSignals s = SignalStore.load(context); s.tooMuchInput = !s.tooMuchInput; return save(context, s, "checkin", s.tooMuchInput ? "Checked: too much input" : "Unchecked: too much input"); }
    public static ManualSignals toggleHungry(Context context) { ManualSignals s = SignalStore.load(context); s.hungry = !s.hungry; return save(context, s, "checkin", s.hungry ? "Checked: hungry" : "Unchecked: hungry"); }
    public static ManualSignals toggleOverstimulated(Context context) { ManualSignals s = SignalStore.load(context); s.overstimulated = !s.overstimulated; return save(context, s, "checkin", s.overstimulated ? "Checked: overstimulated" : "Unchecked: overstimulated"); }
    public static ManualSignals toggleUnderstimulated(Context context) { ManualSignals s = SignalStore.load(context); s.understimulated = !s.understimulated; return save(context, s, "checkin", s.understimulated ? "Checked: understimulated" : "Unchecked: understimulated"); }
    public static ManualSignals toggleVagueTask(Context context) { ManualSignals s = SignalStore.load(context); s.vagueTask = !s.vagueTask; return save(context, s, "checkin", s.vagueTask ? "Checked: task vague" : "Unchecked: task vague"); }
    public static ManualSignals toggleScaryTask(Context context) { ManualSignals s = SignalStore.load(context); s.scaryTask = !s.scaryTask; return save(context, s, "checkin", s.scaryTask ? "Checked: task scary" : "Unchecked: task scary"); }

    public static ManualSignals markDoorwayDone(Context context) {
        ManualSignals signals = SignalStore.load(context);
        long now = System.currentTimeMillis();

        signals.doorwayDone = true;
        signals.lastDoorwayDoneMillis = now;
        signals.doorwayDoneCount += 1;
        signals.scattered = false;
        signals.avoiding = false;
        signals.vagueTask = false;
        signals.scaryTask = false;

        String selected = DoorwayStore.selected(context);
        String label = selected.trim().isEmpty() ? "Doorway completed" : "Doorway completed: " + selected;
        return save(context, signals, "doorway", label);
    }

    public static ManualSignals resetCheckIns(Context context) {
        ManualSignals signals = SignalStore.load(context);
        signals.reset();
        return save(context, signals, "checkin", "Reset check-ins");
    }

    public static void clearHistory(Context context) {
        EventLog.clear(context);
        FieldCompassWidgetProvider.updateAll(context);
    }

    public static ManualSignals perform(Context context, String action) {
        if (ACTION_TOGGLE_ATE.equals(action)) return toggleAte(context);
        if (ACTION_TOGGLE_MOVED.equals(action)) return toggleMoved(context);
        if (ACTION_DOORWAY_DONE.equals(action)) return markDoorwayDone(context);
        if (ACTION_RESET_CHECKINS.equals(action)) return resetCheckIns(context);
        return SignalStore.load(context);
    }

    private static ManualSignals save(Context context, ManualSignals signals, String type, String eventLabel) {
        signals.touch();
        SignalStore.save(context, signals);
        EventLog.append(context, type, eventLabel);
        FieldCompassWidgetProvider.updateAll(context);
        return signals;
    }
}
