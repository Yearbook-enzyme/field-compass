package org.fieldcompass.app;

import android.app.AppOpsManager;
import android.app.Activity;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class UsageStatsReader {
    private UsageStatsReader() {}

    public static boolean hasPermission(Context context) {
        AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        if (appOps == null) {
            return false;
        }

        int mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.getPackageName()
        );

        return mode == AppOpsManager.MODE_ALLOWED;
    }

    public static void openUsageAccessSettings(Activity activity) {
        activity.startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
    }

    public static String sample(Context context) {
        if (!hasPermission(context)) {
            return "Usage access is not granted yet.";
        }

        UsageStatsManager manager = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
        if (manager == null) {
            return "UsageStatsManager unavailable.";
        }

        long end = System.currentTimeMillis();
        long start = end - 4L * 60L * 60L * 1000L;

        List<UsageStats> stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end);
        if (stats == null || stats.isEmpty()) {
            IntegrationStore.saveUsageSnapshot(context, 0, "");
            EventLog.append(context, "integration", "Sampled usage stats: empty");
            return "No usage stats returned.";
        }

        ArrayList<UsageStats> nonZero = new ArrayList<>();
        long totalMs = 0L;

        for (UsageStats item : stats) {
            long foreground = item.getTotalTimeInForeground();
            if (foreground > 0L) {
                nonZero.add(item);
                totalMs += foreground;
            }
        }

        Collections.sort(nonZero, new Comparator<UsageStats>() {
            @Override
            public int compare(UsageStats a, UsageStats b) {
                return Long.compare(b.getTotalTimeInForeground(), a.getTotalTimeInForeground());
            }
        });

        StringBuilder top = new StringBuilder();
        int limit = Math.min(5, nonZero.size());
        for (int i = 0; i < limit; i++) {
            UsageStats item = nonZero.get(i);
            if (top.length() > 0) {
                top.append(", ");
            }
            top.append(shortPackageName(item.getPackageName()))
                    .append(" ")
                    .append(Math.round(item.getTotalTimeInForeground() / 60000.0))
                    .append("m");
        }

        int totalMinutes = (int) Math.round(totalMs / 60000.0);
        IntegrationStore.saveUsageSnapshot(context, totalMinutes, top.toString());
        EventLog.append(context, "integration", String.format(Locale.US, "Sampled usage stats: %d minutes", totalMinutes));

        return "Usage snapshot saved.";
    }

    private static String shortPackageName(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return "unknown";
        }

        int last = packageName.lastIndexOf('.');
        if (last >= 0 && last < packageName.length() - 1) {
            return packageName.substring(last + 1);
        }

        return packageName;
    }
}
