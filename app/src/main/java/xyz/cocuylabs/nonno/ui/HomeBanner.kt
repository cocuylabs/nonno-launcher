package xyz.cocuylabs.nonno.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import xyz.cocuylabs.nonno.ui.features.BannerSlot
import xyz.cocuylabs.nonno.ui.theme.LocalNonnoSurfaces
import xyz.cocuylabs.nonno.ui.theme.Measure
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

/** Something the person must know now, for the home band. [slot] fixes its priority (`INTEGRATION.md` §1). */
internal data class BannerNotice(
    val slot: BannerSlot,
    val title: String,
    val status: String?,
    @param:DrawableRes val mark: Int,
    val onClick: () -> Unit,
)

/** The band never stacks: of every notice that applies, only the one with the highest priority shows. */
internal fun topNotice(notices: List<BannerNotice>): BannerNotice? = notices.minByOrNull { it.slot.ordinal }

/** The home band (plan 018): amber tint, neutral border, the amber mark and the notice's words. One at a time. */
@Composable
internal fun HomeBanner(
    notice: BannerNotice,
    modifier: Modifier = Modifier,
) {
    val surfaces = LocalNonnoSurfaces.current
    Button(
        onClick = notice.onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Measure.row),
        shape = RoundedCornerShape(Radius.tile),
        colors = ButtonDefaults.buttonColors(containerColor = surfaces.warning, contentColor = surfaces.onWarning),
        border = BorderStroke(Stroke, surfaces.edge),
        contentPadding = PaddingValues(Space.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            Box(
                Modifier.size(Measure.medal).background(MaterialTheme.colorScheme.tertiary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(notice.mark),
                    contentDescription = null,
                    modifier = Modifier.size(Space.xl),
                    tint = MaterialTheme.colorScheme.onTertiary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(Space.xxs)) {
                Text(notice.title, style = NonnoType.button.copy(hyphens = Hyphens.None))
                if (notice.status != null) {
                    Text(notice.status, style = NonnoType.help.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}
