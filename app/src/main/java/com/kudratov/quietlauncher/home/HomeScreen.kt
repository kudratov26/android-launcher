package com.kudratov.quietlauncher.home

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.R
import com.kudratov.quietlauncher.data.AppLauncher
import com.kudratov.quietlauncher.data.InstalledApp
import com.kudratov.quietlauncher.data.LauncherViewModel
import com.kudratov.quietlauncher.settings.SettingsActivity
import com.kudratov.quietlauncher.ui.theme.LauncherTheme

/**
 * The home screen. Deliberately quiet: a large ticking clock, the date and a
 * calm greeting, an optional one-line intention, a short user-curated
 * essentials list, a live search field that opens the app drawer, and a bottom
 * hint. Pulling up anywhere on the screen also opens the drawer.
 */
@Composable
fun HomeScreen(viewModel: LauncherViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val spacing = LauncherTheme.spacing

    var drawerVisible by remember { mutableStateOf(false) }
    var pickerVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { deltaY ->
                    if (deltaY < -24f && !drawerVisible) {
                        drawerVisible = true
                    }
                },
            )
            .padding(
                horizontal = spacing.screenHorizontal,
                vertical = spacing.screenVertical,
            ),
        verticalArrangement = Arrangement.Top,
    ) {
        ClockHeader()

        Spacer(modifier = Modifier.height(12.dp))

        IntentionLine(
            value = uiState.intention,
            onSave = viewModel::setIntention,
        )

        Spacer(modifier = Modifier.height(24.dp))

        SearchField(
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
                viewModel.onQueryChange(it)
            },
            onSubmit = {
                uiState.searchResults.firstOrNull()?.let { app ->
                    launchOrWarn(context, app)
                }
                searchQuery = ""
                viewModel.onQueryChange("")
            },
            onClear = {
                searchQuery = ""
                viewModel.onQueryChange("")
            },
            onOpenDrawer = { drawerVisible = true },
        )

        Spacer(modifier = Modifier.height(24.dp))

        Crossfade(
            targetState = searchQuery.isNotBlank(),
            animationSpec = tween(durationMillis = 160),
            label = "home-content",
        ) { searching ->
            if (searching) {
                SearchResults(
                    results = uiState.searchResults,
                    onLaunch = { app ->
                        launchOrWarn(context, app)
                        searchQuery = ""
                        viewModel.onQueryChange("")
                    },
                )
            } else {
                EssentialsList(
                    essentials = uiState.essentials,
                    onRemove = { app ->
                        viewModel.removeEssential(app.packageName)
                        Toast.makeText(
                            context,
                            context.getString(R.string.essential_removed, app.label),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onAddClick = { pickerVisible = true },
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        BottomHint(onOpenSettings = {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        })
    }

    if (drawerVisible) {
        AppDrawerSheet(
            apps = uiState.visibleApps,
            onLaunch = { app ->
                drawerVisible = false
                launchOrWarn(context, app)
            },
            onDismiss = { drawerVisible = false },
        )
    }

    if (pickerVisible) {
        AppPickerSheet(
            apps = uiState.visibleApps,
            onPick = { app ->
                viewModel.addEssential(app.packageName)
                pickerVisible = false
                Toast.makeText(
                    context,
                    context.getString(R.string.essential_added, app.label),
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onDismiss = { pickerVisible = false },
        )
    }
}

/** Launches [app], warning quietly when it disappeared since the list load. */
private fun launchOrWarn(context: Context, app: InstalledApp) {
    if (!AppLauncher.launch(context, app)) {
        Toast.makeText(
            context,
            context.getString(R.string.app_was_removed),
            Toast.LENGTH_SHORT,
        ).show()
    }
}

/**
 * The search field. Tapping it opens the drawer (the drawer is the full app
 * list); typing filters the live results and Enter launches the first hit.
 */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    onOpenDrawer: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDrawer),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        singleLine = true,
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = stringResource(R.string.clear_search),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
    )
}

/**
 * The essentials: a short user-curated list shown as text with an optional
 * tiny monochrome icon. Long-press removes an entry; "+" opens the picker.
 */
@Composable
private fun EssentialsList(
    essentials: List<InstalledApp>,
    onRemove: (InstalledApp) -> Unit,
    onAddClick: () -> Unit,
) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.essentials_title),
            style = typography.section,
            color = colors.muted,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.add_essential),
                tint = colors.onBackground,
            )
        }
    }

    if (essentials.isEmpty()) {
        Text(
            text = stringResource(R.string.essentials_empty),
            style = typography.caption,
            color = colors.muted,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAddClick)
                .padding(top = 8.dp),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(essentials, key = { it.packageName }) { app ->
            EssentialsRow(app = app, onRemove = onRemove)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EssentialsRow(app: InstalledApp, onRemove: (InstalledApp) -> Unit) {
    val context = LocalContext.current
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { launchOrWarn(context, app) },
                onLongClick = { onRemove(app) },
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        app.icon?.let { drawable ->
            val bitmap = remember(drawable) { drawable.toBitmap() }
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .padding(end = 8.dp),
            )
        }
        Text(
            text = app.label,
            style = typography.listItem,
            color = colors.onBackground,
        )
    }
}

/**
 * Live search results, shown under the search field while the query is not
 * blank. Tapping a result launches it.
 */
@Composable
private fun SearchResults(
    results: List<InstalledApp>,
    onLaunch: (InstalledApp) -> Unit,
) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    if (results.isEmpty()) {
        Text(
            text = stringResource(R.string.no_apps_found),
            style = typography.caption,
            color = colors.muted,
            modifier = Modifier.padding(top = 8.dp),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(results, key = { it.packageName }) { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunch(app) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = app.label,
                    style = typography.body,
                    color = colors.onBackground,
                )
            }
        }
    }
}

/**
 * A quiet hint at the bottom. Tapping it opens Settings.
 */
@Composable
private fun BottomHint(onOpenSettings: () -> Unit) {
    val colors = LauncherTheme.colors
    val typography = LauncherTheme.typography

    Text(
        text = stringResource(R.string.home_hint),
        style = typography.caption,
        color = colors.muted,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenSettings)
            .padding(vertical = 4.dp),
    )
}
