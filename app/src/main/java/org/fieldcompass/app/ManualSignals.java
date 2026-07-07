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
        doorwayDoneCount = 0;
        lastDoorwayDoneMillis = 0L;
        touch();
    }

    public boolean hasAnySignal() {
        return ate || moved || needsRest || scattered || avoiding || clear || doorwayDone || doorwayDoneCount > 0;
    }

    public List<String> activeLabels() {
        ArrayList<String> labels = new ArrayList<>();

        if (ate) labels.add("Ate");
        if (moved) labels.add("Moved");
        if (needsRest) labels.add("Needs rest");
        if (scattered) labels.add("Scattered");
        if (avoiding) labels.add("Avoiding");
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
        if (moved) parts.add("movement");
        if (needsRest) parts.add("rest");
        if (scattered) parts.add("scatter");
        if (avoiding) parts.add("avoidance");
        if (clear) parts.add("clarity");
        if (doorwayDone) parts.add("doorway");

        return String.join(" · ", parts);
    }
}
