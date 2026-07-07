package org.fieldcompass.app;

import java.util.List;

public final class OperatingState {
    public final String name;
    public final String confidence;
    public final List<String> evidence;
    public final List<String> missingData;
    public final String doorway;

    public OperatingState(
            String name,
            String confidence,
            List<String> evidence,
            List<String> missingData,
            String doorway
    ) {
        this.name = name;
        this.confidence = confidence;
        this.evidence = evidence;
        this.missingData = missingData;
        this.doorway = doorway;
    }
}
