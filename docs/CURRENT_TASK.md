# Current Task

v0.5-alpha.2 adds first real Health Connect snapshot support.

Current state:

- Android app builds and installs.
- Health Connect read permissions for steps and sleep are declared.
- Health permissions rationale activity exists.
- Android 14+ framework HealthConnectManager path exists.
- App samples:
  - aggregated steps over last 24h
  - raw sleep sessions over last 36h
- Health snapshot is stored locally.
- Health snapshot appears in Health Connect summary.
- Health snapshot feeds passive evidence.
- Health steps can satisfy movement.
- Short sleep snapshot can request rest.
- JSON backup schema is v5 and includes health snapshot prefs.

Current limitations:

- AndroidX Health Connect dependency is not added yet.
- Android 13 and below are not supported for actual reads by this framework path.
- No background health reads.
- No exercise sessions yet.
- No heart/vitals reads yet.
- No source attribution yet.

Next implementation target:

v0.5-alpha.3 should add one of:

1. exercise session reads
2. Health Connect source/device attribution
3. Health Connect AndroidX fallback for Android 13 and lower
4. a dedicated Health screen instead of piggybacking on the Open Health button
5. launcher app shortcuts / selected apps

Constraints:

- local-first
- no account
- no network requirement
- no Firebase
- no proprietary analytics
- no visible universal score
- every state resolves into a doorway
- state outputs include evidence and missing data
