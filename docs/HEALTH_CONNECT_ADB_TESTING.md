# Health Connect ADB / Manual Testing

## Install

```bash
cd ~/projects/field-compass
just android-build
./gradlew installDebug
just android-open
```

## Grant Health Connect permissions

1. Open Field Compass.
2. Go to Platform Signals.
3. Tap Open Health Connect / Open Health.
4. If prompted, grant Steps and Sleep read permissions.
5. Return to Field Compass.
6. Tap Open Health Connect / Open Health again to trigger a snapshot.

## Verify

Check:

- At a Glance → Passive signals
- Platform Signals → Health Connect
- Why This State? → Evidence
- Recent Local History

Expected evidence examples:

- Health Connect steps snapshot: N steps in the last 24h.
- Health Connect sleep snapshot: N minutes across M session(s).

## Deep link

```bash
adb shell am start -a android.intent.action.VIEW -d 'fieldcompass://health/open'
```

Depending on current MainActivity route, this will use the Health Connect bridge path.
