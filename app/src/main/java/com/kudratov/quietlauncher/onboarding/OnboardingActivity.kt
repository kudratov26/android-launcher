package com.kudratov.quietlauncher.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.kudratov.quietlauncher.data.LauncherApp
import com.kudratov.quietlauncher.gestures.GestureSettingsActivity
import com.kudratov.quietlauncher.hyperos.HyperOsSupport
import com.kudratov.quietlauncher.settings.requestDefaultLauncher
import com.kudratov.quietlauncher.ui.theme.LauncherTheme
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme
import kotlinx.coroutines.launch

/**
 * First-run flow: welcome, pick the home app, explain the HyperOS gesture
 * limitation (Xiaomi devices only), then done.
 *
 * The HyperOS page is the honest centre of it: it says the system will not
 * give a third-party launcher gesture navigation, and offers the two real
 * workarounds (the accessibility companion and the ADB-granted navbar toggle)
 * instead of pretending a checkbox fixes it.
 *
 * The "seen" flag is stored in DataStore and only set when the flow finishes,
 * so backing out shows it again next time.
 */
class OnboardingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesRepository = (application as LauncherApp).preferencesRepository

        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    OnboardingFlow(
                        isXiaomiDevice = HyperOsSupport.isXiaomiDevice(),
                        onRequestHomeRole = { requestDefaultLauncher(this@OnboardingActivity) },
                        onOpenNavigationSettings = {
                            HyperOsSupport.openNavigationSettings(this@OnboardingActivity)
                        },
                        onOpenGestureSettings = {
                            startActivity(
                                Intent(
                                    this@OnboardingActivity,
                                    GestureSettingsActivity::class.java,
                                ),
                            )
                        },
                        onFinished = {
                            lifecycleScope.launch {
                                preferencesRepository.setOnboardingCompleted(true)
                                finish()
                            }
                        },
                        onDismiss = { finish() },
                    )
                }
            }
        }
    }
}

/** One page of the flow. Which pages appear depends on the device. */
private enum class OnboardingStep { WELCOME, HOME_APP, HYPEROS_GESTURES, DONE }

@Composable
private fun OnboardingFlow(
    isXiaomiDevice: Boolean,
    onRequestHomeRole: () -> Unit,
    onOpenNavigationSettings: () -> Unit,
    onOpenGestureSettings: () -> Unit,
    onFinished: () -> Unit,
    onDismiss: () -> Unit,
) {
    val steps = remember(isXiaomiDevice) {
        buildList {
            add(OnboardingStep.WELCOME)
            add(OnboardingStep.HOME_APP)
            if (isXiaomiDevice) add(OnboardingStep.HYPEROS_GESTURES)
            add(OnboardingStep.DONE)
        }
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(0, steps.lastIndex)]

    BackHandler {
        if (index > 0) index-- else onDismiss()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        when (step) {
            OnboardingStep.WELCOME -> Page(
                title = "Quiet Launcher",
                body = "A calm, text-first home screen: your essentials, a search field " +
                    "and a drawer. No feed, no ads, no icons fighting for attention.",
                primaryLabel = "Continue",
                onPrimary = { index++ },
            )

            OnboardingStep.HOME_APP -> Page(
                title = "Make it your home app",
                body = "Android needs a default home app before Quiet Launcher can replace " +
                    "your launcher. The system will ask you to confirm the choice.",
                primaryLabel = "Set as home app",
                onPrimary = onRequestHomeRole,
                secondaryLabel = "Continue",
                onSecondary = { index++ },
            )

            OnboardingStep.HYPEROS_GESTURES -> Page(
                title = "Gestures on HyperOS",
                body = "HyperOS keeps gesture navigation and Recents inside its own " +
                    "launcher. Once a third-party launcher is the home app, the system " +
                    "switches to the 3-button bar and refuses to re-enable gestures. " +
                    "That is a system restriction, not a bug, and no app can turn " +
                    "Xiaomi's gesture engine back on.\n\n" +
                    "Two honest workarounds:\n" +
                    "  •  The gesture companion: an accessibility service that turns edge " +
                    "swipes into Back, Home and Recents.\n" +
                    "  •  Hide the button bar: needs a one-time ADB permission " +
                    "(WRITE_SECURE_SETTINGS).\n\n" +
                    "Both live in Settings → Gesture navigation and are off by default.",
                primaryLabel = "Set up the gesture companion",
                onPrimary = onOpenGestureSettings,
                secondaryLabel = "Open navigation settings",
                onSecondary = onOpenNavigationSettings,
                tertiaryLabel = "Skip for now",
                onTertiary = { index++ },
            )

            OnboardingStep.DONE -> Page(
                title = "You're set",
                body = "You can revisit the gesture companion and the navigation bar " +
                    "options any time from Settings.",
                primaryLabel = "Done",
                onPrimary = onFinished,
            )
        }
    }
}

@Composable
private fun Page(
    title: String,
    body: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    tertiaryLabel: String? = null,
    onTertiary: (() -> Unit)? = null,
) {
    Text(
        text = title,
        style = LauncherTheme.typography.title,
        color = LauncherTheme.colors.onBackground,
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = body,
        style = LauncherTheme.typography.body,
        color = LauncherTheme.colors.muted,
    )

    Spacer(modifier = Modifier.height(32.dp))

    Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth()) {
        Text(primaryLabel)
    }

    if (secondaryLabel != null && onSecondary != null) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onSecondary, modifier = Modifier.fillMaxWidth()) {
            Text(secondaryLabel)
        }
    }

    if (tertiaryLabel != null && onTertiary != null) {
        Spacer(modifier = Modifier.height(4.dp))
        TextButton(onClick = onTertiary, modifier = Modifier.fillMaxWidth()) {
            Text(tertiaryLabel)
        }
    }
}
