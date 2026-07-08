# v0.4-alpha.2 Patch

This patch bundles the next five practical changes.

## Included

1. Rule tuning controls
2. Custom hint picker buttons
3. Notification action buttons
4. Deep links / automation intents
5. Health Connect foundation

## Rule tuning controls

Settings now include:

- step movement threshold
- usage input-saturation threshold
- rule debug show/hide
- reset rule tuning

## Custom hint picker

Custom check-ins still support text entry, but now also include hint buttons:

- none
- fuel
- movement
- rest
- input
- avoidance
- clarity
- social
- environment
- body

## Notification actions

Gentle reminder notifications now include action buttons:

- Ate
- Moved
- Done
- Reduce input

## Deep links

Supported deep links:

- `fieldcompass://open`
- `fieldcompass://checkin/ate`
- `fieldcompass://checkin/moved`
- `fieldcompass://checkin/rest`
- `fieldcompass://checkin/clear`
- `fieldcompass://doorway/done`
- `fieldcompass://signal/input`
- `fieldcompass://signal/avoidance`
- `fieldcompass://health/open`

## Health Connect foundation

This patch intentionally does not add Health Connect data reads yet.

It adds:

- Health Connect foundation enable/disable state
- button to open Health Connect settings/app details
- backup/export support for Health Connect foundation prefs
- documentation boundary for future reads

Future Health Connect reads should be added after this patch is stable.
