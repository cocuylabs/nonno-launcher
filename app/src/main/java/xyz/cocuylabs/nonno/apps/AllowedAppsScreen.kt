package xyz.cocuylabs.nonno.apps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.FamilySettings
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget
import xyz.cocuylabs.nonno.ui.theme.Space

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
        Text(stringResource(R.string.allowed_body), style = MaterialTheme.typography.bodyLarge)
        if (!directory.seesEveryApp()) {
            Text(stringResource(R.string.allowed_hidden_list), style = MaterialTheme.typography.bodyLarge)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
            textStyle = MaterialTheme.typography.bodyLarge,
            label = { Text(stringResource(R.string.allowed_search)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            singleLine = true,
        )
        if (shown.isEmpty()) {
            Text(stringResource(R.string.allowed_none), style = MaterialTheme.typography.bodyLarge)
        }
        shown.forEach { app ->
            AllowedAppRow(
                app,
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
    }
}

@Composable
private fun AllowedAppRow(
    app: ListedApp,
    onToggle: (Boolean) -> Unit,
    onRemove: (() -> Unit)?,
) {
    val origin = originLabel(app.origin, app.installerLabel)
    val stateLabel =
        when {
            app.factory -> stringResource(R.string.allowed_factory)
            app.allowed -> stringResource(R.string.allowed_on)
            else -> stringResource(R.string.allowed_off)
        }
    Column(modifier = Modifier.padding(vertical = Space.xs)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget)
                    .semantics { role = Role.Switch }
                    .clickable(enabled = !app.factory) { onToggle(!app.allowed) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Space.sm)) {
                Text(app.label, style = MaterialTheme.typography.titleLarge)
                Text(
                    origin,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(stateLabel, style = MaterialTheme.typography.bodyLarge)
                if (app.asksPin) {
                    Text(stringResource(R.string.allowed_asks_pin), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Switch(
                checked = app.allowed,
                onCheckedChange = if (app.factory) null else onToggle,
                enabled = !app.factory,
                modifier = Modifier.heightIn(min = MinTouchTarget),
            )
        }
        if (onRemove != null) {
            WideButton(stringResource(R.string.apps_remove), onRemove, filled = false)
        }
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
