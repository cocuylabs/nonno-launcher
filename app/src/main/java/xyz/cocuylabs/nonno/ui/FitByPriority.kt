package xyz.cocuylabs.nonno.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * A column that fits by priority instead of scrolling (JC, 2026-12-29: «los scrolls pueden ser matadores para los
 * adultos mayores»). It is measured whole, then with [content] told to leave out more (drop 1, 2, … up to [most]),
 * and shown at the first that fits, centered. Each caller decides what goes first: the call screen ([CallFit]), the
 * «Hoy» page. Only when even the least does not fit does it scroll, from the top, instead of being cut.
 */
@Composable
internal fun FitByPriority(
    modifier: Modifier,
    most: Int,
    gap: Dp = Space.lg,
    centered: Boolean = true,
    content: @Composable ColumnScope.(drop: Int) -> Unit,
) {
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        var drop = 0
        // Inside something that scrolls there is no height to fit: show everything.
        while (constraints.hasBoundedHeight && drop < most) {
            val height =
                subcompose("probe$drop") {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) { content(drop) }
                }.sumOf { it.measure(loose).height }
            if (height <= constraints.maxHeight) break
            drop++
        }
        val shown = drop
        val placeable =
            subcompose("shown") {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .then(
                                if (constraints.hasBoundedHeight) {
                                    Modifier.heightIn(
                                        min = constraints.maxHeight.toDp(),
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            gap,
                            if (centered) Alignment.CenterVertically else Alignment.Top,
                        ),
                ) { content(shown) }
            }.first().measure(constraints.copy(minHeight = 0))
        val height = if (constraints.hasBoundedHeight) constraints.maxHeight else placeable.height
        layout(constraints.maxWidth, height) { placeable.place(0, 0) }
    }
}
