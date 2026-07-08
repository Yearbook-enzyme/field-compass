# Contributing

Field Compass is early alpha.

Contributions are welcome later, but the project direction is still forming.

## Project values

Please preserve these principles:

- local-first,
- evidence-first,
- no hidden scoring,
- no screen-time shame,
- no medical diagnosis,
- user remains the final judge,
- small reversible doorways,
- stale data should not steer current rules.

## Good contribution areas

Good early contributions would include:

- documentation improvements,
- privacy review,
- Android compatibility fixes,
- clearer evidence display,
- small UI polish,
- safer launcher fallback behavior,
- tests for stores/rules,
- accessibility improvements.

## Avoid

Please avoid changes that:

- add cloud sync without a privacy design,
- add analytics by default,
- create hidden productivity scores,
- frame the user as failing,
- make launcher mode hard to escape,
- use passive data without showing evidence/freshness,
- turn health signals into diagnosis.

## Development loop

```bash
./gradlew clean assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Test on-device before proposing behavior changes.
