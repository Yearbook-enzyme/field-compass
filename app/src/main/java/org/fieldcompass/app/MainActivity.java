package org.fieldcompass.app;

import android.Manifest;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final int BG = 0xFF101613;
    private static final int PANEL = 0xFF18221E;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;
    private static final int REQUEST_NOTIFICATIONS = 9001;

    private ManualSignals signals;
    private DailyNoteStore.DailyNote note;
    private LinearLayout root;
    private EditText noteInput;
    private EditText importInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));
        scroll.addView(root);

        setContentView(scroll);
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (root != null) {
            reload();
            FieldCompassWidgetProvider.updateAll(this);
            render();
        }
    }

    private void reload() {
        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);
    }

    private void render() {
        root.removeAllViews();

        OperatingState state = StateEngine.evaluate(signals, note.cleanText());

        TextView title = text("Field Compass", 30, TEXT, true);
        root.addView(title);

        TextView subtitle = text("Participation-first operating conditions", 15, MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(18));
        root.addView(subtitle);

        root.addView(section("Practice Day", PracticeDay.currentPracticeDayLabel()));
        root.addView(section("Current State", state.name));
        root.addView(section("Confidence", state.confidence));
        root.addView(section("Last Updated", SignalStore.formatLastUpdated(signals.lastUpdatedMillis)));
        root.addView(listSection("Active Check-ins", signals.activeLabels()));
        root.addView(noteSection());
        root.addView(reminderSection());
        root.addView(backupSection());
        root.addView(listSection("Evidence", state.evidence));
        root.addView(listSection("Missing Data", state.missingData));
        root.addView(section("Doorway", state.doorway));
        root.addView(listSection("Recent Local History", EventLog.recentLabels(this)));

        root.addView(buttonGrid());
    }

    private void refreshAfter(ManualSignals updatedSignals) {
        signals = updatedSignals;
        note = DailyNoteStore.load(this);
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    private LinearLayout backupSection() {
        LinearLayout box = box();
        box.addView(text("LOCAL BACKUP / RESTORE", 12, ACCENT, true));

        TextView help = text("Copy a local JSON backup, or paste one here to restore. No network is used.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        box.addView(button("Copy JSON export", () -> {
            try {
                String json = LocalBackup.exportJson(this);
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Field Compass JSON export", json));
                    Toast.makeText(this, "JSON export copied", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Clipboard unavailable", Toast.LENGTH_SHORT).show();
                }
                reload();
                FieldCompassWidgetProvider.updateAll(this);
                render();
            } catch (Exception e) {
                Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        importInput = new EditText(this);
        importInput.setHint("Paste Field Compass JSON export here");
        importInput.setHintTextColor(MUTED);
        importInput.setTextColor(TEXT);
        importInput.setTextSize(13);
        importInput.setMinLines(4);
        importInput.setGravity(Gravity.TOP | Gravity.START);
        importInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        importInput.setSingleLine(false);
        importInput.setBackgroundColor(BG);
        importInput.setPadding(dp(10), dp(8), dp(10), dp(8));

        LinearLayout.LayoutParams importParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        importParams.setMargins(0, dp(10), 0, 0);
        importInput.setLayoutParams(importParams);
        box.addView(importInput);

        box.addView(button("Paste clipboard into import field", () -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()
                    && clipboard.getPrimaryClip() != null
                    && clipboard.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = clipboard.getPrimaryClip().getItemAt(0).coerceToText(this);
                importInput.setText(text);
                Toast.makeText(this, "Clipboard pasted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show();
            }
        }));

        box.addView(button("Import JSON backup", () -> {
            try {
                LocalBackup.importJson(this, importInput.getText().toString());
                reload();
                Toast.makeText(this, "JSON backup imported", Toast.LENGTH_SHORT).show();
                render();
            } catch (Exception e) {
                Toast.makeText(this, "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        return box;
    }

    private LinearLayout reminderSection() {
        LinearLayout box = box();
        box.addView(text("GENTLE REMINDERS", 12, ACCENT, true));

        TextView status = text(ReminderStore.statusLabel(this), 15, TEXT, false);
        status.setPadding(0, dp(6), 0, 0);
        box.addView(status);

        TextView help = text("Optional local alarms. Quiet for 90 minutes after a doorway is completed.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(2));
        box.addView(help);

        box.addView(button("Enable reminders", () -> {
            requestNotificationPermissionIfNeeded();
            ReminderScheduler.enable(this);
            Toast.makeText(this, "Gentle reminders enabled", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(button("Disable reminders", () -> {
            ReminderScheduler.disable(this);
            Toast.makeText(this, "Gentle reminders disabled", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(button("Send test reminder", () -> {
            requestNotificationPermissionIfNeeded();
            NotificationHelper.showReminderIfUseful(this, true);
            Toast.makeText(this, "Test reminder requested", Toast.LENGTH_SHORT).show();
            render();
        }));

        return box;
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    private LinearLayout noteSection() {
        LinearLayout box = box();
        box.addView(text("REALITY ASKING NOTE", 12, ACCENT, true));

        TextView help = text("What is reality asking right now? Keep it concrete and local.", 14, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        noteInput = new EditText(this);
        noteInput.setText(note.cleanText());
        noteInput.setHint("Example: clean the desk enough to begin, then build one small thing");
        noteInput.setHintTextColor(MUTED);
        noteInput.setTextColor(TEXT);
        noteInput.setTextSize(15);
        noteInput.setMinLines(3);
        noteInput.setGravity(Gravity.TOP | Gravity.START);
        noteInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        noteInput.setSingleLine(false);
        noteInput.setBackgroundColor(BG);
        noteInput.setPadding(dp(10), dp(8), dp(10), dp(8));

        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        noteParams.setMargins(0, 0, 0, dp(10));
        noteInput.setLayoutParams(noteParams);
        box.addView(noteInput);

        box.addView(text("Note updated: " + DailyNoteStore.formatLastUpdated(note.lastUpdatedMillis), 12, MUTED, false));

        box.addView(button("Save note", () -> {
            note = DailyNoteStore.save(this, noteInput.getText().toString());
            FieldCompassWidgetProvider.updateAll(this);
            Toast.makeText(this, "Daily note saved", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(button("Clear note", () -> {
            note = DailyNoteStore.save(this, "");
            FieldCompassWidgetProvider.updateAll(this);
            Toast.makeText(this, "Daily note cleared", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(button("Copy compass summary", () -> {
            OperatingState state = StateEngine.evaluate(signals, noteInput.getText().toString());
            String summary = CompassSummary.build(this, signals, new DailyNoteStore.DailyNote(noteInput.getText().toString(), note.lastUpdatedMillis), state);

            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Field Compass summary", summary));
                Toast.makeText(this, "Compass summary copied", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Clipboard unavailable", Toast.LENGTH_SHORT).show();
            }
        }));

        return box;
    }

    private LinearLayout buttonGrid() {
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.setPadding(0, dp(20), 0, 0);

        buttons.addView(button(signals.ate ? "✓ I ate" : "I ate", () ->
                refreshAfter(CompassActions.toggleAte(this))
        ));

        buttons.addView(button(signals.moved ? "✓ I moved" : "I moved", () ->
                refreshAfter(CompassActions.toggleMoved(this))
        ));

        buttons.addView(button(signals.needsRest ? "✓ I need rest" : "I need rest", () ->
                refreshAfter(CompassActions.toggleNeedsRest(this))
        ));

        buttons.addView(button(signals.scattered ? "✓ I feel scattered" : "I feel scattered", () ->
                refreshAfter(CompassActions.toggleScattered(this))
        ));

        buttons.addView(button(signals.avoiding ? "✓ I am avoiding" : "I am avoiding", () ->
                refreshAfter(CompassActions.toggleAvoiding(this))
        ));

        buttons.addView(button(signals.clear ? "✓ I feel clear" : "I feel clear", () ->
                refreshAfter(CompassActions.toggleClear(this))
        ));

        buttons.addView(button(signals.doorwayDone ? "✓ Doorway done" : "Doorway done", () ->
                refreshAfter(CompassActions.markDoorwayDone(this))
        ));

        buttons.addView(button("Reset check-ins", () ->
                refreshAfter(CompassActions.resetCheckIns(this))
        ));

        buttons.addView(button("Clear local history", () -> {
            CompassActions.clearHistory(this);
            render();
        }));

        return buttons;
    }

    private LinearLayout section(String label, String value) {
        LinearLayout box = box();

        TextView l = text(label.toUpperCase(), 12, ACCENT, true);
        TextView v = text(value, 19, TEXT, false);
        v.setPadding(0, dp(6), 0, 0);

        box.addView(l);
        box.addView(v);
        return box;
    }

    private LinearLayout listSection(String label, java.util.List<String> items) {
        LinearLayout box = box();
        box.addView(text(label.toUpperCase(), 12, ACCENT, true));

        for (String item : items) {
            TextView row = text("• " + item, 16, TEXT, false);
            row.setPadding(0, dp(8), 0, 0);
            box.addView(row);
        }

        return box;
    }

    private LinearLayout box() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(PANEL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(14));
        box.setLayoutParams(params);

        return box;
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);
        button.setOnClickListener(view -> action.run());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(10), 0, 0);
        button.setLayoutParams(params);

        return button;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
