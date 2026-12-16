package com.kudratov.quietlauncher.settings

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.R
import com.kudratov.quietlauncher.data.InstalledApp
import com.kudratov.quietlauncher.data.LauncherViewModel
import com.kudratov.quietlauncher.gestures.GestureSettingsActivity
import com.kudratov.quietlauncher.hyperos.HyperOsSupport
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme

/**
 * Settings screen. Provides entry points to:
 *  - requesting the default-launcher role (RoleManager on Q+, intent fallback)
 *  - opening system navigation settings (HyperOS gesture limitation)
 *  - hiding and unhiding apps (hidden apps leave the home screen and drawer)
 */
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SettingsContent()
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(viewModel: LauncherViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { requestDefaultLauncher(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.set_default_home))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { HyperOsSupport.openNavigationSettings(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.open_navigation_settings))
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { context.startActivity(Intent(context, GestureSettingsActivity::class.java)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.gesture_settings_entry))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.hidden_apps_section),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.hiddenApps.isEmpty()) {
            Text(
                text = stringResource(R.string.hidden_apps_empty),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            uiState.hiddenApps.forEach { app ->
                HiddenAppRow(
                    app = app,
                    onUnhide = { viewModel.unhide(app.packageName) },
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "More preferences (retro theme, day blocks) arrive in later milestones.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(onClick = onUnhide) {
            Text(stringResource(R.string.unhide))
        }
    }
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