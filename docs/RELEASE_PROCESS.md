# Release Process

Field Compass currently uses Git tags and GitHub prereleases for alpha checkpoints.

## Before tagging

Confirm a clean tree:

```bash
git status
```

Build:

```bash
./gradlew clean assembleDebug
```

Install and test:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Merge branch

Example:

```bash
git switch main
git pull --ff-only
git merge --no-ff work/example-branch -m "Merge example alpha checkpoint"
```

## Tag

Example:

```bash
git tag -a v0.5-alpha.8 -m "v0.5-alpha.8 — Public repo polish"
git push origin main
git push origin v0.5-alpha.8
```

## Create GitHub prerelease

Example:

```bash
gh release create v0.5-alpha.8 \
  --repo Yearbook-enzyme/field-compass \
  --prerelease \
  --title "v0.5-alpha.8 — Public repo polish" \
  --notes "Improves public documentation, privacy/safety notes, architecture docs, development setup, release process, issue templates, and repository legibility."
```

## Rule

Only tag after:

- build passes,
- APK installs,
- core surfaces still open,
- release notes match actual behavior.
