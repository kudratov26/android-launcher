package com.kudratov.quietlauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kudratov.quietlauncher.home.HomeScreen
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme

/**
 * The single home activity. The system starts it with a HOME intent once the
 * user picks this app as the default launcher, and with a normal MAIN intent
 * when launched from Settings or ADB.
 *
 * Kept deliberately thin: all UI lives in Compose, all data access lives in
 * repositories, so the activity can be replaced without touching the rest.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            QuietLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    HomeScreen()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // HOME intents can arrive repeatedly; singleTask keeps one instance.
    }
}