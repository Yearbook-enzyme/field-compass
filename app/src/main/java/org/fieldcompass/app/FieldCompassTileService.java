package org.fieldcompass.app;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class FieldCompassTileService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        AmbientRefreshCoordinator.refreshFromService(this, "qs_tile_listening");
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();

        int mode = TileModeStore.currentMode(this);
        String refresh = AmbientRefreshCoordinator.refreshFromService(this, "qs_tile_click_" + TileModeStore.labelForMode(mode));

        performMode(mode, refresh);
        TileModeStore.advance(this);
        FieldCompassWidgetProvider.updateAll(this);
        updateTile();

        if (mode == TileModeStore.MODE_OPEN) {
            openMainActivity();
        }
    }

    private void performMode(int mode, String refreshSummary) {
        switch (mode) {
            case TileModeStore.MODE_REFRESH:
                EventLog.append(this, "qs_tile", "Refresh only — " + clean(refreshSummary));
                break;
            case TileModeStore.MODE_ATE:
                CompassActions.toggleAte(this);
                EventLog.append(this, "qs_tile", "Ate");
                break;
            case TileModeStore.MODE_MOVED:
                CompassActions.toggleMoved(this);
                EventLog.append(this, "qs_tile", "Moved");
                break;
            case TileModeStore.MODE_DONE:
                CompassActions.markDoorwayDone(this);
                EventLog.append(this, "qs_tile", "Doorway done");
                break;
            case TileModeStore.MODE_REDUCE_INPUT:
                DoorwayStore.select(this, "Reduce input and write one next physical action.");
                EventLog.append(this, "qs_tile", "Reduce input");
                break;
            case TileModeStore.MODE_OPEN:
            default:
                EventLog.append(this, "qs_tile", "Opened from Quick Settings");
                break;
        }
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        ManualSignals signals = SignalStore.load(this);
        DailyNoteStore.DailyNote note = DailyNoteStore.load(this);
        OperatingState state = StateEngine.evaluate(this, signals, note.cleanText(), DoorwayStore.selected(this));

        tile.setLabel("Field Compass");
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(shortSubtitle(state.name + " • " + TileModeStore.subtitle(this)));
        }
        tile.setState(Tile.STATE_ACTIVE);
        tile.updateTile();
    }

    private String shortSubtitle(String value) {
        if (value == null) {
            return "";
        }

        String clean = value.trim();
        if (clean.length() <= 48) {
            return clean;
        }

        return clean.substring(0, 45) + "...";
    }

    private void openMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    9301,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(intent);
        }
    }

    private static String clean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "no refresh summary";
        }
        return value.trim().replace('\n', ' ');
    }
}
