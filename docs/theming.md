# Theming

Quiet Launcher ships two themes, both switchable at runtime and persisted in
DataStore:

| Theme | Character |
| --- | --- |
| **Quiet** (default) | Warm near-monochrome paper tones, large light clock, generous whitespace, text-first lists. |
| **Retro LCD** | Two-tone display (green phosphor or amber), monospace type, square frames and a faint scanline/grid texture. |

Light, dark and follow-system modes apply to both. The Retro theme's "light"
variant is a backlit pale LCD rather than a generic Material inversion.

## Where it lives

```
ui/theme/
  ThemeTokens.kt   semantic tokens + CompositionLocals + LauncherTheme accessor
  ThemeSpec.kt     resolved theme, pure resolveThemeSpec(), Material 3 mapping
  QuietTheme.kt    the Quiet palette and type
  RetroTheme.kt    the Retro LCD palettes and type
  LcdTexture.kt    the scanline/grid canvas for Retro
  ThemeViewModel.kt  reads/writes theme preferences
  Theme.kt         LauncherTheme() and the preference-aware QuietLauncherTheme()
```

Screens never hard-code colours. They read:

```kotlin
val colors = LauncherTheme.colors
val typography = LauncherTheme.typography
val spacing = LauncherTheme.spacing
val shapes = LauncherTheme.shapes
```

`QuietLauncherTheme()` wraps `LauncherTheme()` and reads the stored
preferences; every activity uses it, so a theme change in Settings re-themes
the screen immediately.

## Tokens

`LauncherColors` is the semantic palette: `background`, `onBackground`,
`muted`, `accent`, `onAccent`, `surface`, `surfaceVariant`, `onSurface`,
`outline` and `glow` (used by the LCD texture).

`LauncherTypography` names only the styles the launcher uses: `clock`,
`title`, `section`, `body`, `listItem`, `caption`.

`LauncherSpacing` holds the layout rhythm (`screenHorizontal`, `screenVertical`,
`sectionGap`, `itemGap`). `LauncherShapes` holds the button, field and sheet
corner treatments; Retro squares them off.

`ThemeSpec` also maps the tokens onto a Material 3 `ColorScheme`,
`Typography` and `Shapes`, so stock components (text fields, bottom sheets,
buttons, switches) match the theme without per-call styling.

## Adding a theme

1. Add an entry to `LauncherThemeId` in `data/ThemePreferences.kt` (it is
   stored by name, so no migration is needed).
2. Create a `ThemeSpec` for it, either as an object in `ui/theme` (like
   `QuietThemeSpec`) or a function if it has palette variants.
3. Handle the new entry in `resolveThemeSpec()` (`ui/theme/ThemeSpec.kt`).
4. Offer it in Settings (`settings/SettingsActivity.kt`) with a
   `SettingsChoiceRow`.
5. Add a case to `ThemeResolutionTest` so the palette wiring stays covered.

If the theme needs decoration, draw it in Compose (see `LcdTexture`) rather
than adding image assets.
