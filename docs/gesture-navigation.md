# Gesture navigation on HyperOS

Quiet Launcher is a third-party home app. On Xiaomi devices running HyperOS
(or MIUI), full-screen gesture navigation and the Recents screen are tied to
Xiaomi's stock **System Launcher**. As soon as another launcher becomes the
default home app, the system falls back to the 3-button bar and refuses to
re-enable gestures, usually with a message like *"Cannot use full-screen
gestures with third-party launchers"*.

This is a system restriction, not a bug, and no third-party app can switch
Xiaomi's native gesture engine back on. Everything in this document is a
workaround with honest limits.

## What the gesture companion does

The companion is an **opt-in AccessibilityService** that recreates the three
navigation gestures with invisible touch strips:

```
  left edge swipe right ──► BACK
  right edge swipe left ──► BACK
  bottom edge swipe up  ──► HOME
  bottom edge swipe up, hold ──► RECENTS
```

Architecture:

- `gestures/EdgeGestureClassifier.kt` — pure Kotlin, no Android imports. Turns
  a drag (start/end coordinates, edge) into a `GestureAction`. Sensitivity
  scales the minimum travel distance (96 px at 0, 32 px at 1). A back swipe
  must point towards the screen centre and must not be a mostly vertical
  drag. A bottom swipe becomes recents only when the finger pauses after
  travelling up.
- `gestures/EdgeStripView.kt` — one transparent view per edge. It owns a
  `Tracker`, feeds it motion events, arms the hold timer for recents, and
  reports committed actions.
- `gestures/GestureAccessibilityService.kt` — adds three
  `TYPE_ACCESSIBILITY_OVERLAY` windows (left, right, bottom) through
  `WindowManager`, performs `performGlobalAction(BACK/HOME/RECENTS)`, vibrates
  briefly when haptics are on, and rebuilds the strips when the settings
  change. Strips are removed in `onUnbind`/`onDestroy`.

The overlay windows are:

- narrow (8–24 dp, default 16 dp), non-focusable, not touch-modal;
- laid out inside the content area, so they never cover the status bar or the
  navigation buttons;
- rebuilt from DataStore preferences (`GesturePreferences`) whenever the
  settings change;
- absent entirely when the companion is off.

The bottom strip is the only place a hold timer runs. The timer re-arms after
every move, so "swipe up, then stop" opens recents while a quick flick goes
home.

## Privacy

The service is deliberately narrow:

- `canRetrieveWindowContent="false"` and `onAccessibilityEvent` is empty: it
  never reads what is on screen, text, or notifications.
- No `flagRequestFilterKeyEvents`: it never sees key presses.
- No network permission, no analytics, no logging of user content. Settings
  stay in the app's own DataStore.
- The only output is a global navigation action and an optional 12 ms
  vibration.

Granting accessibility is still a sensitive permission: the user should only
enable it for an app they trust. The service config and the manifest are the
auditable proof of what this one asks for.

## Permissions

| Permission | Why | How it is granted |
| --- | --- | --- |
| `BIND_ACCESSIBILITY_SERVICE` | Lets the system bind the companion | User toggles it in system accessibility settings |
| `VIBRATE` | Optional haptic tick | Normal permission, automatic |
| `RECEIVE_BOOT_COMPLETED` | Re-apply the hidden bar after reboot | Normal permission, automatic |
| `WRITE_SECURE_SETTINGS` | Hide the 3-button bar | One-time ADB (or Shizuku) grant only |

There is no `INTERNET` permission.

## Hiding the navigation bar

`gestures/NavBarHelper.kt` writes the same settings the system UI reads:

- `Settings.Secure navigation_mode` (`0` = 3-button, `2` = gestural)
- `Settings.Global force_fsg_nav_bar` (Xiaomi's full-screen gesture flag)

When the toggle is turned off, both are written back to 3-button mode.

Without `WRITE_SECURE_SETTINGS`, the settings screen shows the exact one-time
command instead:

```sh
adb shell pm grant com.kudratov.quietlauncher android.permission.WRITE_SECURE_SETTINGS
```

Optionally, the gestural SystemUI overlay can be selected too (this needs
shell UID, so the app can only display the command):

```sh
adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.gestural
```

`NavBarBootReceiver` re-applies the hidden bar on `BOOT_COMPLETED`, because
HyperOS resets it on reboot, launcher change and system update. It only does
so when the user kept the toggle on **and** the companion is enabled, so a
missing accessibility service can never leave the device without buttons.

**Shizuku** is the planned future option: it would let users run the same two
commands from the phone without a cable. Not implemented yet.

Honest limit: this hides the bar. It does not restore Xiaomi's gesture
animations, its Recents provider, or the stock launcher's gesture engine.

## Risks and caveats

- **Battery optimisation / OEM killing.** HyperOS may kill background services
  aggressively. If the accessibility service is killed, the strips disappear
  (gestures stop); if the bar was hidden, buttons are gone too until the
  service returns or the user restores the bar. The app gates the hide toggle
  behind "companion on + service enabled" but cannot guarantee the service
  survives.
- **Edge touches.** Any app that puts controls at the very edge of the screen
  can lose those touches to the strip. Width is configurable down to 8 dp and
  the companion can be switched off at any time.
- **Bottom strip vs. keyboard.** The strip sits above the navigation bar and
  intercepts swipes in a narrow band, which can include the bottom row of a
  keyboard. Keep the strip narrow or disable the companion while typing if it
  gets in the way.
- **Accessibility trust.** The permission is powerful by design; only the
  narrow configuration described above is used.
- **Restricted settings.** On Android 13+, sideloaded apps cannot enable
  accessibility until the user allows restricted settings (App info → ⋮ →
  Allow restricted settings). The settings screen explains this.
- **Not root.** Root/Xposed modules such as AnyLauncher can bypass the
  restriction entirely; this app deliberately does not require root.

## Verification

- `./gradlew testDebugUnitTest` covers `EdgeGestureClassifier`: direction
  checks per edge, vertical-drag rejection, sensitivity thresholds, home vs.
  recents, hold detection, reset and cancel.
- `./gradlew assembleDebug` and `./gradlew lint` must pass.
- **Not verified on a real device in this session:** the overlay windows on
  HyperOS 2 / Android 15, whether the system keeps the service alive, whether
  `navigation_mode` writes stick on a given HyperOS build, and how the strips
  feel against the 3-button bar. Those need the Redmi Note 13 4G.

## Follow-ups

- Shizuku integration for the navbar commands.
- Detect a nav-bar reset (launcher change / reboot) and notify the user.
- Optional per-edge toggles and a "test gestures" preview.
- Coordinate with the app-drawer gesture (bottom corner swipe → drawer).
