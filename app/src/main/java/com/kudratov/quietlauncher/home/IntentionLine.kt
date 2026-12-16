package com.kudratov.quietlauncher.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.kudratov.quietlauncher.R
import com.kudratov.quietlauncher.ui.theme.LauncherTheme

/**
 * The optional one-line intention for today, edited in place. It looks like
 * plain text until tapped, saves on Done or when focus leaves, and shows a
 * quiet prompt when unset.
 */
@Composable
fun IntentionLine(
    value: String,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography
    val focusManager = LocalFocusManager.current

    // The draft resets whenever the stored value changes, so an external
    // update (or the save round-trip) is reflected without fighting the user.
    var draft by remember(value) { mutableStateOf(value) }
    var focused by remember { mutableStateOf(false) }

    BasicTextField(
        value = draft,
        onValueChange = { draft = it },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                if (focused && !focusState.isFocused && draft != value) {
                    onSave(draft)
                }
                focused = focusState.isFocused
            },
        textStyle = typography.body.copy(color = colors.onBackground),
        singleLine = true,
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                onSave(draft)
                focusManager.clearFocus()
            },
        ),
        decorationBox = { innerTextField ->
            Box {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.intention_hint),
                        style = typography.body,
                        color = colors.muted,
                    )
                }
                innerTextField()
            }
        },
    )
}
