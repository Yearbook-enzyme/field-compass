# Android Architecture

## First build target

A normal Android app, not a launcher.

## Suggested stack

- Kotlin
- Jetpack Compose
- Room or SQLite
- local-first storage
- Android app widget
- no cloud account
- no Firebase
- no proprietary analytics

## Modules eventually

- app
- core-state-engine
- core-data
- android-integrations
- widget
- launcher later

## Core architecture rule

The state engine should be portable and not depend directly on Android UI.

Android collects signals and displays results.

The engine converts signals into state hypotheses and doorways.
