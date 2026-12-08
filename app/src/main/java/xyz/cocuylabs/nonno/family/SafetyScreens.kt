package xyz.cocuylabs.nonno.family

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.NoteSize
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType

/** Helper view, behind the PIN: each flagged app, with Trust (reversible) and the system setting. */
@Composable
internal fun SpecialAccessList(
    apps: List<AccessApp>,
    trusted: Set<String>,
    onTrust: (String, Boolean) -> Unit,
    onChecklist: () -> Unit,
) {
    val context = LocalContext.current
    InfoNote(explanation = stringResource(R.string.checklist_intro))
    ActionRow(stringResource(R.string.checklist_title), onChecklist)
    Text(stringResource(R.string.access_title), style = MaterialTheme.typography.titleLarge)
    InfoNote(
        explanation = stringResource(R.string.access_body),
        limit = stringResource(R.string.access_limit),
    )
    if (apps.isEmpty()) {
        Text(stringResource(R.string.access_none), style = NonnoType.body)
    }
    apps.forEach { app ->
        val isTrusted = app.packageName in trusted
        Text(app.label, style = MaterialTheme.typography.titleLarge.copy(hyphens = Hyphens.None))
        app.kinds.forEach { kind ->
            Text(
                stringResource(kindName(kind)),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isTrusted) {
            Text(stringResource(R.string.access_trusted), style = NonnoType.help)
            ActionRow(stringResource(R.string.access_untrust)) { onTrust(app.packageName, false) }
        } else {
            ActionRow(stringResource(R.string.access_trust)) { onTrust(app.packageName, true) }
        }
        ActionRow(stringResource(R.string.access_open_settings)) { openAccessSettings(context, app) }
    }
}

/** Shown to the person when an untrusted app gains access. It never blocks anything. */
@Composable
internal fun AccessNoticeScreen(
    apps: List<AccessApp>,
    canTell: Boolean,
    onTell: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val names = apps.joinToString(", ") { it.label }
    val draft = stringResource(R.string.access_tell_body, names)
    NonnoScreen(modifier, onBack = onClose) {
        ScreenHeader(stringResource(R.string.access_notice_title))
        apps.forEach { app ->
            Text(app.label, style = NonnoType.title.copy(hyphens = Hyphens.None))
            app.kinds.forEach { kind ->
                Text(stringResource(kindName(kind)), style = NonnoType.body)
            }
        }
        InfoNote(explanation = stringResource(R.string.access_notice_body), size = NoteSize.LARGE)
        if (canTell) {
            WideButton(stringResource(R.string.apps_tell), onClick = { onTell(draft) })
        }
        WideButton(stringResource(R.string.alert_close), onClick = onClose, filled = !canTell)
    }
}

private fun kindName(kind: AccessKind): Int =
    when (kind) {
        AccessKind.SCREEN -> R.string.access_kind_screen
        AccessKind.NOTIFICATIONS -> R.string.access_kind_notifications
        AccessKind.ADMIN -> R.string.access_kind_admin
    }

/** Documented Settings screens only. Device admins have no public screen of their own; they sit under Security. */
private fun openAccessSettings(
    context: Context,
    app: AccessApp,
) {
    val action =
        when (app.kinds.firstOrNull()) {
            AccessKind.SCREEN -> Settings.ACTION_ACCESSIBILITY_SETTINGS
            AccessKind.NOTIFICATIONS -> Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            AccessKind.ADMIN -> Settings.ACTION_SECURITY_SETTINGS
            null -> null
        }
    val tries =
        listOfNotNull(
            action?.let(::Intent),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null)),
        )
    for (intent in tries) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Try the app's own page next.
        }
    }
}

/** Re-checked each time Nonno comes to the front. Any failure means "nothing to show" (CRITICAL 6). */
internal class AccessWatch(
    private val context: Context,
    private val store: SafetyStore,
) {
    private val _notice = MutableStateFlow<List<AccessApp>>(emptyList())

    /** Apps to tell the person about now; empty when there is nothing new. */
    val notice: StateFlow<List<AccessApp>> = _notice.asStateFlow()

    fun all(): List<AccessApp> = runCatching { specialAccessApps(context) }.getOrDefault(emptyList())

    fun untrusted(): List<AccessApp> = SpecialAccess.untrusted(all(), store.trusted.value)

    fun refresh() {
        try {
            val untrusted = untrusted()
            val review = SpecialAccess.review(untrusted.map { it.packageName }.toSet(), store.noticed())
            store.saveNoticed(review.stillNoticed)
            _notice.value = if (review.toShow.isEmpty()) emptyList() else untrusted
        } catch (_: RuntimeException) {
            _notice.value = emptyList()
        }
    }

    fun dismiss() {
        try {
            store.saveNoticed(store.noticed() + _notice.value.map { it.packageName })
        } catch (_: RuntimeException) {
            // Not saved: the notice may show once more. Never worse than missing it.
        }
        _notice.value = emptyList()
    }
}
