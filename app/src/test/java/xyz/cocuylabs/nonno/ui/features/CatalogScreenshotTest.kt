package xyz.cocuylabs.nonno.ui.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.RecommendedAppsScreen
import xyz.cocuylabs.nonno.home.HomeQuietRowSample
import xyz.cocuylabs.nonno.home.HomeTilesSample
import xyz.cocuylabs.nonno.ui.FeatureToggle
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.NoticeCard
import xyz.cocuylabs.nonno.ui.theme.NonnoTheme
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * Reference screenshots (plan 018). Every «Así se ve» of the catalog and the basic home pieces, in light and
 * dark, at 100 % and 200 %. `./gradlew recordRoborazziPlayDebug` writes them to `src/test/screenshots/`;
 * CI runs `verifyRoborazziPlayDebug`, so a visual change without new references fails and the image diff is
 * what JC reviews.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// SDK 34: Robolectric needs Java 21 for 36 and newer, and the project builds on Java 17.
@Config(sdk = [34], qualifiers = "w360dp-h1600dp-mdpi")
class CatalogScreenshotTest {
    @Test
    fun everyCatalogPreview() {
        FeatureCatalog.features
            .filter { it.control !is FeatureControl.Screen }
            .forEach { feature ->
                val start =
                    when (val c = feature.control) {
                        is FeatureControl.Switch -> if (c.defaultOn) 1 else 0
                        is FeatureControl.Choice -> c.defaultIndex
                        FeatureControl.Screen -> 0
                    }
                variants { name, dark, scale ->
                    capture("feature_${feature.id}_$name", dark, scale) {
                        FeatureToggle(feature, start, previewOpen = true) {}
                    }
                }
            }
    }

    @Test
    fun recommendedApps() {
        // Plan 027: the reason, whose app it is and the no-affiliation line, as the helper reads them.
        variants { name, dark, scale ->
            capture("recommended_apps_$name", dark, scale) {
                RecommendedAppsScreen(installed = { false }, onInstall = {}, onBack = {})
            }
        }
    }

    @Test
    fun basicHomePieces() {
        variants { name, dark, scale ->
            capture("home_basic_$name", dark, scale) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.sm)) {
                    NoticeCard(
                        HeaderNotice(
                            HeaderSlot.SILENT,
                            "Your phone is on silent.",
                            "You will not hear calls.",
                            R.drawable.ic_band_silent,
                            action = "Turn the sound on",
                        ) {
                        },
                    )
                    HomeTilesSample()
                    HomeQuietRowSample(R.string.tile_storage, R.drawable.ic_tile_storage)
                }
            }
        }
    }

    private fun variants(block: (name: String, dark: Boolean, scale: Float) -> Unit) {
        listOf(false to "light", true to "dark").forEach { (dark, theme) ->
            listOf(1f to "100", 2f to "200").forEach { (scale, size) -> block("${theme}_$size", dark, scale) }
        }
    }

    private fun capture(
        name: String,
        dark: Boolean,
        fontScale: Float,
        content: @Composable () -> Unit,
    ) {
        captureRoboImage("src/test/screenshots/$name.png", roborazziOptions = OPTIONS) {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                NonnoTheme(darkTheme = dark) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Column(Modifier.fillMaxWidth().padding(Space.lg)) { content() }
                    }
                }
            }
        }
    }

    private companion object {
        // Fonts antialias a hair differently on macOS and Linux; a real change moves far more than this.
        val OPTIONS =
            RoborazziOptions(compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.01f))
    }
}
