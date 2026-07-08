# v0.4-alpha.3 Patch

This patch adds the ambient control surface layer.

## Included

1. Quick Settings tile
2. Compact mode that actually changes layout
3. Structured event history
4. Boot/reminder receiver cleanup
5. Ambient / launcher architecture docs

## Quick Settings tile

Add the tile through Android's Quick Settings editor.

The tile:

- shows Field Compass
- updates subtitle to the current state when supported
- opens the app when tapped

## Compact mode

Compact mode now hides advanced sections and keeps:

- At a Glance
- Quick Check-ins
- compact doorway controls
- Reality Asking note
- Why This State?
- Settings

Turn compact mode off to restore the full app.

## Structured event history

New events are stored as JSON objects:

- time
- type
- label

Old newline history is migrated into structured form when read.

## Boot cleanup

Boot handling now uses `BootReceiver`.

`ReminderReceiver` only handles reminder alarms.

Boot/package-replaced events re-schedule reminders if enabled and refresh widgets.

## Ambient architecture

`AMBIENT_ARCHITECTURE.md` defines how app, widget, shortcuts, notifications, deep links, Quick Settings, Tasker/NFC, and future launcher mode fit together.
