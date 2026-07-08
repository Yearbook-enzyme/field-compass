package org.fieldcompass.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class LauncherActivity extends Activity {
    private static final int BG = 0xFF0B120F;
    private static final int PANEL = 0xFF18221E;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;

    private LinearLayout root;
    private ManualSignals signals;
    private DailyNoteStore.DailyNote note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(32), dp(20), dp(32));
        scroll.addView(root);

        setContentView(scroll);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);
        OperatingState state = StateEngine.evaluate(this, signals, note.cleanText(), DoorwayStore.selected(this));

        root.removeAllViews();

        root.addView(text("Field Compass", 32, TEXT, true));
        root.addView(text("Launcher mode prototype", 14, MUTED, false));

        LinearLayout box = box();
        box.addView(label("CURRENT OPERATING STATE"));
        box.addView(text(state.name, 27, TEXT, true));
        box.addView(spacer(8));
        box.addView(label("DOORWAY"));
        box.addView(text(state.doorway, 18, TEXT, false));
        box.addView(spacer(8));
        box.addView(label("WHY"));
        box.addView(text(state.ruleTitle + " — " + state.ruleReason, 14, MUTED, false));
        root.addView(box);

        root.addView(button("Open full Field Compass app", () -> {
            startActivity(new Intent(this, MainActivity.class));
        }));

        root.addView(buttonRow("Ate", () -> {
            CompassActions.toggleAte(this);
            toast("Ate toggled");
            render();
        }, "Moved", () -> {
            CompassActions.toggleMoved(this);
            toast("Moved toggled");
            render();
        }));

        root.addView(buttonRow("Doorway done", () -> {
            CompassActions.markDoorwayDone(this);
            toast("Doorway done");
            render();
        }, "Reduce input", () -> {
            DoorwayStore.select(this, "Reduce input and write one next physical action.");
            EventLog.append(this, "launcher", "Reduce input doorway selected");
            toast("Reduce input doorway selected");
            render();
        }));

        root.addView(buttonRow("Open Health Connect", () -> {
            HealthConnectBridge.openSettings(this);
        }, "Home settings", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        }));

        root.addView(button("Open app drawer fallback", () -> {
            try {
                Intent intent = new Intent(Settings.ACTION_SETTINGS);
                startActivity(intent);
            } catch (Exception e) {
                toast("No fallback settings activity found");
            }
        }));

        TextView footer = text("Prototype only: keep normal app available as the control surface.", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);
    }

    private LinearLayout box() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(PANEL);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(18), 0, dp(14));
        box.setLayoutParams(params);

        return box;
    }

    private TextView label(String value) {
        return text(value, 12, ACCENT, true);
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private TextView spacer(int heightDp) {
        TextView tv = new TextView(this);
        tv.setHeight(dp(heightDp));
        return tv;
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);
        button.setOnClickListener(view -> action.run());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(9), 0, 0);
        button.setLayoutParams(params);

        return button;
    }

    private LinearLayout buttonRow(String leftLabel, Runnable leftAction, String rightLabel, Runnable rightAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, dp(9), 0, 0);
        row.setLayoutParams(rowParams);

        row.addView(rowButton(leftLabel, leftAction, true));
        row.addView(rowButton(rightLabel, rightAction, false));
        return row;
    }

    private Button rowButton(String label, Runnable action, boolean left) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);
        button.setOnClickListener(view -> action.run());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (left) params.setMargins(0, 0, dp(5), 0);
        else params.setMargins(dp(5), 0, 0, 0);
        button.setLayoutParams(params);
        return button;
    }

    private void toast(String value) {
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
