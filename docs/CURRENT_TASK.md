# Current Task

v0.4-alpha.2 adds rule tuning, hint buttons, notification actions, deep links, and Health Connect foundation.

Current state:

- Android app builds and installs.
- Rule registry architecture exists.
- Rule debug can be shown/hidden.
- Step movement threshold is user-tunable.
- Usage input-saturation threshold is user-tunable.
- Custom check-ins have state-hint picker buttons.
- Reminder notifications include action buttons.
- Deep links support basic check-ins and doorway completion.
- Health Connect foundation state exists, but data reads are not implemented yet.
- JSON backup schema is v4 and includes Health Connect foundation prefs.
- No network, account, Firebase, or proprietary analytics.

Next implementation target:

After testing v0.4-alpha.2, tag and release it.

Then choose between:

1. actual Health Connect read dependency and permission flow
2. Quick Settings tile
3. structured event history
4. compact UI that actually hides advanced sections
5. launcher/ambient background architecture planning

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
