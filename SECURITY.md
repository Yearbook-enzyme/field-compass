# Security

Field Compass is early alpha.

## Reporting issues

For now, please open a GitHub issue for security/privacy concerns unless the repository later adds a private reporting channel.

## Sensitive areas

Important areas to review:

- Health Connect permissions,
- package usage stats,
- local event history,
- launcher mode escape hatches,
- exported activities/receivers,
- deep links,
- backup behavior,
- accidental logging of personal data.

## Current stance

Field Compass should avoid collecting more data than needed.

When it does store local state, the UI should make that state understandable and correctable.
