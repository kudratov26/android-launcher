# Roadmap

This document outlines the milestones and feature list for Quiet Launcher.

## Milestone 0 — Foundation (current)

**Goal:** scaffold a buildable Android app with a minimal launcher skeleton and documentation.

- [x] Project scaffold with Gradle, Compose, and version catalog.
- [x] MainActivity with MAIN + HOME + DEFAULT intent filter.
- [x] Compose home screen: large clock + date, essentials placeholder, search field stub, bottom hint.
- [x] App repository reading launchable apps from PackageManager (with `<queries>` in manifest), exposed as StateFlow.
- [x] HyperOsSupport utility: detects Xiaomi/Redmi/Poco, opens system navigation settings.
- [x] Onboarding stub explaining the HyperOS gesture limitation.
- [x] Settings stub with default-launcher role request (RoleManager on Q+, intent fallback).
- [x] Documentation: README, research digest, roadmap, branch model.

## Milestone 1 — MVP

**Goal:** a usable launcher with a curated essentials list, app drawer, and search.

### Features

- **Essentials list** — user can pick up to 6 apps to show on the home screen (Fewer-inspired). Persisted locally.
- **App drawer** — pull-up full app list with alphabet index and search.
- **Search** — type to filter the app list; launch results inline.
- **One-line intention** — a text field on the home screen where the user writes a single sentence each morning. Persisted locally.
- **Settings screen** — preferences for essentials list, theme, and day blocks (stub for now).

### Branches

- `milestone/1-mvp` — integration branch.
- `feat/launcher-home` — home screen enhancements (essentials list, intention line).
- `feat/app-drawer-search` — app drawer with alphabet index and search.
- `feat/settings` — settings screen with essentials picker and preferences.

## Milestone 2 — Gesture companion

**Goal:** provide a gesture companion for HyperOS devices using an AccessibilityService.

### Features

- **Gesture companion service** — an AccessibilityService that recognises edge swipes and performs Back, Home, and Recents (the HyperGesture approach, no root).
- **Onboarding flow** — explains the gesture limitation, guides the user to enable the accessibility service, and shows a preview of the gestures.
- **Settings integration** — toggle for the gesture companion, sensitivity settings, and a "test gestures" screen.
- **Reset detection** — detects when HyperOS resets the navigation bar (after reboot or launcher change) and notifies the user.

### Branches

- `milestone/2-gesture` — integration branch.
- `feat/gesture-navigation` — AccessibilityService gesture companion.

## Milestone 3 — Retro theme

**Goal:** add an optional retro LCD theme (SmarterPhone-inspired).

### Features

- **Themes** — Amber, Backlight, Ice, Paper, Terminal, Color (SmarterPhone-inspired). Each theme changes the color palette and icon style.
- **Retro LCD look** — two-tone LCD, pixel icons (optional).
- **Theme picker** — settings screen to choose a theme.
- **Light/dark/auto** — respects system theme, with manual override.

### Branches

- `milestone/3-retro` — integration branch.
- `feat/retro-theme` — retro LCD theme and theme picker.

## Milestone 4 — Time-sink awareness

**Goal:** add time-sink app detection and daily budgets (Fewer-inspired).

### Features

- **Time-sink app detection** — identifies apps that tend to waste time (social media, news, etc.) based on user selection or heuristics.
- **Daily budget** — user sets a daily time budget for time-sink categories.
- **Pause screen** — when opening a time-sink app, shows a short pause screen with the daily budget remaining.
- **Day blocks** — during certain hours (e.g. late at night), opening certain apps becomes harder (more taps, longer delay).

### Branches

- `milestone/4-time-sink` — integration branch.
- `feat/time-sink` — time-sink detection, budgets, and pause screen.
- `feat/day-blocks` — day blocks and friction by time of day.

## Milestone 5 — Polish and release

**Goal:** polish the UI, add final touches, and prepare for release.

### Features

- **Pickup count** — shows how many times the phone has been picked up (including empty pickups).
- **Pager mode during Do Not Disturb** — when DND is active, switches to a simplified "pager" mode that shows only essentials.
- **Calendar/habits/notes widgets** — optional widgets for tracking habits, notes, and calendar events.
- **Accessibility audit** — ensures the launcher is accessible (TalkBack, large text, high contrast).
- **Performance audit** — ensures the launcher is fast and responsive.
- **Play Store listing** — screenshots, description, and privacy policy.

### Branches

- `milestone/5-polish` — integration branch.
- `feat/pickup-count` — pickup count feature.
- `feat/pager-mode` — Pager mode during DND.
- `feat/widgets` — calendar/habits/notes widgets.

## Feature list (summary)

- Essentials list (up to 6 apps)
- App drawer with alphabet index and search
- One-line daily intention
- Gesture companion for HyperOS (AccessibilityService)
- Retro LCD themes (Amber, Backlight, Ice, Paper, Terminal, Color)
- Time-sink app detection and daily budgets
- Day blocks (friction by time of day)
- Pickup count
- Pager mode during Do Not Disturb
- Calendar/habits/notes widgets
- Light/dark/auto themes
- All data local (no accounts, no cloud, no ads)