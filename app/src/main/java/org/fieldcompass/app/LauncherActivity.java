package org.fieldcompass.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class LauncherActivity extends Activity {
    private static final int BG = 0xFF0B120F;
    private static final int PANEL = 0xFF18221E;
    private static final int PANEL_SOFT = 0xFF14201A;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;
    private static final int WARN = 0xFFFFD27A;

    private static final int APP_LIMIT = 14;

    private LinearLayout root;
    private ManualSignals signals;
    private DailyNoteStore.DailyNote note;

    private static final class LaunchableApp {
        final String label;
        final String packageName;

        LaunchableApp(String label, String packageName) {
            this.label = label == null ? "" : label;
            this.packageName = packageName == null ? "" : packageName;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(26), dp(18), dp(28));
        scroll.addView(root);

        setContentView(scroll);
        AmbientRefreshCoordinator.refreshFromActivity(this, "launcher_v1_create");
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AmbientRefreshCoordinator.refreshFromActivity(this, "launcher_v1_resume");
        render();
    }

    private void render() {
        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);
        StateContext stateContext = new StateContext(this, signals, note.cleanText(), DoorwayStore.selected(this));
        OperatingState state = StateEngine.evaluate(stateContext);

        root.removeAllViews();

        root.addView(text("Field Compass", 31, TEXT, true));
        root.addView(text("Intentional launcher layer", 14, MUTED, false));

        root.addView(stateCard(state));
        root.addView(purposeCard());
        root.addView(systemLaunchCard());
        root.addView(appLaunchCard());
        root.addView(checkinCard());
        root.addView(evidenceCard(stateContext, state));
        root.addView(fallbackCard());

        TextView footer = text("Alpha launcher: use as a doorway, not a cage.", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);
    }

    private LinearLayout stateCard(OperatingState state) {
        LinearLayout box = box(PANEL);
        box.addView(label("CURRENT STATE"));
        box.addView(text(state.name, 25, TEXT, true));
        box.addView(text("Confidence: " + state.confidence, 13, MUTED, false));
        box.addView(spacer(6));
        box.addView(label("DOORWAY"));
        box.addView(text(state.doorway, 17, TEXT, false));
        box.addView(buttonRow("Refresh", () -> {
            String result = AmbientRefreshCoordinator.refreshInteractive(this, "launcher_v1_manual_refresh");
            toast(result);
            render();
        }, "Full app", () -> {
            startActivity(new Intent(this, MainActivity.class));
        }));
        return box;
    }

    private LinearLayout purposeCard() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("INTENTIONAL LAUNCH"));
        box.addView(text(LaunchPurposeStore.summary(this), 13, MUTED, false));
        box.addView(buttonRow("Make", () -> setPurpose(LaunchPurposeStore.PURPOSE_MAKE), "Maintain", () -> setPurpose(LaunchPurposeStore.PURPOSE_MAINTAIN)));
        box.addView(buttonRow("Contact", () -> setPurpose(LaunchPurposeStore.PURPOSE_CONTACT), "Rest", () -> setPurpose(LaunchPurposeStore.PURPOSE_REST)));
        box.addView(buttonRow("Capture", () -> setPurpose(LaunchPurposeStore.PURPOSE_CAPTURE), "Consume", () -> setPurpose(LaunchPurposeStore.PURPOSE_CONSUME)));
        return box;
    }

    private LinearLayout systemLaunchCard() {
        LinearLayout box = box(PANEL);
        box.addView(label("DIRECT DOORS"));
        box.addView(text("These launch with the selected purpose logged locally.", 13, MUTED, false));

        box.addView(buttonRow("Browser", () -> openUri("Browser", "https://www.google.com/search?q="), "Camera", () -> openIntent("Camera", new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))));
        box.addView(buttonRow("Messages", () -> openIntent("Messages", new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))), "Phone", () -> openIntent("Phone", new Intent(Intent.ACTION_DIAL))));
        box.addView(buttonRow("Android settings", () -> openIntent("Android settings", new Intent(Settings.ACTION_SETTINGS)), "Home settings", () -> openHomeSettings()));
        return box;
    }

    private LinearLayout appLaunchCard() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("APP LAUNCH PAD"));
        box.addView(text("First launchable apps found on-device. A later version can add favorites/search.", 13, MUTED, false));

        List<LaunchableApp> apps = launchableApps();
        if (apps.isEmpty()) {
            box.addView(text("No launchable apps found.", 13, WARN, false));
            return box;
        }

        for (int i = 0; i < apps.size(); i += 2) {
            LaunchableApp left = apps.get(i);
            LaunchableApp right = i + 1 < apps.size() ? apps.get(i + 1) : null;

            if (right == null) {
                box.addView(button(left.label, () -> openPackage(left.label, left.packageName)));
            } else {
                box.addView(buttonRow(left.label, () -> openPackage(left.label, left.packageName), right.label, () -> openPackage(right.label, right.packageName)));
            }
        }

        return box;
    }

    private LinearLayout checkinCard() {
        LinearLayout box = box(PANEL);
        box.addView(label("QUICK CHECK-IN"));
        box.addView(text(signals.compactSummary(), 13, MUTED, false));
        box.addView(buttonRow("Ate", () -> {
            CompassActions.toggleAte(this);
            toast("Ate toggled");
            render();
        }, "Moved", () -> {
            CompassActions.toggleMoved(this);
            toast("Moved toggled");
            render();
        }));
        box.addView(buttonRow("Doorway done", () -> {
            CompassActions.markDoorwayDone(this);
            toast("Doorway done");
            render();
        }, "Reduce input", () -> {
            DoorwayStore.select(this, "Reduce input and write one next physical action.");
            EventLog.append(this, "launcher", "Reduce input doorway selected");
            toast("Reduce input doorway selected");
            render();
        }));
        return box;
    }

    private LinearLayout evidenceCard(StateContext stateContext, OperatingState state) {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("WHY / FRESHNESS"));
        box.addView(text(state.ruleTitle + " — " + state.ruleReason, 13, MUTED, false));
        box.addView(spacer(6));
        box.addView(text("Evidence", 14, TEXT, true));
        box.addView(listOnly(state.evidence, 5));
        box.addView(spacer(6));
        box.addView(text("Missing data", 14, TEXT, true));
        box.addView(listOnly(state.missingData, 4));
        box.addView(spacer(6));
        box.addView(text("Signal freshness", 14, TEXT, true));
        box.addView(listOnly(stateContext.signalFreshness(), 6));
        return box;
    }

    private LinearLayout fallbackCard() {
        LinearLayout box = box(PANEL);
        box.addView(label("ESCAPE HATCHES"));
        box.addView(text("Keep these visible while launcher mode is alpha.", 13, MUTED, false));
        box.addView(buttonRow("Open full Field Compass", () -> startActivity(new Intent(this, MainActivity.class)), "Home settings", () -> openHomeSettings()));
        box.addView(button("Android settings", () -> openIntent("Android settings", new Intent(Settings.ACTION_SETTINGS))));
        return box;
    }

    private void setPurpose(String purpose) {
        LaunchPurposeStore.setPurpose(this, purpose);
        toast("Launch purpose: " + purpose);
        render();
    }

    private void openPackage(String label, String packageName) {
        try {
            Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent == null) {
                toast("Could not open " + label);
                return;
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            LaunchPurposeStore.recordLaunch(this, label);
            startActivity(intent);
        } catch (Exception e) {
            toast("Could not open " + label);
        }
    }

    private void openUri(String label, String uri) {
        openIntent(label, new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
    }

    private void openIntent(String label, Intent intent) {
        try {
            LaunchPurposeStore.recordLaunch(this, label);
            startActivity(intent);
        } catch (Exception e) {
            toast("No app found for " + label);
        }
    }

    private void openHomeSettings() {
        try {
            openIntent("Home settings", new Intent(Settings.ACTION_HOME_SETTINGS));
        } catch (Exception e) {
            openIntent("Android settings", new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private List<LaunchableApp> launchableApps() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> infos = pm.queryIntentActivities(query, 0);
        ArrayList<LaunchableApp> apps = new ArrayList<>();

        for (ResolveInfo info : infos) {
            if (info == null || info.activityInfo == null) {
                continue;
            }

            String pkg = info.activityInfo.packageName;
            if (pkg == null || pkg.equals(getPackageName())) {
                continue;
            }

            CharSequence rawLabel = info.loadLabel(pm);
            String label = rawLabel == null ? pkg : rawLabel.toString();
            if (label.trim().isEmpty()) {
                label = pkg;
            }

            apps.add(new LaunchableApp(label, pkg));
        }

        Collections.sort(apps, new Comparator<LaunchableApp>() {
            @Override
            public int compare(LaunchableApp a, LaunchableApp b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });

        if (apps.size() > APP_LIMIT) {
            return new ArrayList<>(apps.subList(0, APP_LIMIT));
        }

        return apps;
    }

    private LinearLayout box(int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(color);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(14), 0, dp(10));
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
        params.setMargins(0, dp(8), 0, 0);
        button.setLayoutParams(params);

        return button;
    }

    private LinearLayout buttonRow(String leftLabel, Runnable leftAction, String rightLabel, Runnable rightAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, dp(8), 0, 0);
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
