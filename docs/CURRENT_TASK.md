# Current Task

v0.5-alpha.1 starts Health Connect read architecture, Quick Settings tile action cycling, and launcher mode prototype.

Current state:

- Android app builds and installs.
- Quick Settings tile cycles actions.
- LauncherActivity is registered as a HOME activity.
- Health Connect read plan exists, but full AndroidX data reads are not implemented.
- Normal app remains the control surface.
- Widget, shortcuts, reminders, notification actions, deep links, and compact mode remain.

Current limitations:

- Quick Settings tile mode is cyclic, not user-configurable in UI yet.
- Launcher mode is a prototype control screen, not a full app launcher.
- Health Connect actual reads still require the AndroidX Health Connect dependency and permission flow.
- No network, account, Firebase, or proprietary analytics.

Next implementation target:

Actual Health Connect dependency patch.

Needed:

1. Add AndroidX Health Connect client dependency.
2. Add permission contract / request flow.
3. Read steps and sleep sessions.
4. Store local health snapshots.
5. Feed snapshots into StateContext evidence.

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
