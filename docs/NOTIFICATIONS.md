# Gentle Local Reminders

Field Compass now supports optional local reminders.

## Principles

- Reminders are opt-in.
- No cloud service is used.
- No account is required.
- No Firebase Cloud Messaging is used.
- The reminder text is generated locally from current check-ins, daily note, and StateEngine output.
- Reminders are quiet for 90 minutes after a doorway is marked done.

## Implementation

Files:

- `ReminderStore.java`
- `ReminderScheduler.java`
- `ReminderReceiver.java`
- `NotificationHelper.java`

Manifest additions:

- `POST_NOTIFICATIONS`
- `RECEIVE_BOOT_COMPLETED`
- `ReminderReceiver`

Scheduling:

- Uses `AlarmManager.setInexactRepeating`.
- First reminder is roughly one hour after enabling.
- Repeats roughly every two hours.
- Re-schedules after boot if reminders are still enabled.

Debugging:

- Use the "Send test reminder" button inside the app.
- On Android 13+, notification permission must be allowed.
- If reminders are enabled but no notification appears, check system notification settings for Field Compass.
