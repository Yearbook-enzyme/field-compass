# ADB Testing

## USB ADB reconnect

Run:

```bash
adb kill-server
adb start-server
adb devices
```

If the device appears as `unauthorized`:

1. Unlock the phone.
2. Check for the USB debugging authorization prompt.
3. Accept it.
4. If no prompt appears, revoke USB debugging authorizations on the phone.
5. Unplug/replug USB.
6. Run `adb devices` again.

## Install

```bash
cd ~/projects/field-compass
just android-build
./gradlew installDebug
just android-open
```

## Deep link tests

```bash
adb shell am start -a android.intent.action.VIEW -d 'fieldcompass://checkin/ate'
adb shell am start -a android.intent.action.VIEW -d 'fieldcompass://checkin/moved'
adb shell am start -a android.intent.action.VIEW -d 'fieldcompass://doorway/done'
adb shell am start -a android.intent.action.VIEW -d 'fieldcompass://signal/input'
```

## Notification action test

1. Open Field Compass.
2. Enable reminders.
3. Tap Send test reminder.
4. Pull notification shade.
5. Tap Ate, Moved, Done, or Reduce input.
6. Reopen app and verify local history/widget changed.
