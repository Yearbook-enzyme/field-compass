# ADB Testing

## USB ADB reconnect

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

## Build and install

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

## Quick Settings tile test

1. Swipe down Quick Settings.
2. Tap edit.
3. Add Field Compass.
4. Tap the tile.
5. App should open.
6. Tile subtitle should show the current state on supported Android versions.

## Boot/package-replace test

After installing a new build:

```bash
adb shell am broadcast -a android.intent.action.MY_PACKAGE_REPLACED -p org.fieldcompass.app
```

Then open the app and check local history for the system event.
