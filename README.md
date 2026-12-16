# Quiet Launcher

A minimalist Android home-screen launcher inspired by [Fewer Launcher](https://play.google.com/store/apps/details?id=com.alisrc.fewer) and
[SmarterPhone](https://play.google.com/store/apps/details?id=co.smarterphone.launcher), with first-class handling of the
Xiaomi HyperOS gesture-navigation restriction.

> **Note:** "Quiet Launcher" is a placeholder product name. The final name will be decided later.

## Target device

- **Primary:** Redmi Note 13 4G ("sapphire"/"sapphiren"), 6.67" 1080×2400 120 Hz, HyperOS 2.2 on Android 15.
- **General:** Android 8.0+ (minSdk 26), target/compile SDK 35.

## Design inspiration

- **Fewer Launcher** — deliberately quiet home; pickup count; one-sentence daily intention; six tools actually used; no widgets, notification dots, wallpaper or icons; pull-up full app list with alphabet index and search; time-sink apps get a short pause with daily budget; day blocks change friction by time of day; all data local.
- **SmarterPhone** — retro 1990s organizer look, two-tone LCD, pixel icons, up to 20 "essentials" on Home, everything else in an A-Z list behind a short keypad code (shown, not secret, can be disabled), themes (Amber, Backlight, Ice, Paper, Terminal, Color), calendar/habits/notes widgets, Pager mode during Do Not Disturb, light/dark/auto.

## Product direction

A calm, text-first home (clock/date, a short essentials list, one-line intention, search) with an optional retro LCD theme; a built-in gesture-companion layer for HyperOS; no ads, no accounts, local data only.

## Architecture

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Build:** Gradle Kotlin DSL, version catalog (`gradle/libs.versions.toml`), Gradle wrapper 8.10.2, AGP 8.7.3
- **Structure:**
  - `app/src/main/java/com/kudratov/quietlauncher/`
    - `MainActivity.kt` — the home activity (declared with MAIN + HOME + DEFAULT)
    - `home/HomeScreen.kt` — Compose home screen (clock, essentials, search stub, hint)
    - `data/AppRepository.kt` — reads launchable apps from PackageManager, exposes as StateFlow
    - `data/LauncherViewModel.kt` — holds launcher state for the home screen
    - `hyperos/HyperOsSupport.kt` — detects Xiaomi/Redmi/Poco, opens navigation settings
    - `onboarding/OnboardingActivity.kt` — first-run stub explaining the HyperOS gesture limitation
    - `settings/SettingsActivity.kt` — settings stub with default-launcher role request
    - `ui/theme/Theme.kt` — quiet, calm Material 3 color scheme

## Build and run

1. Clone the repository.
2. Create `local.properties` in the project root with:
   ```properties
   sdk.dir=/path/to/your/Android/Sdk
   ```
3. Build the debug APK:
   ```sh
   ./gradlew assembleDebug
   ```
   The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.
4. Install on a device:
   ```sh
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
5. Press the Home button and select **Quiet Launcher** as the default home app.

## Current status

**Milestone 0 — Foundation** (this PR):
- Project scaffold with Gradle, Compose, and version catalog.
- Minimal launcher skeleton: MainActivity with HOME intent filter, Compose home screen (clock, essentials placeholder, search stub, hint).
- App repository reading launchable apps from PackageManager.
- HyperOsSupport utility for Xiaomi device detection and navigation settings.
- Onboarding stub explaining the HyperOS gesture limitation.
- Settings stub with default-launcher role request.
- Documentation: research digest, roadmap, branch model.

## Roadmap

See [docs/ROADMAP.md](docs/ROADMAP.md) for the full milestone plan.

## Branch model

- **`main`** — stable releases.
- **`milestone/*`** — integration branches for each milestone (e.g. `milestone/0-foundation`, `milestone/1-mvp`).
- **`feat/*`** — feature branches for individual tasks (e.g. `feat/launcher-home`, `feat/app-drawer-search`).
- **PRs** target the current milestone branch (or `main` for the final integration).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

TBD.

## Research

See [docs/research/00-research.md](docs/research/00-research.md) for the research digest and sources.