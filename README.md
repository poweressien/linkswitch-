# LinkSnatch
Reconnects a Bluetooth device you've **already paired** — even while it's currently
connected to another phone. Tap it, confirm, it switches over.

## Setup (one time, needs a PC)
1. Pair the device normally in Android's Bluetooth settings first.
2. Push this folder to a GitHub repo, open **Actions → Build APK**, download
   `LinkSnatch-apk`, install it on the phone.
3. Turn on **Developer options → USB debugging**, plug the phone into a PC
   that has [adb](https://developer.android.com/tools/adb) installed, then run:
   ```
   adb shell pm grant ng.poweressien.linksnatch android.permission.BLUETOOTH_PRIVILEGED
   ```
4. Unplug. Reopen LinkSnatch — it's unlocked for good, this survives reboots
   and you never need the PC again unless you reinstall the app.
5. Tap a device in the list, confirm, done.

## Why this is needed (read once)
Android hides the "connect to an already-paired device" button from normal
apps — it needs the signature permission `BLUETOOTH_PRIVILEGED`, which only
system apps get automatically. adb is allowed to grant any permission an app
declares, signature-level included — that's intentional, it's how Android's
own testing tools work. This app leans on that one door; there's no way
around it from inside the app alone.

## Limits — know these before you rely on it
- Only works on devices already **paired** to this phone. Can't pair a new
  device or bypass anyone's security.
- Only forces a switch on profiles that allow one active phone at a time
  (most audio speakers, earbuds, HID devices). True multipoint devices may
  keep both connections.
- Relies on an Android internal method (`connect()`) that's deliberately
  undocumented. Stable across AOSP for years, but heavily modified OEM
  stacks (Samsung/Xiaomi) can behave differently — test on your actual phone.

## Status
v0.2: dropped Shizuku, now just the one adb command. Profile-selection logic
is unit-tested; the full app has not yet been compiled or run on a device.
# linkswitch-
# linkswitch-
