# Changelog

## v0.5-alpha.3-dev

Ambient launcher-layer checkpoint.

- Adds `AmbientRefreshCoordinator` and `AmbientRefreshStore`.
- Opportunistically refreshes local passive signals when Field Compass opens, launcher mode opens, the Quick Settings tile listens/clicks, or the app is restored after boot/package update.
- Adds non-interactive passive step sampling so background surfaces can refresh without forcing permission prompts.
- Improves launcher mode into a minimal home layer with current state, doorway, passive evidence, missing data, and manual ambient refresh.
- Adds version/roadmap documentation.

This remains alpha. Ambient refresh should keep context warm, not silently judge the user.

## v0.5-alpha.2

Health Connect platform signals checkpoint.

- Adds initial Health Connect platform signal support.
- Adds steps/sleep permission flow and passive evidence display.
- Keeps Health Connect optional and local-first.

## v0.5-alpha.1

Ambient launcher direction checkpoint.

- Starts the v0.5 line toward optional launcher/background behavior.
