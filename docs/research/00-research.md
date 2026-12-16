# Research digest

This document captures the research that shaped Quiet Launcher's design direction, the HyperOS gesture-navigation problem, and the planned workarounds.

## Fewer Launcher

**Package:** `com.alisrc.fewer`  
**Play Store:** https://play.google.com/store/apps/details?id=com.alisrc.fewer

Fewer Launcher is a deliberately quiet home screen. Its core ideas:

- **Pickup count** — shows how many times you've picked up the phone, including "empty" pickups (where you didn't actually use it). This builds awareness without judgment.
- **One-sentence daily intention** — a single line you write each morning, visible on the home screen. Keeps you anchored to what matters.
- **Six tools actually used** — the home screen shows at most six apps you genuinely use, not every app you've ever installed. Reduces visual noise.
- **No widgets, notification dots, wallpaper or icons** — the home is text-first and calm. No badges, no eye-catching graphics.
- **Pull-up full app list** — swipe up to see all apps, with an alphabet index and search. The home stays minimal; the drawer handles the rest.
- **Time-sink apps get a short pause with daily budget** — when you open an app that tends to waste time (social media, news, etc.), you see a short pause screen with your daily budget for that category. Couples intention with action.
- **Day blocks change friction by time of day** — during certain hours (e.g. late at night), opening certain apps becomes harder (more taps, longer delay). Supports healthier habits.
- **All data local** — no accounts, no cloud sync, no ads. Everything stays on the device.

**Takeaway for Quiet Launcher:** the home should be quiet and text-first. A short essentials list, a clock/date, a one-line intention, and search. No widgets, no notification dots, no wallpaper. The app drawer handles the full list.

## SmarterPhone

**Package:** `co.smarterphone.launcher`  
**Play Store:** https://play.google.com/store/apps/details?id=co.smarterphone.launcher

SmarterPhone has a retro 1990s organizer look:

- **Two-tone LCD, pixel icons** — mimics early handheld organizers (e.g. Sharp Wizard, Casio) and early PDAs.
- **Up to 20 "essentials" on Home** — a slightly larger essentials list than Fewer's six, but still curated.
- **Everything else in an A-Z list behind a short keypad code** — the full app list is hidden behind a code you type. The code is shown on screen (not secret), but can be disabled if you prefer direct access.
- **Themes** — Amber, Backlight, Ice, Paper, Terminal, Color. Each theme changes the color palette and icon style.
- **Calendar/habits/notes widgets** — optional widgets for tracking habits, notes, and calendar events.
- **Pager mode during Do Not Disturb** — when DND is active, the launcher switches to a simplified "pager" mode that shows only essentials and hides distractions.
- **Light/dark/auto** — supports system light/dark themes.

**Takeaway for Quiet Launcher:** the retro LCD aesthetic is optional but appealing. A "Paper" or "Terminal" theme could work well as a later milestone. The Pager mode during DND is a good idea for reducing friction during focused work.

## HyperOS gesture restriction

Xiaomi's HyperOS (and MIUI before it) ties full-screen gesture navigation and the Recents screen to its stock **System Launcher**. When any third-party launcher becomes the default home app, HyperOS:

1. Switches to 3-button navigation automatically.
2. Blocks re-enabling gestures — you'll see a message like **"Cannot use full-screen gestures with third-party launchers"**.

This is a system restriction, not a bug. No third-party app can natively enable Xiaomi's gesture engine.

### Known workarounds

#### (a) AccessibilityService gesture companion

An **AccessibilityService** that recognises edge swipes and performs Back, Home, and Recents actions. This is the approach used by projects like HyperGesture (no root required). See the Lawnchair issue #6065 discussion below for community context.

- **Pros:** works on any HyperOS device, no root, opt-in.
- **Cons:** requires the user to grant accessibility permission, which is a sensitive permission. The service must be kept alive by the system.

#### (b) Writing Settings.Secure navigation_mode

Hiding the 3-button bar by writing `Settings.Secure navigation_mode` with `WRITE_SECURE_SETTINGS` granted through **ADB** or **Shizuku**.

- **Pros:** hides the 3-button bar cleanly.
- **Cons:** requires ADB or Shizuku setup, which is advanced. HyperOS may reset the bar after a reboot or launcher change.

#### (c) Root/Xposed modules

Modules like AnyLauncher (or similar Xposed modules) can bypass the restriction entirely.

- **Pros:** full gesture support.
- **Cons:** requires root or Xposed framework, which is not feasible for most users.

### HyperOS resets the bar

HyperOS may reset the navigation bar to 3-button mode after:
- A reboot.
- Changing the default launcher.
- A system update.

The gesture companion will need to detect these resets and re-apply the workaround (or at least notify the user).

## Sources

- Fewer Launcher Play Store: https://play.google.com/store/apps/details?id=com.alisrc.fewer
- SmarterPhone Play Store: https://play.google.com/store/apps/details?id=co.smarterphone.launcher
- HyperGesture (AccessibilityService gesture companion, community project): search "HyperGesture Xiaomi gestures" — several repos exist; the Lawnchair issue below discusses the approach.
- AnyLauncher (root/Xposed module, community project): search "AnyLauncher Xiaomi" — repos exist for bypassing the launcher restriction with root.
- Lawnchair issue #6065 (discusses HyperOS gesture restriction and third-party launcher workarounds): https://github.com/LawnchairLauncher/lawnchair/issues/6065