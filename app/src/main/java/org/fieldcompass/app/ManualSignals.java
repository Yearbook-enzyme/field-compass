package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.List;

public final class ManualSignals {
    public boolean ate;
    public boolean moved;
    public boolean needsRest;
    public boolean scattered;
    public boolean avoiding;
    public boolean clear;
    public boolean doorwayDone;

    public boolean hydrated;
    public boolean outside;
    public boolean cleanSurface;
    public boolean socialContact;
    public boolean tooMuchInput;
    public boolean hungry;
    public boolean overstimulated;
    public boolean understimulated;
    public boolean vagueTask;
    public boolean scaryTask;

    public long lastUpdatedMillis;
    public long lastDoorwayDoneMillis;
    public int doorwayDoneCount;

    public void touch() {
        lastUpdatedMillis = System.currentTimeMillis();
    }

    public void reset() {
        ate = false;
        moved = false;
        needsRest = false;
        scattered = false;
        avoiding = false;
        clear = false;
        doorwayDone = false;

        hydrated = false;
        outside = false;
        cleanSurface = false;
        socialContact = false;
        tooMuchInput = false;
        hungry = false;
        overstimulated = false;
        understimulated = false;
        vagueTask = false;
        scaryTask = false;

        doorwayDoneCount = 0;
        lastDoorwayDoneMillis = 0L;
        touch();
    }

    public boolean hasAnySignal() {
        return ate || moved || needsRest || scattered || avoiding || clear || doorwayDone || doorwayDoneCount > 0
                || hydrated || outside || cleanSurface || socialContact || tooMuchInput || hungry
                || overstimulated || understimulated || vagueTask || scaryTask;
    }

    public List<String> activeLabels() {
        ArrayList<String> labels = new ArrayList<>();

        if (ate) labels.add("Ate");
        if (moved) labels.add("Moved");
        if (hydrated) labels.add("Hydrated");
        if (outside) labels.add("Outside");
        if (cleanSurface) labels.add("Clean surface");
        if (socialContact) labels.add("Social contact");
        if (needsRest) labels.add("Needs rest");
        if (scattered) labels.add("Scattered");
        if (avoiding) labels.add("Avoiding");
        if (tooMuchInput) labels.add("Too much input");
        if (hungry) labels.add("Hungry");
        if (overstimulated) labels.add("Overstimulated");
        if (understimulated) labels.add("Understimulated");
        if (vagueTask) labels.add("Task is vague");
        if (scaryTask) labels.add("Task is scary");
        if (clear) labels.add("Clear");
        if (doorwayDone) labels.add("Doorway done");
        if (doorwayDoneCount > 0) labels.add("Doorways completed: " + doorwayDoneCount);

        if (labels.isEmpty()) {
            labels.add("No manual check-ins yet");
        }

        return labels;
    }

    public String compactSummary() {
        if (!hasAnySignal()) {
            return "No check-ins";
        }

        ArrayList<String> parts = new ArrayList<>();

        if (ate) parts.add("fuel");
        if (hydrated) parts.add("hydrated");
        if (moved) parts.add("movement");
        if (outside) parts.add("outside");
        if (cleanSurface) parts.add("clean surface");
        if (socialContact) parts.add("contact");
        if (needsRest) parts.add("rest");
        if (hungry) parts.add("hungry");
        if (scattered) parts.add("scatter");
        if (avoiding) parts.add("avoidance");
        if (tooMuchInput) parts.add("input saturated");
        if (overstimulated) parts.add("overstimulated");
        if (understimulated) parts.add("understimulated");
        if (vagueTask) parts.add("vague task");
        if (scaryTask) parts.add("scary task");
        if (clear) parts.add("clarity");
        if (doorwayDone) parts.add("doorway");

        return String.join(" · ", parts);
    }
}
