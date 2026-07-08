package org.fieldcompass.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.OutcomeReceiver;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executor;

public final class PlatformHealthConnectReader {
    public interface Callback {
        void onMessage(String message);
    }

    private static final int SLEEP_WINDOW_HOURS = 36;

    private PlatformHealthConnectReader() {}

    public static void readRecent(Activity activity, Callback callback) {
        Context context = activity.getApplicationContext();

        if (Build.VERSION.SDK_INT < 34) {
            String message = "Health Connect framework reads require Android 14+. Open Health Connect settings/app instead.";
            HealthSnapshotStore.saveAvailability(context, false, message);
            notifyCallback(callback, message);
            return;
        }

        Object manager = manager(context);
        if (manager == null) {
            String message = "Health Connect framework manager is unavailable on this device.";
            HealthSnapshotStore.saveAvailability(context, false, message);
            notifyCallback(callback, message);
            return;
        }

        if (!hasPermission(context, "android.permission.health.READ_STEPS")
                || !hasPermission(context, "android.permission.health.READ_SLEEP")) {
            String message = "Grant Health Connect read permissions for Steps and Sleep, then tap Open Health again.";
            HealthSnapshotStore.savePermissionState(context, false, message);
            notifyCallback(callback, message);
            HealthConnectBridge.openPermissions(activity);
            return;
        }

        HealthConnectStore.setFoundationEnabled(context, true);
        HealthSnapshotStore.saveAvailability(context, true, "Health Connect read started.");
        readSteps24h(activity, manager, callback);
        readSleep(activity, manager, callback);
    }

    private static void readSteps24h(Activity activity, Object manager, Callback callback) {
        try {
            Class<?> timeBuilderClass = Class.forName("android.health.connect.TimeInstantRangeFilter$Builder");
            Object timeBuilder = timeBuilderClass.getConstructor().newInstance();
            Instant end = Instant.now();
            Instant start = end.minus(Duration.ofHours(24));
            timeBuilderClass.getMethod("setStartTime", Instant.class).invoke(timeBuilder, start);
            timeBuilderClass.getMethod("setEndTime", Instant.class).invoke(timeBuilder, end);
            Object timeFilter = timeBuilderClass.getMethod("build").invoke(timeBuilder);

            Class<?> stepsClass = Class.forName("android.health.connect.datatypes.StepsRecord");
            Field stepsTotalField = stepsClass.getField("STEPS_COUNT_TOTAL");
            Object aggregationType = stepsTotalField.get(null);

            Class<?> aggregateBuilderClass = Class.forName("android.health.connect.AggregateRecordsRequest$Builder");
            Constructor<?> constructor = aggregateBuilderClass.getConstructors()[0];
            Object aggregateBuilder = constructor.newInstance(timeFilter);
            aggregateBuilderClass.getMethod("addAggregationType", Class.forName("android.health.connect.datatypes.AggregationType"))
                    .invoke(aggregateBuilder, aggregationType);
            Object request = aggregateBuilderClass.getMethod("build").invoke(aggregateBuilder);

            Class<?> managerClass = Class.forName("android.health.connect.HealthConnectManager");
            Class<?> requestClass = Class.forName("android.health.connect.AggregateRecordsRequest");

            managerClass.getMethod("aggregate", requestClass, Executor.class, OutcomeReceiver.class)
                    .invoke(manager, request, activity.getMainExecutor(), new OutcomeReceiver<Object, Exception>() {
                        @Override
                        public void onResult(Object response) {
                            try {
                                Method get = response.getClass().getMethod("get", Class.forName("android.health.connect.datatypes.AggregationType"));
                                Object value = get.invoke(response, aggregationType);
                                long steps = value instanceof Number ? ((Number) value).longValue() : 0L;
                                HealthSnapshotStore.saveSteps24h(activity, steps);
                                notifyCallback(callback, "Health Connect steps snapshot saved: " + steps + " steps in 24h.");
                                FieldCompassWidgetProvider.updateAll(activity);
                            } catch (Exception e) {
                                String message = "Steps read result failed: " + e.getMessage();
                                HealthSnapshotStore.saveStatus(activity, message);
                                notifyCallback(callback, message);
                            }
                        }

                        @Override
                        public void onError(Exception error) {
                            String message = "Steps read failed: " + error.getMessage();
                            HealthSnapshotStore.saveStatus(activity, message);
                            notifyCallback(callback, message);
                            if (error instanceof SecurityException) {
                                HealthConnectBridge.openPermissions(activity);
                            }
                        }
                    });

        } catch (Exception e) {
            String message = "Steps read could not start: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            HealthSnapshotStore.saveStatus(activity, message);
            notifyCallback(callback, message);
        }
    }

