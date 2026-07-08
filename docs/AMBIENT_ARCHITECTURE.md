# Ambient / Launcher Architecture

The long-term target is Field Compass as an ambient operating layer.

## Surfaces

Field Compass should work through multiple surfaces:

- normal standalone app
- widget
- reminders / notification actions
- deep links
- Quick Settings tile
- future Tasker / NFC triggers
- future launcher integration
- possible future launcher mode

## Principle

The app remains the control surface. Ambient surfaces should be fast, safe, and reversible.

## Current surfaces

Implemented:

- normal app
- home screen widget
- app shortcuts
- reminders
- notification actions
- deep links
- Quick Settings tile

## Future launcher direction

The launcher layer should eventually:

1. Sense local context.
2. Keep a lightweight current state.
3. Offer one doorway.
4. Reduce friction to act.
5. Stay explainable.
6. Avoid hidden scoring or shame.

The standalone app should remain available for:

- settings
- manual correction
- debug
- backup/import
- history review
- custom check-ins
