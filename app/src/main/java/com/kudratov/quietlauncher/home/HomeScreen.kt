package com.kudratov.quietlauncher.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.data.InstalledApp
import com.kudratov.quietlauncher.data.LauncherViewModel
import java.text.DateFormat
import java.util.Date

/**
 * The home screen. Deliberately quiet: a large clock and date, a short list
 * of essentials, a search field stub, and a bottom hint. Real features (app
 * drawer, alphabet index, day blocks, intention line) come in later PRs.
 */
@Composable
fun HomeScreen(viewModel: LauncherViewModel = viewModel()) {
    val apps by viewModel.apps.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        ClockHeader()

        Spacer(modifier = Modifier.height(32.dp))

        SearchFieldStub(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
        )

        Spacer(modifier = Modifier.height(24.dp))

        EssentialsList(apps = apps)

        Spacer(modifier = Modifier.weight(1f))

        BottomHint()
    }
}

/**
 * Large, calm clock and date. Uses the system locale's default time and date
 * formats so it reads naturally in any language.
 */
@Composable
private fun ClockHeader() {
    val now = remember { Date() }
    val timeText = DateFormat.getTimeInstance(DateFormat.SHORT).format(now)
    val dateText = DateFormat.getDateInstance(DateFormat.FULL).format(now)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = timeText,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = 68.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dateText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A search field stub. In a later PR this becomes a full search that filters
 * the app list and launches results inline.
 */
@Composable
private fun SearchFieldStub(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search apps…") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { /* TODO: filter/launch */ }),
    )
}

/**
 * A short list of essentials. For now this shows the first few installed
 * apps as a placeholder; later it becomes a user-curated list of at most
 * ~6 tools actually used (Fewer-inspired).
 */
@Composable
private fun EssentialsList(apps: List<InstalledApp>) {
    if (apps.isEmpty()) {
        Text(
            text = "No apps found.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    val essentials = apps.take(6)

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(essentials) { app ->
            AppRow(app = app)
        }
    }
}

@Composable
private fun AppRow(app: InstalledApp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = app.label,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/**
 * A quiet hint at the bottom. Reminds the user that this is a launcher and
 * that gesture navigation may need attention on HyperOS.
 */
@Composable
private fun BottomHint() {
    Text(
        text = "Quiet Launcher — press Home to return here.",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}