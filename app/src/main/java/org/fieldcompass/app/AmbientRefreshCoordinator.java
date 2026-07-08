package org.fieldcompass.app;

import android.app.Activity;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

public final class AmbientRefreshCoordinator {
    private static final long AMBIENT_MIN_INTERVAL_MS = 15L * 60L * 1000L;
    private static final long USAGE_MIN_INTERVAL_MS = 30L * 60L * 1000L;
    private static final long STEP_MIN_INTERVAL_MS = 30L * 60L * 1000L;
    private static final long HEALTH_MIN_INTERVAL_MS = 2L * 60L * 60L * 1000L;

    private AmbientRefreshCoordinator() {}

    public static String refreshFromActivity(Activity activity, String reason) {
        return refresh(activity, activity, reason, false);
    }

    public static String refreshInteractive(Activity activity, String reason) {
        return refresh(activity, activity, reason, true);
    }

    public static String refreshFromService(Context context, String reason) {
        return refresh(context, null, reason, false);
    }

    public static String refreshFromContext(Context context, String reason) {
        return refresh(context, null, reason, false);
    }

    private static String refresh(Context context, Activity activity, String reason, boolean allowInteractiveHealth) {
        if (context == null) {
            return "Ambient refresh skipped: no context.";
        }

        Context app = context.getApplicationContext();
        String cleanReason = clean(reason, "unspecified");

        if (!allowInteractiveHealth && !AmbientRefreshStore.due(app, AMBIENT_MIN_INTERVAL_MS)) {
            return "Ambient refresh skipped: recent enough.";
        }

        List<String> parts = new ArrayList<>();

        if (AmbientRefreshStore.usageDue(app, USAGE_MIN_INTERVAL_MS)) {
            if (UsageStatsReader.hasPermission(app)) {
                String result = UsageStatsReader.sample(app);
                AmbientRefreshStore.markUsage(app);
                parts.add("usage: " + result);
            } else {
                parts.add("usage: access missing");
            }
        } else {
            parts.add("usage: fresh enough");
        }

        if (AmbientRefreshStore.stepDue(app, STEP_MIN_INTERVAL_MS)) {
            if (StepSensorSampler.hasPermission(app)) {
                AmbientRefreshStore.markStep(app);
                StepSensorSampler.samplePassive(app, message ->
                        EventLog.append(app, "ambient_refresh", "Step refresh: " + message)
                );
                parts.add("steps: requested");
            } else {
                parts.add("steps: permission missing");
            }
        } else {
            parts.add("steps: fresh enough");
        }

        if (allowInteractiveHealth && activity != null && HealthConnectStore.foundationEnabled(app) && AmbientRefreshStore.healthDue(app, HEALTH_MIN_INTERVAL_MS)) {
            AmbientRefreshStore.markHealth(app);
            HealthConnectBridge.readNow(activity);
            parts.add("health: requested");
        } else if (allowInteractiveHealth && !HealthConnectStore.foundationEnabled(app)) {
            parts.add("health: foundation disabled");
        } else {
            parts.add("health: skipped");
        }

        String summary = join(parts);
        AmbientRefreshStore.markRefresh(app, cleanReason, summary);
        EventLog.append(app, "ambient_refresh", cleanReason + " — " + summary);
        FieldCompassWidgetProvider.updateAll(app);

        return summary;
    }

    private static String join(List<String> parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.trim().isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append("\n");
            }
            out.append(part.trim());
        }
        return out.length() == 0 ? "No refresh work performed." : out.toString();
    }

    private static String clean(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
