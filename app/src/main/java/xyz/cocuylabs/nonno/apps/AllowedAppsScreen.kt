package xyz.cocuylabs.nonno.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.Dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.home.HomeLogos
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.ui.ChipState
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.StatusChip
import xyz.cocuylabs.nonno.ui.SwitchRow
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

@Composable
internal fun AllowedAppsScreen(
    store: QuarantineStore,
    directory: AppDirectory,
    settings: FamilySettings,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val watch by store.watch.collectAsState()
    val apps = remember(watch, directory.seesEveryApp()) { directory.listedApps(watch) }
    var query by remember { mutableStateOf("") }
    val shown =
        apps.filter { app ->
            query.isBlank() || app.label.contains(query.trim(), ignoreCase = true)
        }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.allowed_title))
        Text(stringResource(R.string.allowed_body), style = NonnoType.body)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = NonnoType.body,
            label = { Text(stringResource(R.string.allowed_search)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            singleLine = true,
        )
        if (shown.isEmpty()) {
            Text(stringResource(R.string.allowed_none), style = NonnoType.help)
        }
        shown.forEach { app ->
            AllowedAppRow(
                app = app,
                waiting = app.packageName in watch.pending,
                onToggle = { allowed ->
                    store.setAllowed(app.packageName, allowed)
                    val extras =
                        store.watch.value.approved
                            .filter { it !in directory.factoryPackages() }
                            .toSet()
                    val id = HomeTiles.appId(app.packageName)
                    if (allowed) settings.showHomeTile(id, extras) else settings.dropHomeTile(id, extras)
                },
                onRemove = if (app.factory) null else ({ directory.uninstall(app.packageName) }),
            )
        }
        if (!directory.seesEveryApp()) {
            Text(stringResource(R.string.allowed_hidden_list), style = NonnoType.help)
        }
        Text(
            stringResource(R.string.allowed_footer),
            style = NonnoType.help,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AllowedAppRow(
    app: ListedApp,
    waiting: Boolean,
    onToggle: (Boolean) -> Unit,
    onRemove: (() -> Unit)?,
) {
    val origin = originLabel(app.origin, app.installerLabel)
    val chip =
        when {
            app.factory -> ChipState.NEUTRAL to stringResource(R.string.allowed_factory)
            waiting && !app.allowed -> ChipState.WAITING to stringResource(R.string.allowed_chip_wait)
            app.allowed -> ChipState.ON to stringResource(R.string.allowed_on)
            else -> ChipState.UNAVAILABLE to stringResource(R.string.allowed_off)
        }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = Space.sm),
        verticalArrangement = Arrangement.spacedBy(Space.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            AppMark(app.packageName, app.label, size = MinTouchTarget)
            SwitchRow(
                title = app.label,
                checked = app.allowed,
                onCheckedChange = onToggle,
                modifier = Modifier.weight(1f),
                body = origin,
                enabled = !app.factory,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            StatusChip(chip.first, label = chip.second)
            if (app.asksPin) {
                StatusChip(ChipState.NEUTRAL, label = stringResource(R.string.allowed_asks_pin))
            }
        }
        if (onRemove != null) {
            WideButton(stringResource(R.string.apps_remove), onRemove, filled = false, danger = true)
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(Stroke)
                    .background(MaterialTheme.colorScheme.outline),
        )
    }
}

@Composable
internal fun AppMark(
    packageName: String,
    label: String,
    size: Dp,
) {
    val context = LocalContext.current
    val bitmap = remember(packageName) { HomeLogos.bitmap(context, packageName) }
    val shape = RoundedCornerShape(Radius.icon)
    if (bitmap != null) {
        Image(
            bitmap,
            contentDescription = null,
            modifier = Modifier.size(size).clip(shape),
            contentScale = ContentScale.Fit,
        )
        return
    }
    Box(
        modifier = Modifier.size(size).border(Stroke, MaterialTheme.colorScheme.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label.take(1).uppercase(),
            style = NonnoType.label.copy(hyphens = Hyphens.None),
        )
    }
}

@Composable
private fun originLabel(
    origin: InstallOrigin,
    installerLabel: String?,
): String =
    when (origin) {
        InstallOrigin.PLAY_STORE -> {
            stringResource(R.string.apps_origin_play)
        }

        InstallOrigin.DOWNLOADED_FILE -> {
            stringResource(R.string.apps_origin_downloaded)
        }

        InstallOrigin.LOCAL_FILE -> {
            stringResource(R.string.apps_origin_local)
        }

        InstallOrigin.OTHER_APP -> {
            if (installerLabel.isNullOrBlank()) {
                stringResource(R.string.apps_origin_unknown)
            } else {
                stringResource(R.string.apps_origin_other, installerLabel)
            }
        }

        InstallOrigin.UNKNOWN -> {
            stringResource(R.string.apps_origin_unknown)
        }
    }
