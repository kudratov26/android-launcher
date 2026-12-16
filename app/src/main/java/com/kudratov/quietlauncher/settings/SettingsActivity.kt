package com.kudratov.quietlauncher.settings

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.MainActivity
import com.kudratov.quietlauncher.R
import com.kudratov.quietlauncher.data.InstalledApp
import com.kudratov.quietlauncher.data.LauncherThemeId
import com.kudratov.quietlauncher.data.LauncherViewModel
import com.kudratov.quietlauncher.data.RetroPalette
import com.kudratov.quietlauncher.data.ThemeMode
import com.kudratov.quietlauncher.gestures.GestureSettingsActivity
import com.kudratov.quietlauncher.ui.theme.LauncherTheme
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme
import com.kudratov.quietlauncher.ui.theme.ThemeViewModel

/**
 * Settings: a quiet, readable surface grouped into Appearance, Home,
 * Gestures, Default launcher and About. Theme changes apply live, because the
 * theme wrapper and this screen share one [ThemeViewModel].
 */
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LauncherTheme.colors.background,
                ) {
                    SettingsContent()
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(
    viewModel: LauncherViewModel = viewModel(),
    themeViewModel: ThemeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val theme by themeViewModel.themePreferences.collectAsState()

    // The home role can change outside this screen (the user may pick another
    // launcher), so re-read it whenever Settings resumes.
    var isDefaultHome by remember { mutableStateOf(isDefaultLauncher(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultHome = isDefaultLauncher(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }

    val spacing = LauncherTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = spacing.screenHorizontal,
                vertical = spacing.screenVertical,
            ),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = LauncherTheme.typography.title,
            color = LauncherTheme.colors.onBackground,
        )

        // Appearance ------------------------------------------------------
        SettingsSection(stringResource(R.string.settings_appearance))

        Text(
            text = stringResource(R.string.settings_theme),
            style = LauncherTheme.typography.body,
            color = LauncherTheme.colors.onBackground,
        )
        SettingsChoiceRow(
            label = stringResource(R.string.theme_quiet),
            description = stringResource(R.string.theme_quiet_description),
            selected = theme.theme == LauncherThemeId.QUIET,
            onClick = { themeViewModel.setTheme(LauncherThemeId.QUIET) },
        )
        SettingsChoiceRow(
            label = stringResource(R.string.theme_retro),
            description = stringResource(R.string.theme_retro_description),
            selected = theme.theme == LauncherThemeId.RETRO,
            onClick = { themeViewModel.setTheme(LauncherThemeId.RETRO) },
        )

        if (theme.theme == LauncherThemeId.RETRO) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.settings_palette),
                style = LauncherTheme.typography.body,
                color = LauncherTheme.colors.onBackground,
            )
            SettingsChoiceRow(
                label = stringResource(R.string.palette_green),
                selected = theme.palette == RetroPalette.GREEN,
                onClick = { themeViewModel.setPalette(RetroPalette.GREEN) },
            )
            SettingsChoiceRow(
                label = stringResource(R.string.palette_amber),
                selected = theme.palette == RetroPalette.AMBER,
                onClick = { themeViewModel.setPalette(RetroPalette.AMBER) },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.settings_mode),
            style = LauncherTheme.typography.body,
            color = LauncherTheme.colors.onBackground,
        )
        SettingsChoiceRow(
            label = stringResource(R.string.mode_system),
            selected = theme.mode == ThemeMode.SYSTEM,
            onClick = { themeViewModel.setMode(ThemeMode.SYSTEM) },
        )
        SettingsChoiceRow(
            label = stringResource(R.string.mode_light),
            selected = theme.mode == ThemeMode.LIGHT,
            onClick = { themeViewModel.setMode(ThemeMode.LIGHT) },
        )
        SettingsChoiceRow(
            label = stringResource(R.string.mode_dark),
            selected = theme.mode == ThemeMode.DARK,
            onClick = { themeViewModel.setMode(ThemeMode.DARK) },
        )

        // Home ------------------------------------------------------------
        SettingsSection(stringResource(R.string.settings_home))

        SettingsRow(
            title = stringResource(R.string.settings_essentials),
            value = stringResource(R.string.settings_essentials_value),
            onClick = {
                context.startActivity(Intent(context, MainActivity::class.java))
            },
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.hidden_apps_section),
            style = LauncherTheme.typography.body,
            color = LauncherTheme.colors.onBackground,
        )
        if (uiState.hiddenApps.isEmpty()) {
            Text(
                text = stringResource(R.string.hidden_apps_empty),
                style = LauncherTheme.typography.caption,
                color = LauncherTheme.colors.muted,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        } else {
            uiState.hiddenApps.forEach { app ->
                HiddenAppRow(
                    app = app,
                    onUnhide = { viewModel.unhide(app.packageName) },
                )
            }
        }

        // Gestures --------------------------------------------------------
        SettingsSection(stringResource(R.string.settings_gestures))

        SettingsRow(
            title = stringResource(R.string.gesture_settings_entry),
            onClick = {
                context.startActivity(Intent(context, GestureSettingsActivity::class.java))
            },
        )

        // Default launcher ------------------------------------------------
        SettingsSection(stringResource(R.string.settings_default_launcher))

        Text(
            text = stringResource(
                if (isDefaultHome) {
                    R.string.default_launcher_status_default
                } else {
                    R.string.default_launcher_status_other
                },
            ),
            style = LauncherTheme.typography.caption,
            color = LauncherTheme.colors.muted,
            modifier = Modifier.padding(vertical = 4.dp),
        )
        OutlinedButton(
            onClick = { requestDefaultLauncher(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.set_default_home))
        }

        // About -----------------------------------------------------------
        SettingsSection(stringResource(R.string.settings_about))

        SettingsRow(
            title = stringResource(R.string.settings_version),
            value = versionName,
        )
        SettingsRow(title = stringResource(R.string.settings_privacy))
        Text(
            text = stringResource(R.string.settings_privacy_value),
            style = LauncherTheme.typography.caption,
            color = LauncherTheme.colors.muted,
        )
        SettingsRow(
            title = stringResource(R.string.settings_source),
            value = stringResource(R.string.settings_source_value),
            onClick = { openUrl(context, REPO_URL) },
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun HiddenAppRow(app: InstalledApp, onUnhide: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = app.label,
            style = LauncherTheme.typography.body,
            color = LauncherTheme.colors.onBackground,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(onClick = onUnhide) {
            Text(stringResource(R.string.unhide))
        }
    }
}

private const val REPO_URL = "https://github.com/kudratov26/android-launcher"

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.settings_open_failed, Toast.LENGTH_SHORT).show()
    }
}

/**
 * True when this app currently holds the HOME role. On Android 10+ that is the
 * role manager's answer; older versions are checked by resolving the HOME
 * intent.
 */
internal fun isDefaultLauncher(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
            return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        }
    }

    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(homeIntent, 0)
    return resolved?.activityInfo?.packageName == context.packageName
}

/**
 * Requests the default-launcher role. On Android 10+ this uses RoleManager;
 * on older versions it falls back to the HOME chooser intent.
 */
internal fun requestDefaultLauncher(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager?.isRoleAvailable(RoleManager.ROLE_HOME) == true &&
            !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        ) {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            context.startActivity(intent)
            return
        }
    }

    // Fallback: open the home-app chooser.
    val homeIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(homeIntent)
}
