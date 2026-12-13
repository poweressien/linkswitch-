# LinkSnatch
Lists your already-paired Bluetooth devices and jumps you straight to the
right settings screen to reconnect one — even if it's currently connected
to another phone.

## Why v0.3 looks different
v0.1/v0.2 tried to do the reconnect automatically via a hidden Android
permission. Turned out newer Android builds flat-out block that permission
from being granted to any third-party app, even through adb — "not a
changeable permission type." No workaround for that one short of root.

So v0.3 drops the automation: tap a device, it opens that device's
Bluetooth settings page, you tap **Connect** yourself. One extra tap, but
it works on every Android phone, no adb, no root, no setup at all.

## Setup
None. Install the APK, open it, tap a device.

## Status
v0.3: install-and-go, no special permissions beyond normal Bluetooth access.
Display formatting is unit-tested; not yet run on a real device.
