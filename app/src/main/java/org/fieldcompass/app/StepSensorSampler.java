package org.fieldcompass.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

public final class StepSensorSampler {
    public interface Callback {
        void onDone(String message);
    }

    public static final int REQUEST_ACTIVITY_RECOGNITION = 9101;

    private StepSensorSampler() {}

    public static boolean hasPermission(Context context) {
        if (Build.VERSION.SDK_INT < 29) {
            return true;
        }

        return context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
    }

    public static void requestPermissionIfNeeded(Activity activity) {
        if (Build.VERSION.SDK_INT >= 29 && !hasPermission(activity)) {
            activity.requestPermissions(new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, REQUEST_ACTIVITY_RECOGNITION);
        }
    }

    public static void sample(Activity activity, Callback callback) {
        if (!hasPermission(activity)) {
            requestPermissionIfNeeded(activity);
            callback.onDone("Activity recognition permission requested. Try sampling steps again after approving it.");
            return;
        }

        SensorManager sensorManager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) {
            IntegrationStore.saveStepUnavailable(activity);
            callback.onDone("Sensor manager unavailable.");
            return;
        }

        Sensor stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        if (stepCounter == null) {
            IntegrationStore.saveStepUnavailable(activity);
            callback.onDone("Step counter sensor unavailable.");
            return;
        }

        final boolean[] received = new boolean[]{false};

        SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (received[0]) {
                    return;
                }

                received[0] = true;
                long raw = Math.round(event.values[0]);
                IntegrationStore.saveStepSnapshot(activity, raw, true);
                EventLog.append(activity, "integration", "Sampled step counter");
                sensorManager.unregisterListener(this);
                callback.onDone("Step sample saved.");
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
                // Not needed for the current lightweight snapshot.
            }
        };

        boolean registered = sensorManager.registerListener(listener, stepCounter, SensorManager.SENSOR_DELAY_NORMAL);
        if (!registered) {
            IntegrationStore.saveStepUnavailable(activity);
            callback.onDone("Could not register step counter listener.");
            return;
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!received[0]) {
                sensorManager.unregisterListener(listener);
                callback.onDone("Still waiting for a step sensor event. Walk a few steps and sample again.");
            }
        }, 12000L);
    }
}
