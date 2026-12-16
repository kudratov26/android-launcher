package com.kudratov.quietlauncher.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kudratov.quietlauncher.ui.theme.LauncherTheme

/**
 * Quiet settings building blocks: section labels, plain label/value rows and
 * single-choice rows. No cards, no elevation, no icons that need explaining.
 */

@Composable
fun SettingsSection(title: String) {
    Spacer(modifier = Modifier.height(32.dp))
    Text(
        text = title,
        style = LauncherTheme.typography.section,
        color = LauncherTheme.colors.muted,
    )
    Spacer(modifier = Modifier.height(4.dp))
}

/** A label with an optional value on the right; tappable when [onClick] is set. */
@Composable
fun SettingsRow(
    title: String,
    value: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = typography.body,
            color = colors.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = value,
                style = typography.caption,
                color = colors.muted,
            )
        }
    }
}

/** One option in a group; the filled marker shows the current choice. */
@Composable
fun SettingsChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    description: String? = null,
) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (selected) "●" else "○",
            style = typography.body,
            color = if (selected) colors.accent else colors.muted,
            modifier = Modifier.width(24.dp),
        )
        Column {
            Text(
                text = label,
                style = typography.body,
                color = colors.onBackground,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = typography.caption,
                    color = colors.muted,
                )
            }
        }
    }
}
