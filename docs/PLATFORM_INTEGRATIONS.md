# Platform Integrations

This patch starts low-dependency Android platform integrations before adding Health Connect.

## Step counter sensor

The app can request Activity Recognition permission and sample Android's step counter sensor.

Stored locally:

- step baseline
- last raw step-counter value
- steps since local baseline
- last sample time
- sensor availability

Notes:

- The Android step counter is cumulative since device boot while the sensor is active.
- Field Compass stores a local baseline so the value becomes "steps since baseline."
- Sampling may require walking a few steps before an event arrives.

## Usage stats

The app can open Android's Usage Access settings and sample foreground app usage over the last four hours.

Stored locally:

- total foreground minutes
- top packages summary
- last sample time

Notes:

- Usage access is manually granted by the user in Android settings.
- The app does not upload usage data.
- Usage data is only summarized locally.

## Health Connect boundary

Health Connect should come after the platform integrations are stable because it adds Jetpack dependencies and a more complex permission flow.

Potential future Health Connect data:

- steps over time
- sleep sessions
- heart rate
- exercise sessions

Any Health Connect integration must preserve Field Compass rules:

- explainable signal use
- no medical diagnosis
- no universal score
- no shame language
- missing data visible
