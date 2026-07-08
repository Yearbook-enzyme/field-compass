# Field Compass

Field Compass is a local-first Android app and optional launcher layer that turns personal signals into grounded next actions.

It is not a screen-time shaming app, mood tracker, productivity score, or medical tool.

It is a **participation-first phone layer**.

> The phone should help the user participate in reality instead of replacing participation with passive absorption.

## Core loop

1. Sense available local signals.
2. Form a humble state hypothesis.
3. Show evidence and missing data.
4. Recommend one participatory doorway.
5. Let the user correct it.
6. Learn from what actually helped.

## Current alpha status

Field Compass is in the `v0.5` alpha line.

The current development direction is:

- manual check-ins,
- passive local signals,
- evidence-first state explanations,
- signal freshness,
- Quick Settings tile controls,
- optional launcher mode,
- local doorway feedback memory.

The app is usable as a prototype, but it is not polished enough to be treated as a dependable daily launcher yet.

## What it does

Field Compass combines manual and local passive signals into a current operating state.

Examples of manual signals:

- Ate
- Moved
- Hydrated
- Rest
- Clear
- Scattered
- Avoiding
- Too much input
- Hungry
- Overstimulated
- Understimulated
- Vague task
- Scary task
- Outside
- Clean surface
- Social contact

Examples of passive/local signals:

- Android step counter
- Health Connect steps
- Health Connect sleep
- Android foreground app usage
- usage freshness
- Health Connect freshness
- manual check-in freshness
- daily note freshness

The app then shows:

- current operating state,
- confidence,
- rule reason,
- evidence,
- missing data,
- signal freshness,
- a suggested doorway,
- local history.

## Operating states

The rule engine can produce states such as:

- Rest Is Legitimate
- Low Fuel Possible
- Input Saturation
- Avoidance Loop
- Movement Debt Possible
- Good Launch Window
- Stable Base
- Manual Compass Active

These are not diagnoses. They are lightweight local hypotheses intended to help the user choose one next grounded action.

## Doorways

A doorway is a small participatory action.

Examples:

- Walk 8 minutes
- Eat dense food
- Drink water
- Clean one visible surface
- Write the next physical action
- Message one person
- Open project for 10 minutes
- Rest intentionally
- Reduce input
- Prepare tomorrow's first object

Field Compass can remember doorway feedback locally:

- Helped
- Neutral
- Wrong doorway
- Too big
- Too small

That feedback can gently change later doorway suggestions.

## Surfaces

Field Compass currently has several app surfaces:

- main Android app,
- optional launcher mode,
- Quick Settings tile,
- home-screen widget,
- reminder actions,
- deep links,
- boot/package restore handling.

## Privacy model

Field Compass is designed to be local-first.

At this stage:

- no account is required,
- no cloud sync is used,
- no server is needed,
- local state is stored on-device,
- passive signals are optional,
- sensitive integrations are presented as evidence and missing data, not hidden judgments.

See [PRIVACY.md](PRIVACY.md) for the fuller privacy model.

## Safety boundary

Field Compass is not medical, psychiatric, productivity, or life-coaching authority software.

It should not decide what is true about the user.

It should help the user ask:

> What is reality asking for, and what is one small aligned action?

See [docs/SAFETY.md](docs/SAFETY.md).

## Build from source

This project currently builds as a standard Android Gradle project.

```bash
git clone https://github.com/Yearbook-enzyme/field-compass.git
cd field-compass
./gradlew clean assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Development docs

- [Architecture](docs/ARCHITECTURE.md)
- [Development setup](docs/DEVELOPMENT.md)
- [Release process](docs/RELEASE_PROCESS.md)
- [v0.5 alpha notes](docs/versions/v0.5-alpha.md)
- [Roadmap](ROADMAP.md)
- [Changelog](CHANGELOG.md)
- [Privacy](PRIVACY.md)
- [Safety](docs/SAFETY.md)

## Screenshots

Screenshots are not checked in yet.

See [docs/screenshots/README.md](docs/screenshots/README.md) for the planned screenshot set.

## License

No explicit open-source license has been selected yet.

Until a license is added, the code is publicly visible but not automatically granted for reuse, redistribution, or derivative work.

See [docs/LICENSE_DECISION.md](docs/LICENSE_DECISION.md).
