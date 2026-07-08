# Changelog

## v0.5-alpha.8-dev

Public repo polish checkpoint.

- Rewrites the README for public legibility.
- Adds privacy, safety, architecture, development, and release docs.
- Adds contribution and security notes.
- Adds screenshot planning notes.
- Adds GitHub issue templates.
- Adds a license decision placeholder.
- Keeps this release mostly documentation-only.


## v0.5-alpha.7-dev

Doorway feedback memory checkpoint.

- Adds local doorway feedback memory by rule and doorway pairing.
- Records Helped, Neutral, Wrong doorway, Too big, and Too small feedback.
- Uses feedback gently to adapt future doorway text.
- Keeps feedback visible as evidence rather than turning it into a score.
- Adds a clear doorway memory control.


## v0.5-alpha.6-dev

Launcher mode v1 checkpoint.

- Adds launch purpose memory: Make, Maintain, Contact, Rest, Capture, Consume.
- Reworks launcher mode into a more usable home-layer surface.
- Adds direct doors for browser, camera, messages, phone, Android settings, and home settings.
- Adds a small launchable-app pad from on-device launcher apps.
- Logs intentional launches locally with the selected purpose.
- Keeps escape hatches visible while launcher mode is alpha.


## v0.5-alpha.5-dev

Quick Settings tile v2 checkpoint.

- Adds a Refresh tile mode.
- Makes the tile mode cycle explicit: Refresh → Open → Ate → Moved → Doorway done → Reduce input.
- Adds tile mode controls in app Settings.
- Improves tile click logging.
- Keeps the tile as a tiny ambient remote instead of a full launcher replacement.


## v0.5-alpha.4-dev

Freshness hardening checkpoint.

- Health Connect snapshots now have explicit freshness status.
- Stale Health Connect snapshots remain visible as evidence but are ignored by state rules.
- State context now exposes signal freshness rows for manual check-ins, daily notes, step counter, usage, and Health Connect.
- Why This State now includes a Signal freshness section.
- Launcher mode can show signal freshness when the launcher-layer evidence box is present.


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
