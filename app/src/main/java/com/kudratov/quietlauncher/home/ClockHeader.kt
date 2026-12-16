package com.kudratov.quietlauncher.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudratov.quietlauncher.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

/**
 * The large, calm clock at the top of the home screen. Ticks on minute
 * boundaries (no wasted updates between them), and shows the date and a
 * quiet greeting that follows the time of day.
 */
@Composable
fun ClockHeader(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(Date()) }

    DisposableEffect(Unit) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope.launch {
            while (isActive) {
                val current = Date()
                now = current
                // Sleep until the start of the next minute: truncate to the
                // minute, add one minute. If we are already exactly on a
                // boundary this is 60s, never a negative delay.
                val calendar = Calendar.getInstance().apply { time = current }
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.add(Calendar.MINUTE, 1)
                delay(calendar.timeInMillis - current.time)
            }
        }
        onDispose {
            scope.cancel()
        }
    }

    val timeText = remember(now) { DateFormat.getTimeInstance(DateFormat.SHORT).format(now) }
    val dateText = remember(now) { DateFormat.getDateInstance(DateFormat.FULL).format(now) }
    val greetingRes = remember(now) { greetingFor(now) }
    val greeting = stringResource(greetingRes)

    Column(
        modifier = modifier.fillMaxWidth(),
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
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = greeting,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A calm greeting chosen by the hour of [date], local to the device. */
private fun greetingFor(date: Date): Int {
    val hour = Calendar.getInstance().apply { time = date }.get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..17 -> R.string.greeting_afternoon
        in 18..22 -> R.string.greeting_evening
        else -> R.string.greeting_night
    }
}