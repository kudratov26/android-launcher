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
import androidx.lifecycle.lifecycleScope
import com.kudratov.quietlauncher.data.LauncherApp
import com.kudratov.quietlauncher.home.HomeScreen
import com.kudratov.quietlauncher.onboarding.OnboardingActivity
import com.kudratov.quietlauncher.ui.theme.QuietLauncherTheme
import kotlinx.coroutines.launch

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

        if (savedInstanceState == null) {
            showOnboardingOnFirstRun()
        }
    }

    /**
     * Opens the first-run flow once. The flag is written by the onboarding
     * flow itself, so backing out simply shows it again next launch.
     */
    private fun showOnboardingOnFirstRun() {
        val preferences = (application as LauncherApp).preferencesRepository
        lifecycleScope.launch {
            if (!preferences.onboardingCompletedOnce()) {
                startActivity(Intent(this@MainActivity, OnboardingActivity::class.java))
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // HOME intents can arrive repeatedly; singleTask keeps one instance.
    }
}