package xyz.cocuylabs.nonno

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import xyz.cocuylabs.nonno.navigation.NonnoNavHost
import xyz.cocuylabs.nonno.ui.LaunchWordmark
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

class MainActivity : ComponentActivity() {
    /** Bumps when the system home button asks for the grid again. */
    val returnHome = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { it.remove() }
        }
        super.onCreate(savedInstanceState)
        // The "choose the home app" screen can leave a second Nonno stacked on top of
        // itself. Back and Home then land there instead of on the real home task.
        if (!isTaskRoot) {
            finishAndRemoveTask()
            return
        }
        val container = (application as NonnoApp).container
        val coldStart = savedInstanceState == null
        setContent {
            NonnoThemeFrom(container.familySettings) {
                var showHome by remember { mutableStateOf(!coldStart) }
                LaunchedEffect(Unit) {
                    if (!showHome) {
                        delay(WORDMARK_HOLD_MS)
                        showHome = true
                    }
                }
                if (showHome) {
                    NonnoNavHost(container = container)
                } else {
                    LaunchWordmark()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            returnHome.intValue++
        }
    }

    override fun onResume() {
        super.onResume()
        val container = (application as NonnoApp).container
        container.appWatch.refresh(announce = true)
        container.accessWatch.refresh()
    }

    private companion object {
        const val WORDMARK_HOLD_MS = 700L
    }
}
