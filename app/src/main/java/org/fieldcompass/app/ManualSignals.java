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

    public void reset() {
        ate = false;
        moved = false;
        needsRest = false;
        scattered = false;
        avoiding = false;
        clear = false;
    }

    public boolean hasAnySignal() {
        return ate || moved || needsRest || scattered || avoiding || clear;
    }

    public List<String> activeLabels() {
        ArrayList<String> labels = new ArrayList<>();

        if (ate) labels.add("Ate");
        if (moved) labels.add("Moved");
        if (needsRest) labels.add("Needs rest");
        if (scattered) labels.add("Scattered");
        if (avoiding) labels.add("Avoiding");
        if (clear) labels.add("Clear");

        if (labels.isEmpty()) {
            labels.add("No manual check-ins yet");
        }

        return labels;
    }
}
