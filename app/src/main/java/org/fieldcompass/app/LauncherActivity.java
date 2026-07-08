package org.fieldcompass.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public final class LauncherActivity extends Activity {
    private static final int BG = 0xFF0B120F;
    private static final int PANEL = 0xFF18221E;
    private static final int PANEL_SOFT = 0xFF14201A;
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
        AmbientRefreshCoordinator.refreshFromActivity(this, "launcher_create");
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AmbientRefreshCoordinator.refreshFromActivity(this, "launcher_resume");
        render();
    }

    private void render() {
        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);
        StateContext stateContext = new StateContext(this, signals, note.cleanText(), DoorwayStore.selected(this));
        OperatingState state = StateEngine.evaluate(stateContext);

        root.removeAllViews();

        root.addView(text("Field Compass", 32, TEXT, true));
        root.addView(text("Launcher layer prototype", 14, MUTED, false));

        LinearLayout stateBox = box(PANEL);
        stateBox.addView(label("CURRENT OPERATING STATE"));
        stateBox.addView(text(state.name, 27, TEXT, true));
        stateBox.addView(text("Confidence: " + state.confidence, 13, MUTED, false));
        stateBox.addView(spacer(8));
        stateBox.addView(label("DOORWAY"));
        stateBox.addView(text(state.doorway, 18, TEXT, false));
        stateBox.addView(spacer(8));
        stateBox.addView(label("WHY"));
        stateBox.addView(text(state.ruleTitle + " — " + state.ruleReason, 14, MUTED, false));
        root.addView(stateBox);

        LinearLayout evidenceBox = box(PANEL_SOFT);
        evidenceBox.addView(label("LOCAL EVIDENCE"));
        evidenceBox.addView(text("Passive signals", 14, TEXT, true));
        evidenceBox.addView(text(IntegrationStore.stepSummary(this) + "\n" + IntegrationStore.usageSummary(this) + "\n" + HealthConnectStore.summary(this), 13, MUTED, false));
        evidenceBox.addView(spacer(8));
        evidenceBox.addView(text("Why this state?", 14, TEXT, true));
        evidenceBox.addView(listOnly(state.evidence, 5));
        evidenceBox.addView(spacer(8));
        evidenceBox.addView(text("Missing data", 14, TEXT, true));
        evidenceBox.addView(listOnly(state.missingData, 4));
        evidenceBox.addView(spacer(8));
        evidenceBox.addView(label("SIGNAL FRESHNESS"));
        evidenceBox.addView(listOnly(stateContext.signalFreshness(), 6));
        root.addView(evidenceBox);

        LinearLayout refreshBox = box(PANEL);
        refreshBox.addView(label("AMBIENT REFRESH"));
        refreshBox.addView(text(AmbientRefreshStore.summary(this), 13, MUTED, false));
        refreshBox.addView(button("Refresh ambient signals", () -> {
            String result = AmbientRefreshCoordinator.refreshInteractive(this, "launcher_manual_refresh");
            toast(result);
            render();
        }));
        root.addView(refreshBox);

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

        root.addView(buttonRow("Health Connect", () -> {
            HealthConnectBridge.readNow(this);
            render();
        }, "Home settings", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        }));

        root.addView(buttonRow("Intentional browser", () -> {
            openUri("https://www.google.com/search?q=");
        }, "Android settings", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception e) {
                toast("No settings activity found");
            }
        }));

        TextView footer = text("Prototype only: keep normal app available as the control surface.", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);
    }

    private LinearLayout box(int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(color);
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
        tv.setText(value == null ? "" : value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private TextView listOnly(List<String> rows, int limit) {
        StringBuilder out = new StringBuilder();

        if (rows != null) {
            int count = Math.min(limit, rows.size());
            for (int i = 0; i < count; i++) {
                if (out.length() > 0) {
                    out.append("\n");
                }
                out.append("• ").append(rows.get(i));
            }
        }

        if (out.length() == 0) {
            out.append("• No local rows yet.");
        }

        return text(out.toString(), 13, MUTED, false);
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

    private void openUri(String value) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(value)));
        } catch (Exception e) {
            toast("No activity found for that action");
        }
    }

    private void toast(String value) {
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
