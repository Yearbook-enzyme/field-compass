package org.fieldcompass.app;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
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
    private static final int PANEL_SOFT = 0xFF14201A;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;
    private static final int WARN = 0xFFFFD27A;
    private static final int REQUEST_NOTIFICATIONS = 9001;

    private ManualSignals signals;
    private DailyNoteStore.DailyNote note;
    private LinearLayout root;
    private EditText noteInput;
    private EditText importInput;
    private EditText startInput;
    private EditText closeInput;
    private final EditText[] customInputs = new EditText[CustomCheckinStore.slotCount() + 1];
    private final EditText[] customHintInputs = new EditText[CustomCheckinStore.slotCount() + 1];
    private final EditText[] customDoorwayInputs = new EditText[CustomCheckinStore.slotCount() + 1];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        reload();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        setContentView(scroll);
        processExternalIntent(getIntent());
        AmbientRefreshCoordinator.refreshFromActivity(this, "main_create");
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        reload();
        processExternalIntent(intent);
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (root != null) {
            AmbientRefreshCoordinator.refreshFromActivity(this, "main_resume");
            reload();
            FieldCompassWidgetProvider.updateAll(this);
            render();
        }
    }

    private void reload() {
        signals = SignalStore.load(this);
        note = DailyNoteStore.load(this);
    }

    private void processExternalIntent(Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();

        if (CompassActions.ACTION_TOGGLE_ATE.equals(action)) {
            signals = CompassActions.toggleAte(this);
            Toast.makeText(this, "Checked in: Ate", Toast.LENGTH_SHORT).show();
            return;
        }

        if (CompassActions.ACTION_TOGGLE_MOVED.equals(action)) {
            signals = CompassActions.toggleMoved(this);
            Toast.makeText(this, "Checked in: Moved", Toast.LENGTH_SHORT).show();
            return;
        }

        if (CompassActions.ACTION_DOORWAY_DONE.equals(action)) {
            signals = CompassActions.markDoorwayDone(this);
            Toast.makeText(this, "Doorway marked done", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ReminderActionReceiver.ACTION_REDUCE_INPUT.equals(action)) {
            DoorwayStore.select(this, "Reduce input and write one next physical action.");
            EventLog.append(this, "deep_link", "Reduce input action");
            Toast.makeText(this, "Doorway set: Reduce input", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri data = intent.getData();
        if (data == null || !"fieldcompass".equals(data.getScheme())) return;

        String host = data.getHost() == null ? "" : data.getHost();
        String path = data.getPath() == null ? "" : data.getPath();

        if ("checkin".equals(host)) {
            if ("/ate".equals(path)) {
                signals = CompassActions.toggleAte(this);
                Toast.makeText(this, "Deep link: Ate", Toast.LENGTH_SHORT).show();
            } else if ("/moved".equals(path)) {
                signals = CompassActions.toggleMoved(this);
                Toast.makeText(this, "Deep link: Moved", Toast.LENGTH_SHORT).show();
            } else if ("/rest".equals(path)) {
                signals = CompassActions.toggleNeedsRest(this);
                Toast.makeText(this, "Deep link: Rest", Toast.LENGTH_SHORT).show();
            } else if ("/clear".equals(path)) {
                signals = CompassActions.toggleClear(this);
                Toast.makeText(this, "Deep link: Clear", Toast.LENGTH_SHORT).show();
            }
        } else if ("doorway".equals(host) && "/done".equals(path)) {
            signals = CompassActions.markDoorwayDone(this);
            Toast.makeText(this, "Deep link: Doorway done", Toast.LENGTH_SHORT).show();
        } else if ("signal".equals(host)) {
            if ("/input".equals(path)) {
                signals = CompassActions.toggleTooMuchInput(this);
                Toast.makeText(this, "Deep link: Too much input", Toast.LENGTH_SHORT).show();
            } else if ("/avoidance".equals(path)) {
                signals = CompassActions.toggleAvoiding(this);
                Toast.makeText(this, "Deep link: Avoiding", Toast.LENGTH_SHORT).show();
            }
        } else if ("health".equals(host)) {
            HealthConnectBridge.readNow(this);
        }

        EventLog.append(this, "deep_link", data.toString());
    }

    private void render() {
        root.removeAllViews();

        StateContext stateContext = new StateContext(this, signals, note.cleanText(), DoorwayStore.selected(this));
        OperatingState state = StateEngine.evaluate(stateContext);
        boolean compact = SettingsStore.compactMode(this);

        root.addView(header());
        root.addView(atAGlanceSection(state));
        root.addView(quickCheckInSection());

        if (compact) {
            root.addView(compactSection(state));
            root.addView(noteSection());
            root.addView(detailsSection(stateContext, state));
            root.addView(settingsSection());
        } else {
            root.addView(platformIntegrationsSection());
            root.addView(customCheckinsSection());
            root.addView(moreSignalsSection());
            root.addView(doorwaySection());
            root.addView(noteSection());
            root.addView(dailyFlowSection());
            root.addView(detailsSection(stateContext, state));
            root.addView(historySection());
            root.addView(settingsSection());
            root.addView(toolsSection());
        }

        TextView footer = text("Local-first • no account • no cloud • no score", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(12), 0, 0);
        root.addView(footer);
    }

    private LinearLayout compactSection(OperatingState state) {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("COMPACT MODE"));

        box.addView(smallBlock("Current doorway", state.doorway));
        box.addView(buttonRow("More options", () -> {
            SettingsStore.setCompactMode(this, false);
            render();
        }, "Send reminder", () -> {
            requestNotificationPermissionIfNeeded();
            NotificationHelper.showReminderIfUseful(this, true);
            Toast.makeText(this, "Test reminder requested", Toast.LENGTH_SHORT).show();
        }));

        box.addView(buttonRow("Reduce input", () -> {
            DoorwayStore.select(this, "Reduce input and write one next physical action.");
            EventLog.append(this, "compact", "Reduce input doorway selected");
            render();
        }, "Open Health", () -> {
            HealthConnectBridge.readNow(this);
            render();
        }));

        return box;
    }

    private LinearLayout header() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(0, 0, 0, dp(14));
        header.addView(text("Field Compass", 31, TEXT, true));

        TextView subtitle = text("Participation-first operating conditions", 15, MUTED, false);
        subtitle.setPadding(0, dp(4), 0, 0);
        header.addView(subtitle);

        return header;
    }

    private LinearLayout atAGlanceSection(OperatingState state) {
        LinearLayout box = box(PANEL);
        box.addView(label("AT A GLANCE"));

        TextView stateName = text(state.name, 26, TEXT, true);
        stateName.setPadding(0, dp(8), 0, 0);
        box.addView(stateName);

        int order = StateRuleRegistry.indexOf(state.ruleId) + 1;
        TextView meta = text("Confidence: " + state.confidence + "  •  Rule " + order + "/" + StateRuleRegistry.rules().size() + "  •  Practice day: " + PracticeDay.currentPracticeDayLabel(this), 13, confidenceColor(state.confidence), false);
        meta.setPadding(0, dp(5), 0, dp(10));
        box.addView(meta);

        box.addView(smallBlock("Doorway", state.doorway));
        box.addView(smallBlock("Rule", state.ruleId + " — " + state.ruleTitle));

        if (note.hasText()) {
            box.addView(smallBlock("Reality asking", note.cleanText()));
        } else {
            TextView noNote = text("No daily note yet. Add one below if there is an obvious object.", 13, MUTED, false);
            noNote.setPadding(0, dp(10), 0, 0);
            box.addView(noNote);
        }

        box.addView(smallBlock("Passive signals", IntegrationStore.stepSummary(this) + "\n" + IntegrationStore.usageSummary(this) + "\n" + HealthConnectStore.summary(this)));
        box.addView(smallBlock("Custom signals", CustomCheckinStore.summary(this)));

        TextView updated = text("Updated: " + SignalStore.formatLastUpdated(signals.lastUpdatedMillis), 12, MUTED, false);
        updated.setPadding(0, dp(10), 0, 0);
        box.addView(updated);

        return box;
    }

    private LinearLayout quickCheckInSection() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("QUICK CHECK-INS"));

        TextView summary = text(signals.compactSummary(), 15, TEXT, false);
        summary.setPadding(0, dp(8), 0, dp(8));
        box.addView(summary);

        box.addView(buttonRow(toggleLabel("Ate", signals.ate), () -> refreshAfter(CompassActions.toggleAte(this)), toggleLabel("Moved", signals.moved), () -> refreshAfter(CompassActions.toggleMoved(this))));
        box.addView(buttonRow(toggleLabel("Hydrated", signals.hydrated), () -> refreshAfter(CompassActions.toggleHydrated(this)), toggleLabel("Rest", signals.needsRest), () -> refreshAfter(CompassActions.toggleNeedsRest(this))));
        box.addView(buttonRow(toggleLabel("Clear", signals.clear), () -> refreshAfter(CompassActions.toggleClear(this)), toggleLabel("Scattered", signals.scattered), () -> refreshAfter(CompassActions.toggleScattered(this))));
        box.addView(buttonRow(toggleLabel("Avoiding", signals.avoiding), () -> refreshAfter(CompassActions.toggleAvoiding(this)), toggleLabel("Too much input", signals.tooMuchInput), () -> refreshAfter(CompassActions.toggleTooMuchInput(this))));

        box.addView(button("Doorway done", () -> refreshAfter(CompassActions.markDoorwayDone(this))));
        box.addView(button("Reset check-ins", () -> refreshAfter(CompassActions.resetCheckIns(this))));

        return box;
    }

    private LinearLayout platformIntegrationsSection() {
        LinearLayout box = box(PANEL);
        box.addView(label("PLATFORM SIGNALS"));

        TextView help = text("Optional local signals affect rules. Thresholds are adjustable in Settings.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        box.addView(smallBlock("Ambient refresh", AmbientRefreshStore.summary(this)));
        box.addView(button("Refresh ambient signals", () -> {
            String result = AmbientRefreshCoordinator.refreshInteractive(this, "manual_platform_refresh");
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            render();
        }));

        box.addView(smallBlock("Steps", IntegrationStore.stepSummary(this)));
        box.addView(buttonRow("Sample steps", () -> {
            StepSensorSampler.sample(this, message -> {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                render();
            });
        }, "Reset step baseline", () -> {
            IntegrationStore.resetStepBaseline(this);
            Toast.makeText(this, "Step baseline reset", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(smallBlock("App usage", IntegrationStore.usageSummary(this)));
        box.addView(buttonRow("Open usage access", () -> UsageStatsReader.openUsageAccessSettings(this), "Sample usage", () -> {
            String result = UsageStatsReader.sample(this);
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            render();
        }));

        box.addView(smallBlock("Health Connect", HealthConnectStore.summary(this)));
        box.addView(buttonRow("Enable foundation", () -> {
            HealthConnectStore.setFoundationEnabled(this, true);
            Toast.makeText(this, "Health Connect foundation enabled", Toast.LENGTH_SHORT).show();
            render();
        }, "Open Health Connect", () -> {
            HealthConnectBridge.readNow(this);
            render();
        }));
        box.addView(button("Disable Health Connect foundation", () -> {
            HealthConnectStore.setFoundationEnabled(this, false);
            Toast.makeText(this, "Health Connect foundation disabled", Toast.LENGTH_SHORT).show();
            render();
        }));

        return box;
    }

    private LinearLayout customCheckinsSection() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("CUSTOM CHECK-INS"));

        TextView help = text("Rename these, set a state hint with buttons, and optionally add a doorway hint.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        box.addView(listOnly(CustomCheckinStore.activeLabels(this)));

        for (int slot = 1; slot <= CustomCheckinStore.slotCount(); slot++) {
            int currentSlot = slot;

            customInputs[currentSlot] = input("Custom check-in " + currentSlot, CustomCheckinStore.label(this, currentSlot), 1);
            box.addView(customInputs[currentSlot]);

            customHintInputs[currentSlot] = input("State hint", CustomCheckinStore.stateHint(this, currentSlot), 1);
            box.addView(customHintInputs[currentSlot]);

            box.addView(buttonRow("none", () -> setHint(currentSlot, CustomCheckinStore.HINT_NONE), "fuel", () -> setHint(currentSlot, CustomCheckinStore.HINT_FUEL)));
            box.addView(buttonRow("movement", () -> setHint(currentSlot, CustomCheckinStore.HINT_MOVEMENT), "rest", () -> setHint(currentSlot, CustomCheckinStore.HINT_REST)));
            box.addView(buttonRow("input", () -> setHint(currentSlot, CustomCheckinStore.HINT_INPUT), "avoidance", () -> setHint(currentSlot, CustomCheckinStore.HINT_AVOIDANCE)));
            box.addView(buttonRow("clarity", () -> setHint(currentSlot, CustomCheckinStore.HINT_CLARITY), "social", () -> setHint(currentSlot, CustomCheckinStore.HINT_SOCIAL)));
            box.addView(buttonRow("environment", () -> setHint(currentSlot, CustomCheckinStore.HINT_ENVIRONMENT), "body", () -> setHint(currentSlot, CustomCheckinStore.HINT_BODY)));

            customDoorwayInputs[currentSlot] = input("Doorway hint, e.g. put phone down for 20 minutes", CustomCheckinStore.doorwayHint(this, currentSlot), 1);
            box.addView(customDoorwayInputs[currentSlot]);

            box.addView(buttonRow(
                    CustomCheckinStore.active(this, currentSlot) ? "✓ Toggle " + currentSlot : "Toggle " + currentSlot,
                    () -> {
                        CustomCheckinStore.toggle(this, currentSlot);
                        render();
                    },
                    "Save slot " + currentSlot,
                    () -> {
                        CustomCheckinStore.setLabel(this, currentSlot, customInputs[currentSlot].getText().toString());
                        CustomCheckinStore.setStateHint(this, currentSlot, customHintInputs[currentSlot].getText().toString());
                        CustomCheckinStore.setDoorwayHint(this, currentSlot, customDoorwayInputs[currentSlot].getText().toString());
                        Toast.makeText(this, "Custom slot saved", Toast.LENGTH_SHORT).show();
                        render();
                    }
            ));
        }

        return box;
    }

    private void setHint(int slot, String hint) {
        CustomCheckinStore.setStateHint(this, slot, hint);
        if (customHintInputs[slot] != null) customHintInputs[slot].setText(hint);
        Toast.makeText(this, "Hint set: " + hint, Toast.LENGTH_SHORT).show();
    }

    private LinearLayout moreSignalsSection() {
        LinearLayout box = box(PANEL);
        box.addView(label("MORE SIGNALS"));

        TextView help = text("Use these when the broad state is true but the reason needs more specificity.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        box.addView(buttonRow(toggleLabel("Hungry", signals.hungry), () -> refreshAfter(CompassActions.toggleHungry(this)), toggleLabel("Outside", signals.outside), () -> refreshAfter(CompassActions.toggleOutside(this))));
        box.addView(buttonRow(toggleLabel("Clean surface", signals.cleanSurface), () -> refreshAfter(CompassActions.toggleCleanSurface(this)), toggleLabel("Social contact", signals.socialContact), () -> refreshAfter(CompassActions.toggleSocialContact(this))));
        box.addView(buttonRow(toggleLabel("Overstimulated", signals.overstimulated), () -> refreshAfter(CompassActions.toggleOverstimulated(this)), toggleLabel("Understimulated", signals.understimulated), () -> refreshAfter(CompassActions.toggleUnderstimulated(this))));
        box.addView(buttonRow(toggleLabel("Task vague", signals.vagueTask), () -> refreshAfter(CompassActions.toggleVagueTask(this)), toggleLabel("Task scary", signals.scaryTask), () -> refreshAfter(CompassActions.toggleScaryTask(this))));

        return box;
    }

    private LinearLayout doorwaySection() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("DOORWAY PRESETS"));

        TextView summary = text(DoorwayStore.summary(this), 13, TEXT, false);
        summary.setPadding(0, dp(8), 0, dp(8));
        box.addView(summary);
        box.addView(smallBlock("Doorway memory", DoorwayMemoryStore.summary(this)));

        String[] presets = DoorwayStore.PRESETS;
        for (int i = 0; i < presets.length; i += 2) {
            String left = presets[i];
            String right = i + 1 < presets.length ? presets[i + 1] : "";
            box.addView(buttonRow(left, () -> selectDoorway(left), right.isEmpty() ? "Clear selected" : right, right.isEmpty() ? () -> selectDoorway("") : () -> selectDoorway(right)));
        }

        box.addView(buttonRow("Helped", () -> doorwayFeedback("Helped"), "Neutral", () -> doorwayFeedback("Neutral")));
        box.addView(buttonRow("Wrong doorway", () -> doorwayFeedback("Wrong doorway"), "Too big", () -> doorwayFeedback("Too big")));
        box.addView(button("Too small", () -> doorwayFeedback("Too small")));
        box.addView(button("Clear doorway memory", () -> {
            DoorwayMemoryStore.clear(this);
            Toast.makeText(this, "Doorway memory cleared", Toast.LENGTH_SHORT).show();
            render();
        }));

        return box;
    }

    private void selectDoorway(String doorway) {
        DoorwayStore.select(this, doorway);
        Toast.makeText(this, doorway.trim().isEmpty() ? "Selected doorway cleared" : "Selected doorway saved", Toast.LENGTH_SHORT).show();
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    private void doorwayFeedback(String feedback) {
        StateContext stateContext = new StateContext(this, signals, note.cleanText(), DoorwayStore.selected(this));
        OperatingState state = StateEngine.evaluate(stateContext);
        DoorwayMemoryStore.record(this, state.ruleId, state.name, state.doorway, feedback);
        DoorwayStore.setFeedback(this, feedback);
        Toast.makeText(this, "Doorway feedback saved", Toast.LENGTH_SHORT).show();
        render();
    }

    private LinearLayout dailyFlowSection() {
        LinearLayout box = box(PANEL);
        box.addView(label("DAILY START / CLOSE"));

        TextView help = text("Tiny ritual notes. Use start to choose the first object; use close to decide what tomorrow inherits.", 13, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        startInput = input("Start day: first object / body condition / doorway", DailyFlowStore.startNote(this), 2);
        box.addView(startInput);
        box.addView(button("Save start note", () -> {
            DailyFlowStore.saveStart(this, startInput.getText().toString());
            Toast.makeText(this, "Daily start saved", Toast.LENGTH_SHORT).show();
            render();
        }));

        closeInput = input("Close day: what worked / what repeated / what tomorrow inherits", DailyFlowStore.closeNote(this), 2);
        box.addView(closeInput);
        box.addView(button("Save close note", () -> {
            DailyFlowStore.saveClose(this, closeInput.getText().toString());
            Toast.makeText(this, "Daily close saved", Toast.LENGTH_SHORT).show();
            render();
        }));

        return box;
    }

    private LinearLayout detailsSection(StateContext stateContext, OperatingState state) {
        LinearLayout box = box(PANEL);
        box.addView(label("WHY THIS STATE?"));
        box.addView(smallBlock("Rule reason", state.ruleReason));
        box.addView(listBlock("Evidence", state.evidence));
        box.addView(listBlock("Missing data", state.missingData));
        box.addView(listBlock("Signal freshness", stateContext.signalFreshness()));

        if (SettingsStore.showRuleDebug(this)) {
            box.addView(listBlock("Rule debug", RuleDebug.explain(stateContext, state)));
        } else {
            box.addView(smallBlock("Rule debug", "Hidden in settings."));
        }

        return box;
    }

    private LinearLayout historySection() {
        LinearLayout box = box(PANEL);
        box.addView(label("RECENT LOCAL HISTORY"));
        box.addView(listOnly(EventLog.recentLabels(this)));

        box.addView(button("Clear local history", () -> {
            CompassActions.clearHistory(this);
            render();
        }));

        return box;
    }

    private LinearLayout settingsSection() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("SETTINGS"));

        TextView status = text(SettingsStore.summary(this), 13, TEXT, false);
        status.setPadding(0, dp(8), 0, dp(8));
        box.addView(status);

        box.addView(smallBlock("Quick Settings tile", TileModeStore.summary(this)));
        box.addView(buttonRow("Tile: Refresh", () -> setTileMode(TileModeStore.MODE_REFRESH), "Tile: Open", () -> setTileMode(TileModeStore.MODE_OPEN)));
        box.addView(buttonRow("Tile: Ate", () -> setTileMode(TileModeStore.MODE_ATE), "Tile: Moved", () -> setTileMode(TileModeStore.MODE_MOVED)));
        box.addView(buttonRow("Tile: Done", () -> setTileMode(TileModeStore.MODE_DONE), "Tile: Reduce input", () -> setTileMode(TileModeStore.MODE_REDUCE_INPUT)));

        box.addView(buttonRow("- practice hour", () -> adjustPracticeHour(-1), "+ practice hour", () -> adjustPracticeHour(1)));
        box.addView(buttonRow("Toggle check-in rollover", () -> toggleCheckinRollover(), "Toggle note rollover", () -> toggleNoteRollover()));
        box.addView(buttonRow("- reminder interval", () -> adjustReminderInterval(-30), "+ reminder interval", () -> adjustReminderInterval(30)));
        box.addView(buttonRow("- quiet duration", () -> adjustQuietDuration(-30), "+ quiet duration", () -> adjustQuietDuration(30)));
        box.addView(buttonRow("- step threshold", () -> adjustStepThreshold(-250), "+ step threshold", () -> adjustStepThreshold(250)));
        box.addView(buttonRow("- usage threshold", () -> adjustUsageThreshold(-15), "+ usage threshold", () -> adjustUsageThreshold(15)));

        box.addView(buttonRow("Toggle rule debug", () -> {
            SettingsStore.setShowRuleDebug(this, !SettingsStore.showRuleDebug(this));
            render();
        }, "Reset rule tuning", () -> {
            SettingsStore.resetRuleTuning(this);
            render();
        }));

        box.addView(button("Toggle compact mode", () -> {
            SettingsStore.setCompactMode(this, !SettingsStore.compactMode(this));
            Toast.makeText(this, SettingsStore.compactMode(this) ? "Compact mode on" : "Compact mode off", Toast.LENGTH_SHORT).show();
            render();
        }));

        return box;
    }

    private void setTileMode(int mode) {
        TileModeStore.setMode(this, mode);
        Toast.makeText(this, "Tile mode set: " + TileModeStore.labelForMode(mode), Toast.LENGTH_SHORT).show();
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    private void adjustPracticeHour(int delta) {
        SettingsStore.setPracticeDayStartHour(this, SettingsStore.practiceDayStartHour(this) + delta);
        render();
    }

    private void toggleCheckinRollover() {
        SettingsStore.setRolloverCheckins(this, !SettingsStore.rolloverCheckins(this));
        render();
    }

    private void toggleNoteRollover() {
        SettingsStore.setRolloverDailyNote(this, !SettingsStore.rolloverDailyNote(this));
        render();
    }

    private void adjustReminderInterval(int delta) {
        SettingsStore.setReminderIntervalMinutes(this, SettingsStore.reminderIntervalMinutes(this) + delta);
        if (ReminderStore.isEnabled(this)) ReminderScheduler.schedule(this);
        render();
    }

    private void adjustQuietDuration(int delta) {
        SettingsStore.setQuietAfterDoorwayMinutes(this, SettingsStore.quietAfterDoorwayMinutes(this) + delta);
        render();
    }

    private void adjustStepThreshold(int delta) {
        SettingsStore.setStepMovementThreshold(this, SettingsStore.stepMovementThreshold(this) + delta);
        render();
    }

    private void adjustUsageThreshold(int delta) {
        SettingsStore.setUsageInputThresholdMinutes(this, SettingsStore.usageInputThresholdMinutes(this) + delta);
        render();
    }

    private LinearLayout toolsSection() {
        LinearLayout box = box(PANEL_SOFT);
        box.addView(label("TOOLS / BACKUP"));

        TextView help = text("These are intentionally lower in the app so the compass stays action-first.", 13, MUTED, false);
        help.setPadding(0, dp(8), 0, dp(8));
        box.addView(help);

        box.addView(deepLinkSectionContent());
        box.addView(reminderSectionContent());
        box.addView(backupSectionContent());

        return box;
    }

    private LinearLayout deepLinkSectionContent() {
        LinearLayout content = innerBox();
        content.addView(label("DEEP LINKS / AUTOMATION"));

        content.addView(smallBlock("Available links",
                "fieldcompass://open\n"
                        + "fieldcompass://checkin/ate\n"
                        + "fieldcompass://checkin/moved\n"
                        + "fieldcompass://checkin/rest\n"
                        + "fieldcompass://checkin/clear\n"
                        + "fieldcompass://doorway/done\n"
                        + "fieldcompass://signal/input\n"
                        + "fieldcompass://signal/avoidance\n"
                        + "fieldcompass://health/open"));

        content.addView(button("Copy deep link list", () -> {
            String links = "fieldcompass://open\n"
                    + "fieldcompass://checkin/ate\n"
                    + "fieldcompass://checkin/moved\n"
                    + "fieldcompass://checkin/rest\n"
                    + "fieldcompass://checkin/clear\n"
                    + "fieldcompass://doorway/done\n"
                    + "fieldcompass://signal/input\n"
                    + "fieldcompass://signal/avoidance\n"
                    + "fieldcompass://health/open";
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Field Compass deep links", links));
                Toast.makeText(this, "Deep links copied", Toast.LENGTH_SHORT).show();
            }
        }));

        return content;
    }

    private LinearLayout reminderSectionContent() {
        LinearLayout content = innerBox();
        content.addView(label("GENTLE REMINDERS"));

        TextView status = text(ReminderStore.statusLabel(this), 14, TEXT, false);
        status.setPadding(0, dp(6), 0, 0);
        content.addView(status);

        content.addView(buttonRow("Enable", () -> {
            requestNotificationPermissionIfNeeded();
            ReminderScheduler.enable(this);
            Toast.makeText(this, "Gentle reminders enabled", Toast.LENGTH_SHORT).show();
            render();
        }, "Disable", () -> {
            ReminderScheduler.disable(this);
            Toast.makeText(this, "Gentle reminders disabled", Toast.LENGTH_SHORT).show();
            render();
        }));

        content.addView(button("Send test reminder", () -> {
            requestNotificationPermissionIfNeeded();
            NotificationHelper.showReminderIfUseful(this, true);
            Toast.makeText(this, "Test reminder requested", Toast.LENGTH_SHORT).show();
            render();
        }));

        return content;
    }

    private LinearLayout backupSectionContent() {
        LinearLayout content = innerBox();
        content.addView(label("LOCAL BACKUP / RESTORE"));

        content.addView(button("Copy JSON export", () -> {
            try {
                String json = LocalBackup.exportJson(this);
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("Field Compass JSON export", json));
                    Toast.makeText(this, "JSON export copied", Toast.LENGTH_SHORT).show();
                }
                reload();
                FieldCompassWidgetProvider.updateAll(this);
                render();
            } catch (Exception e) {
                Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        importInput = input("Paste Field Compass JSON export here", "", 4);
        content.addView(importInput);

        content.addView(buttonRow("Paste clipboard", () -> {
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
        }, "Import JSON", () -> {
            try {
                LocalBackup.importJson(this, importInput.getText().toString());
                reload();
                Toast.makeText(this, "JSON backup imported", Toast.LENGTH_SHORT).show();
                render();
            } catch (Exception e) {
                Toast.makeText(this, "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }));

        return content;
    }

    private LinearLayout noteSection() {
        LinearLayout box = box(PANEL);
        box.addView(label("REALITY ASKING NOTE"));

        TextView help = text("What is reality asking right now? Keep it concrete and local.", 14, MUTED, false);
        help.setPadding(0, dp(6), 0, dp(8));
        box.addView(help);

        noteInput = input("Example: clean the desk enough to begin, then build one small thing", note.cleanText(), 3);
        box.addView(noteInput);

        box.addView(text("Note updated: " + DailyNoteStore.formatLastUpdated(note.lastUpdatedMillis), 12, MUTED, false));

        box.addView(buttonRow("Save note", () -> {
            note = DailyNoteStore.save(this, noteInput.getText().toString());
            FieldCompassWidgetProvider.updateAll(this);
            Toast.makeText(this, "Daily note saved", Toast.LENGTH_SHORT).show();
            render();
        }, "Clear note", () -> {
            note = DailyNoteStore.save(this, "");
            FieldCompassWidgetProvider.updateAll(this);
            Toast.makeText(this, "Daily note cleared", Toast.LENGTH_SHORT).show();
            render();
        }));

        box.addView(button("Copy compass summary", () -> {
            StateContext summaryContext = new StateContext(this, signals, noteInput.getText().toString(), DoorwayStore.selected(this));
            OperatingState state = StateEngine.evaluate(summaryContext);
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

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    private void refreshAfter(ManualSignals updatedSignals) {
        signals = updatedSignals;
        note = DailyNoteStore.load(this);
        FieldCompassWidgetProvider.updateAll(this);
        render();
    }

    private EditText input(String hint, String value, int minLines) {
        EditText edit = new EditText(this);
        edit.setText(value);
        edit.setHint(hint);
        edit.setHintTextColor(MUTED);
        edit.setTextColor(TEXT);
        edit.setTextSize(14);
        edit.setMinLines(minLines);
        edit.setGravity(Gravity.TOP | Gravity.START);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        edit.setSingleLine(false);
        edit.setBackgroundColor(BG);
        edit.setPadding(dp(10), dp(8), dp(10), dp(8));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(9), 0, 0);
        edit.setLayoutParams(params);
        return edit;
    }

    private String toggleLabel(String label, boolean active) {
        return active ? "✓ " + label : label;
    }

    private int confidenceColor(String confidence) {
        if ("high".equalsIgnoreCase(confidence)) return ACCENT;
        if ("medium".equalsIgnoreCase(confidence)) return WARN;
        return MUTED;
    }

    private LinearLayout smallBlock(String label, String value) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(0, dp(8), 0, 0);

        block.addView(text(label, 12, ACCENT, true));
        TextView body = text(value, 16, TEXT, false);
        body.setPadding(0, dp(3), 0, 0);
        block.addView(body);

        return block;
    }

    private LinearLayout listBlock(String label, java.util.List<String> items) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(0, dp(12), 0, 0);

        block.addView(text(label, 14, ACCENT, true));
        block.addView(listOnly(items));

        return block;
    }

    private LinearLayout listOnly(java.util.List<String> items) {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        for (String item : items) {
            TextView row = text("• " + item, 15, TEXT, false);
            row.setPadding(0, dp(7), 0, 0);
            list.addView(row);
        }

        return list;
    }

    private LinearLayout box(int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(color);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(14));
        box.setLayoutParams(params);

        return box;
    }

    private LinearLayout innerBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(PANEL);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(10), 0, 0);
        box.setLayoutParams(params);

        return box;
    }

    private TextView label(String value) {
        return text(value, 12, ACCENT, true);
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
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
        button.setGravity(Gravity.CENTER);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);
        button.setOnClickListener(view -> action.run());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (left) params.setMargins(0, 0, dp(5), 0);
        else params.setMargins(dp(5), 0, 0, 0);
        button.setLayoutParams(params);

        return button;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
