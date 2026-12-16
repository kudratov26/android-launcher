package com.kudratov.quietlauncher.gestures

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.data.PreferencesRepository
import com.kudratov.quietlauncher.hyperos.HyperOsSupport
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme

/**
 * Settings for the optional gesture companion.
 *
 * Kept quiet and text-first, like the rest of the app: a short explanation,
 * plain switches and two sliders, no dashboard cards.
 */
class GestureSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    GestureSettingsScreen()
                }
            }
        }
    }
}

@Composable
fun GestureSettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: GestureSettingsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val preferences by viewModel.gesturePreferences.collectAsState()

    // The accessibility toggle lives in system settings, so re-check it every
    // time this screen resumes rather than trusting a stale value.
    var serviceEnabled by remember {
        mutableStateOf(GestureAccessibilityService.isEnabled(context))
    }
    var buttonNavigationActive by remember {
        mutableStateOf(NavBarHelper.isButtonNavigationActive(context))
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                serviceEnabled = GestureAccessibilityService.isEnabled(context)
                buttonNavigationActive = NavBarHelper.isButtonNavigationActive(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Gesture navigation",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "HyperOS ties gesture navigation to its own launcher. With Quiet Launcher " +
                "as your home app the system falls back to the button bar. The companion " +
                "below restores Back, Home and Recents with swipes at the screen edges.",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionHeader("Gesture companion")

        SwitchRow(
            title = "Edge gesture companion",
            description = "Adds invisible touch strips on the left, right and bottom edges.",
            checked = preferences.companionEnabled,
            onCheckedChange = viewModel::setCompanionEnabled,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (serviceEnabled) {
                "Accessibility service: on"
            } else {
                "Accessibility service: off"
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { GestureAccessibilityService.openAccessibilitySettings(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Open accessibility settings")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "In the accessibility list, find Quiet Launcher gestures and switch it on. " +
                "The service only performs Back, Home and Recents; it never reads what is on " +
                "screen and never listens to key presses.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Installed from outside a store? Android 13+ hides the toggle until " +
                    "you allow restricted settings: App info → ⋮ → Allow restricted settings.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (preferences.companionEnabled) {
            SliderRow(
                title = "Edge strip width",
                value = preferences.edgeStripWidthDp,
                valueRange = PreferencesRepository.MIN_EDGE_STRIP_WIDTH_DP..
                    PreferencesRepository.MAX_EDGE_STRIP_WIDTH_DP,
                valueLabel = "${preferences.edgeStripWidthDp.toInt()} dp",
                onValueChange = viewModel::setEdgeStripWidth,
            )

            SliderRow(
                title = "Sensitivity",
                value = preferences.sensitivity,
                valueRange = 0f..1f,
                valueLabel = "${(preferences.sensitivity * 100).toInt()}%",
                onValueChange = viewModel::setSensitivity,
            )

            SwitchRow(
                title = "Haptics",
                description = "A short vibration when a gesture is recognised.",
                checked = preferences.hapticsEnabled,
                onCheckedChange = viewModel::setHapticsEnabled,
            )
        } else {
            Text(
                text = "Turn the companion on to tune the strip width and sensitivity.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SectionHeader("Navigation bar")

        Text(
            text = if (buttonNavigationActive) {
                "Button bar: currently shown"
            } else {
                "Button bar: currently hidden (gestural navigation)"
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (NavBarHelper.hasWriteSecureSettings(context)) {
            SwitchRow(
                title = "Keep the button bar hidden",
                description = "Hides the 3-button bar. It does not restore Xiaomi's gesture " +
                    "animations or Recents screen.",
                checked = preferences.navBarHidden,
                enabled = preferences.companionEnabled && serviceEnabled,
                onCheckedChange = { hidden ->
                    viewModel.setNavBarHidden(hidden) { applied ->
                        if (!applied) {
                            Toast.makeText(
                                context,
                                "Could not change the navigation bar",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                },
            )

            if (!preferences.companionEnabled || !serviceEnabled) {
                Text(
                    text = "Enable the companion and its accessibility service first, so you " +
                        "are never left without buttons or gestures.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text(
                text = "Hiding the button bar needs one permission, granted over ADB once:",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            CommandBlock(NavBarHelper.ADB_GRANT_COMMAND)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Optionally switch SystemUI to the gestural overlay (also ADB-only):",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            CommandBlock(NavBarHelper.ADB_OVERLAY_COMMAND)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Shizuku can run the same commands later without a cable. Hiding the bar " +
                    "does not re-enable Xiaomi's native gesture engine; the companion above " +
                    "provides the gestures.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { HyperOsSupport.openNavigationSettings(context) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Open navigation settings")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SectionHeader(text: String) {
    Spacer(modifier = Modifier.height(32.dp))
    Text(
        text = text,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (description != null) {
                Text(
                    text = description,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun SliderRow(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

/**
 * A monospace command with a copy button, since the ADB command is useless
 * if the user has to retype it.
 */
@Composable
private fun CommandBlock(command: String) {
    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionContainer(modifier = Modifier.weight(1f)) {
            Text(
                text = command,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(
            onClick = {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                clipboard?.setPrimaryClip(ClipData.newPlainText("ADB command", command))
                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
            },
        ) {
            Text("Copy")
        }
    }
}
