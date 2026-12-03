package xyz.cocuylabs.nonno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import xyz.cocuylabs.nonno.navigation.NonnoNavHost
import xyz.cocuylabs.nonno.ui.theme.NonnoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as NonnoApp).container
        setContent {
            NonnoTheme {
                NonnoNavHost(container = container)
            }
        }
    }
}