    private static void readSleep(Activity activity, Object manager, Callback callback) {
        try {
            Class<?> timeBuilderClass = Class.forName("android.health.connect.TimeInstantRangeFilter$Builder");
            Object timeBuilder = timeBuilderClass.getConstructor().newInstance();
            Instant end = Instant.now();
            Instant start = end.minus(Duration.ofHours(SLEEP_WINDOW_HOURS));
            timeBuilderClass.getMethod("setStartTime", Instant.class).invoke(timeBuilder, start);
            timeBuilderClass.getMethod("setEndTime", Instant.class).invoke(timeBuilder, end);
            Object timeFilter = timeBuilderClass.getMethod("build").invoke(timeBuilder);

            Class<?> sleepClass = Class.forName("android.health.connect.datatypes.SleepSessionRecord");
            Class<?> readBuilderClass = Class.forName("android.health.connect.ReadRecordsRequestUsingFilters$Builder");
            Object readBuilder = readBuilderClass.getConstructor(Class.class).newInstance(sleepClass);
            readBuilderClass.getMethod("setTimeRangeFilter", Class.forName("android.health.connect.TimeRangeFilter")).invoke(readBuilder, timeFilter);
            readBuilderClass.getMethod("setPageSize", int.class).invoke(readBuilder, 100);
            Object request = readBuilderClass.getMethod("build").invoke(readBuilder);

            Class<?> managerClass = Class.forName("android.health.connect.HealthConnectManager");
            Class<?> requestClass = Class.forName("android.health.connect.ReadRecordsRequest");

            managerClass.getMethod("readRecords", requestClass, Executor.class, OutcomeReceiver.class)
                    .invoke(manager, request, activity.getMainExecutor(), new OutcomeReceiver<Object, Exception>() {
                        @Override
                        public void onResult(Object response) {
                            try {
                                Method getRecords = response.getClass().getMethod("getRecords");
                                Object rawRecords = getRecords.invoke(response);

                                long totalMinutes = 0L;
                                int count = 0;

                                if (rawRecords instanceof List) {
                                    for (Object record : (List<?>) rawRecords) {
                                        Instant start = (Instant) record.getClass().getMethod("getStartTime").invoke(record);
                                        Instant end = (Instant) record.getClass().getMethod("getEndTime").invoke(record);
                                        if (start != null && end != null && end.isAfter(start)) {
                                            totalMinutes += Duration.between(start, end).toMinutes();
                                            count++;
                                        }
                                    }
                                }

                                HealthSnapshotStore.saveSleep(activity, totalMinutes, count, SLEEP_WINDOW_HOURS);
                                notifyCallback(callback, "Health Connect sleep snapshot saved: " + totalMinutes + "m across " + count + " session(s).");
                                FieldCompassWidgetProvider.updateAll(activity);
                            } catch (Exception e) {
                                String message = "Sleep read result failed: " + e.getMessage();
                                HealthSnapshotStore.saveStatus(activity, message);
                                notifyCallback(callback, message);
                            }
                        }

                        @Override
                        public void onError(Exception error) {
                            String message = "Sleep read failed: " + error.getMessage();
                            HealthSnapshotStore.saveStatus(activity, message);
                            notifyCallback(callback, message);
                            if (error instanceof SecurityException) {
                                HealthConnectBridge.openPermissions(activity);
                            }
                        }
                    });

        } catch (Exception e) {
            String message = "Sleep read could not start: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            HealthSnapshotStore.saveStatus(activity, message);
            notifyCallback(callback, message);
        }
    }

    private static Object manager(Context context) {
        try {
            Class<?> managerClass = Class.forName("android.health.connect.HealthConnectManager");
            return context.getSystemService((Class<?>) managerClass);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean hasPermission(Context context, String permission) {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private static void notify(Callback callback, String message) {
        if (callback != null) {
            callback.onMessage(message);
        }
    }

    private static void notifyCallback(final Callback callback, final String message) {
        if (callback == null) {
            return;
        }

        try {
            java.lang.reflect.Method[] methods = callback.getClass().getMethods();
            for (java.lang.reflect.Method method : methods) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1 && String.class.equals(parameterTypes[0])) {
                    method.invoke(callback, message);
                    return;
                }
            }
        } catch (Exception ignored) {
            // Callback delivery is best-effort; the snapshot has already been stored/logged.
        }
    }
}
