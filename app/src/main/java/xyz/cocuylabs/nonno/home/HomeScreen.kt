package xyz.cocuylabs.nonno.home

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.HomeApp
import xyz.cocuylabs.nonno.delivery.DeliveryLinks
import xyz.cocuylabs.nonno.delivery.formatDeliveryTime
import xyz.cocuylabs.nonno.family.DeliveryStart
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val TileMinHeight = 88.dp

@Composable
fun HomeScreen(
    state: HomeUiState,
    tiles: List<HomeTile>,
    appLabels: Map<String, String>,
    onAppTile: (HomeApp) -> Unit,
    onFamilyTile: () -> Unit,
    onSos: () -> Unit,
    onNewApps: () -> Unit,
    onStorage: () -> Unit,
    onDelivery: () -> Unit,
    onExtraApp: (String) -> Unit,
    onHelp: () -> Unit,
    onDialogDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ClockHeader(now = state.now)
            if (state.pendingApps > 0) {
                Tile(R.string.apps_banner, onClick = onNewApps, warning = true)
            }
            Tile(R.string.tile_sos, onClick = onSos, danger = true)
            DeliveryTile(state, onDelivery)
            tiles.forEach { tile ->
                when (tile) {
                    HomeTile.Phone -> {
                        Tile(R.string.tile_phone, onClick = { onAppTile(HomeApp.PHONE) })
                    }

                    HomeTile.Messages -> {
                        Tile(R.string.tile_messages, onClick = { onAppTile(HomeApp.MESSAGES) })
                    }

                    HomeTile.Camera -> {
                        Tile(R.string.tile_camera, onClick = { onAppTile(HomeApp.CAMERA) })
                    }

                    HomeTile.Photos -> {
                        Tile(R.string.tile_photos, onClick = { onAppTile(HomeApp.PHOTOS) })
                    }

                    HomeTile.Family -> {
                        Tile(R.string.tile_family, onClick = onFamilyTile)
                    }

                    is HomeTile.App -> {
                        val label = appLabels[tile.packageName]
                        if (label != null) ExtraTile(label, onClick = { onExtraApp(tile.packageName) })
                    }
                }
            }
            Tile(R.string.tile_storage, onClick = onStorage)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onHelp,
                modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            ) {
                Text(stringResource(R.string.home_help_button), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    state.dialog?.let { dialog ->
        val (titleRes, messageRes) =
            when (dialog) {
                HomeDialog.MISSING_APP -> R.string.dialog_missing_app_title to R.string.dialog_missing_app_message
            }
        InfoDialog(titleRes, messageRes, onDialogDismissed)
    }
}

@Composable
private fun ClockHeader(now: LocalDateTime?) {
    val context = LocalContext.current
    val locale = currentLocale()
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter =
        remember(locale, is24Hour) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm"), locale)
        }
    // Weekday and calendar date are separate lines so a large font scale cannot
    // leave the day number alone on the next line ("Thursday, December" / "3").
    val weekdayFormatter =
        remember(locale) {
            DateTimeFormatter.ofPattern("EEEE", locale)
        }
    val dateFormatter =
        remember(locale) {
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMMd"), locale)
        }
    val shown = now ?: remember { LocalDateTime.ofInstant(Date().toInstant(), ZoneId.systemDefault()) }
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = timeFormatter.format(shown),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = weekdayFormatter.format(shown).replaceFirstChar { it.titlecase(locale) },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = dateFormatter.format(shown).replaceFirstChar { it.titlecase(locale) },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

@Composable
private fun Tile(
    labelRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    warning: Boolean = false,
) {
    val colors =
        when {
            danger -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                )
            }

            warning -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
            }

            else -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = TileMinHeight),
        shape = RoundedCornerShape(24.dp),
        colors = colors,
    ) {
        Text(stringResource(labelRes), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DeliveryTile(
    state: HomeUiState,
    onDelivery: () -> Unit,
) {
    val open = state.deliveryUntilMillis > System.currentTimeMillis()
    if (!open && state.deliveryStart == DeliveryStart.OFF) return
    if (!open) {
        Tile(R.string.delivery_home, onClick = onDelivery, warning = true)
        return
    }
    val locale = LocalConfiguration.current.locales[0]
    val time = formatDeliveryTime(state.deliveryUntilMillis, locale)
    val soon = state.deliveryUntilMillis - System.currentTimeMillis() <= DeliveryLinks.WARN_BEFORE_MILLIS
    val label = stringResource(if (soon) R.string.delivery_home_ending else R.string.delivery_home_until, time)
    Button(
        onClick = onDelivery,
        modifier = Modifier.fillMaxWidth().heightIn(min = TileMinHeight),
        shape = RoundedCornerShape(24.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ExtraTile(
    label: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = TileMinHeight),
        shape = RoundedCornerShape(24.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun InfoDialog(
    titleRes: Int,
    messageRes: Int,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(titleRes), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(messageRes), style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = MinTouchTarget)) {
                Text(stringResource(R.string.dialog_close), style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}
