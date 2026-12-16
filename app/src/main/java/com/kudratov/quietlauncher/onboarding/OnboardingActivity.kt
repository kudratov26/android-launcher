package com.kudratov.quietlauncher.onboarding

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme

/**
 * First-run onboarding stub. Explains the HyperOS gesture-navigation
 * limitation and the planned gesture companion. A real onboarding flow will
 * replace this stub in a later milestone.
 */
class OnboardingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    OnboardingContent(onDismiss = { finish() })
                }
            }
        }
    }
}

@Composable
private fun OnboardingContent(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "About gesture navigation on HyperOS",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = ONBOARDING_BODY,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
            Text("Got it")
        }
    }
}

private const val ONBOARDING_BODY = """
Quiet Launcher is a third-party home app. On Xiaomi HyperOS devices, the
system ties full-screen gesture navigation and the Recents screen to the
stock System Launcher. When you set a third-party launcher as the default
home app, HyperOS switches to 3-button navigation and blocks re-enabling
gestures — you may see a message like "Cannot use full-screen gestures with
third-party launchers".

This is a system restriction, not a bug in Quiet Launcher. No third-party
app can natively enable Xiaomi's gesture engine.

Planned workarounds:
  • A gesture companion using an AccessibilityService that recognises edge
    swipes and performs Back, Home, and Recents (the HyperGesture approach,
    no root required).
  • Hiding the 3-button bar by writing Settings.Secure navigation_mode with
    WRITE_SECURE_SETTINGS granted through ADB or Shizuku.
  • Root or Xposed modules such as AnyLauncher (advanced users only).

Note: HyperOS may reset the navigation bar after a reboot or when you change
the default launcher. The gesture companion will be opt-in and clearly
labelled. No accessibility service is installed yet.
"""