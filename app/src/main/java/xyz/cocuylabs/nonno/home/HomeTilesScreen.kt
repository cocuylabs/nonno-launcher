package xyz.cocuylabs.nonno.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.AppDirectory
import xyz.cocuylabs.nonno.apps.QuarantineStore
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.ButtonContentPadding
import xyz.cocuylabs.nonno.ui.ButtonLabel
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

@Composable
internal fun HomeTilesScreen(
    settings: FamilySettings,
    store: QuarantineStore,
    directory: AppDirectory,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stored by settings.homeTiles.collectAsState()
    val watch by store.watch.collectAsState()
    val factory = remember { directory.factoryPackages() }
    val extras =
        remember(watch.approved, factory) {
            watch.approved.filter { it !in factory }.toSet()
        }
    val layout = remember(stored, extras) { HomeTiles.reconcile(stored, extras) }
    NonnoScreen(modifier) {
        BackButton(onBack)
        Text(stringResource(R.string.tiles_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.tiles_body), style = MaterialTheme.typography.bodyLarge)
        layout.order.forEachIndexed { index, id ->
            TileEditor(
                label = tileLabel(id, directory),
                canMoveUp = index > 0,
                canMoveDown = index < layout.order.lastIndex,
                canHide = id != HomeTiles.PHONE,
                onMoveUp = { settings.moveHomeTile(id, up = true, extras) },
                onMoveDown = { settings.moveHomeTile(id, up = false, extras) },
                onHide = { settings.hideHomeTile(id, extras) },
            )
        }
        Text(stringResource(R.string.tiles_hidden_title), style = MaterialTheme.typography.titleLarge)
        if (layout.hidden.isEmpty()) {
            Text(stringResource(R.string.tiles_hidden_none), style = MaterialTheme.typography.bodyLarge)
        }
        layout.hidden.sorted().forEach { id ->
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(tileLabel(id, directory), style = MaterialTheme.typography.titleLarge)
                TileAction(stringResource(R.string.tiles_show), enabled = true) {
                    settings.showHomeTile(id, extras)
                }
            }
        }
    }
}

@Composable
private fun TileEditor(
    label: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canHide: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onHide: () -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.titleLarge)
        TileAction(stringResource(R.string.tiles_up), canMoveUp, onMoveUp)
        TileAction(stringResource(R.string.tiles_down), canMoveDown, onMoveDown)
        if (canHide) {
            TileAction(stringResource(R.string.tiles_hide), enabled = true, onHide)
        }
    }
}

@Composable
private fun TileAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
        contentPadding = ButtonContentPadding,
    ) {
        ButtonLabel(label)
    }
}

@Composable
private fun tileLabel(
    id: String,
    directory: AppDirectory,
): String {
    val builtin =
        when (id) {
            HomeTiles.PHONE -> R.string.tile_phone
            HomeTiles.MESSAGES -> R.string.tile_messages
            HomeTiles.CAMERA -> R.string.tile_camera
            HomeTiles.PHOTOS -> R.string.tile_photos
            HomeTiles.FAMILY -> R.string.tile_family
            else -> null
        }
    if (builtin != null) return stringResource(builtin)
    val tile = HomeTiles.toTile(id) as? HomeTile.App
    return tile?.let { directory.describe(it.packageName)?.label } ?: id.removePrefix("app:")
}
