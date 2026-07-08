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

    public static void readNow(Activity activity) {
        PlatformHealthConnectReader.readRecent(activity, message ->
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        );
    }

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

    public static void openPermissions(Activity activity) {
        try {
            Class<?> managerClass = Class.forName("android.health.connect.HealthConnectManager");
            String action = (String) managerClass.getField("ACTION_MANAGE_HEALTH_PERMISSIONS").get(null);
            Intent intent = new Intent(action);
            intent.putExtra(Intent.EXTRA_PACKAGE_NAME, activity.getPackageName());
            activity.startActivity(intent);
            HealthConnectStore.markOpened(activity, "Opened Health Connect permission management.");
            return;
        } catch (Exception ignored) {
            // Fall through.
        }

        openSettings(activity);
    }

    public static void readFoundation(Activity activity) {
        readNow(activity);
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
