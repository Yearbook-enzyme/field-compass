package org.fieldcompass.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public final class ShortcutActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String action = getIntent() == null ? null : getIntent().getAction();
        ManualSignals signals = CompassActions.perform(this, action);

        Toast.makeText(this, toastText(action, signals), Toast.LENGTH_SHORT).show();

        Intent openCompass = new Intent(this, MainActivity.class);
        openCompass.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(openCompass);

        finish();
    }

    private static String toastText(String action, ManualSignals signals) {
        if (CompassActions.ACTION_TOGGLE_ATE.equals(action)) {
            return signals.ate ? "Checked in: ate" : "Unchecked: ate";
        }

        if (CompassActions.ACTION_TOGGLE_MOVED.equals(action)) {
            return signals.moved ? "Checked in: moved" : "Unchecked: moved";
        }

        if (CompassActions.ACTION_DOORWAY_DONE.equals(action)) {
            return "Doorway marked done";
        }

        if (CompassActions.ACTION_RESET_CHECKINS.equals(action)) {
            return "Check-ins reset";
        }

        return "Field Compass opened";
    }
}
