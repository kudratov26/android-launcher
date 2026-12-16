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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudratov.quietlauncher.hyperos.HyperOsSupport
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme

/**
 * Settings screen stub. Provides entry points to:
 *  - requesting the default-launcher role (RoleManager on Q+, intent fallback)
 *  - opening system navigation settings (HyperOS gesture limitation)
 *  - future preferences (essentials list, theme, day blocks)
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
private fun SettingsContent() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Settings",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { requestDefaultLauncher(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Set as default home app")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { HyperOsSupport.openNavigationSettings(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Open navigation settings")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "More preferences (essentials list, retro theme, day blocks) " +
                "arrive in later milestones.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Requests the default-launcher role. On Android 10+ this uses RoleManager;
 * on older versions it falls back to the HOME chooser intent.
 */
private fun requestDefaultLauncher(context: Context) {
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