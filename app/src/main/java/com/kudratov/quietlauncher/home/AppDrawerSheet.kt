package com.kudratov.quietlauncher.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudratov.quietlauncher.R
import com.kudratov.quietlauncher.data.InstalledApp
import kotlinx.coroutines.launch

/** One letter of the alphabet index, or a digit/other glyph. */
private data class LetterEntry(
    val letter: Char,
    val apps: List<InstalledApp>,
)

/**
 * The app drawer: every visible app grouped by first letter, shown in a
 * bottom sheet with an alphabet index along the right edge. Tapping a row
 * launches the app via [onLaunch].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerSheet(
    apps: List<InstalledApp>,
    onLaunch: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val entries = remember(apps) { groupByLetter(apps) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxHeight(0.85f),
        ) {
            Text(
                text = stringResource(R.string.app_drawer),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )

            if (apps.isEmpty()) {
                Text(
                    text = stringResource(R.string.drawer_empty),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                )
                return@Column
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    entries.forEachIndexed { index, entry ->
                        item(key = "header_${entry.letter}") {
                            Text(
                                text = entry.letter.toString(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    start = 24.dp,
                                    end = 24.dp,
                                    top = 12.dp,
                                    bottom = 4.dp,
                                ),
                            )
                        }
                        items(entry.apps, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLaunch(app) }
                                    .padding(
                                        horizontal = 24.dp,
                                        vertical = 10.dp,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = app.label,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }

                // Alphabet index on the right edge; tapping a letter scrolls
                // the list to that letter's header.
                Column(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    entries.forEachIndexed { index, entry ->
                        Text(
                            text = entry.letter.toString(),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    scope.launch {
                                        listState.animateScrollToItem(index)
                                    }
                                }
                                .padding(vertical = 2.dp, horizontal = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Groups [apps] by their first letter (uppercased), sorted alphabetically.
 * Apps whose label starts with a non-letter land under "#".
 */
private fun groupByLetter(apps: List<InstalledApp>): List<LetterEntry> {
    val grouped = apps.groupBy { app ->
        val first = app.label.trim().firstOrNull()
        if (first != null && Character.isLetter(first)) {
            first.uppercaseChar()
        } else {
            '#'
        }
    }

    return grouped.keys.sortedWith(compareBy({ it == '#' }, { it })).map { letter ->
        LetterEntry(letter, grouped.getValue(letter))
    }
}