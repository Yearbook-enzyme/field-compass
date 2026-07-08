package org.fieldcompass.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

public final class HealthConnectBridge {
    private static final String HEALTH_CONNECT_SETTINGS_ACTION = "android.health.connect.action.HEALTH_CONNECT_SETTINGS";
    private static final String HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata";

    private HealthConnectBridge() {}

    public static void openSettings(Activity activity) {
        Intent settingsIntent = new Intent(HEALTH_CONNECT_SETTINGS_ACTION);
        if (tryStart(activity, settingsIntent, "Opened Health Connect settings")) {
            return;
        }

        Intent packageIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        packageIntent.setData(Uri.parse("package:" + HEALTH_CONNECT_PACKAGE));
        if (tryStart(activity, packageIntent, "Opened Health Connect app details")) {
            return;
        }

        Intent genericSettings = new Intent(Settings.ACTION_SETTINGS);
        if (tryStart(activity, genericSettings, "Opened Android settings; search for Health Connect")) {
            return;
        }

        Toast.makeText(activity, "Could not open Health Connect settings on this device.", Toast.LENGTH_LONG).show();
    }

    public static void readFoundation(Activity activity) {
        HealthConnectReadPlan.markReadAttempt(activity);
        Toast.makeText(activity, HealthConnectReadPlan.status(activity), Toast.LENGTH_LONG).show();
        openSettings(activity);
    }

    private static boolean tryStart(Activity activity, Intent intent, String note) {
        try {
            activity.startActivity(intent);
            HealthConnectStore.markOpened(activity, note);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
