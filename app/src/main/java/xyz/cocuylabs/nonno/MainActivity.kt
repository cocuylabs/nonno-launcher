package xyz.cocuylabs.nonno

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import xyz.cocuylabs.nonno.navigation.NonnoNavHost
import xyz.cocuylabs.nonno.ui.theme.NonnoThemeFrom

class MainActivity : ComponentActivity() {
    /** Bumps when the system home button asks for the grid again. */
    val returnHome = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // The "choose the home app" screen can leave a second Nonno stacked on top of
        // itself. Back and Home then land there instead of on the real home task.
        if (!isTaskRoot) {
            finishAndRemoveTask()
            return
        }
        val container = (application as NonnoApp).container
        setContent {
            NonnoThemeFrom(container.familySettings) {
                NonnoNavHost(container = container)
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
}
