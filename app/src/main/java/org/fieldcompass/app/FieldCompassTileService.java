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
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();

        EventLog.append(this, "qs_tile", "Opened from Quick Settings");
        openMainActivity();
        updateTile();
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
            tile.setSubtitle(state.name);
        }
        tile.setState(Tile.STATE_ACTIVE);
        tile.updateTile();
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
}
