package xyz.cocuylabs.nonno.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.apps.AppWarning
import xyz.cocuylabs.nonno.callscreening.LastScreened
import xyz.cocuylabs.nonno.family.AccessApp
import xyz.cocuylabs.nonno.ui.HeaderNotice
import xyz.cocuylabs.nonno.ui.features.HeaderSlot

/**
 * A new app with a danger note (remote control, a copy of WhatsApp) that waits for the helper. The notification
 * gets lost among the others; this stays until the helper allows or removes the app. «Ver» opens its screen.
 */
@Composable
internal fun dangerAppNotice(
    pending: List<String>,
    label: (String) -> String?,
    onOpen: () -> Unit,
): HeaderNotice? {
    val (name, warning) =
        pending.firstNotNullOfOrNull { app ->
            val shown = label(app)
            AppWarning.of(app, shown)?.let { (shown ?: app) to it }
        } ?: return null
    return HeaderNotice(
        HeaderSlot.DANGER_APP,
        stringResource(warning.title, name),
        stringResource(R.string.notice_danger_app_status),
        R.drawable.ic_stat_nonno,
        action = stringResource(R.string.notice_see),
        onClick = onOpen,
    )
}

/** Half an hour after an orange or red call, so the person does not call it back. In memory only. */
@Composable
internal fun riskyCallNotice(
    now: Long,
    onClosed: () -> Unit,
): HeaderNotice? {
    val call = LastScreened.recentRisky(now) ?: return null
    return HeaderNotice(
        HeaderSlot.RISKY_CALL,
        stringResource(R.string.notice_risky_call_title),
        stringResource(R.string.notice_risky_call_status),
        R.drawable.ic_stat_nonno,
        action = stringResource(R.string.notice_risky_call_action),
        onClick = {
            LastScreened.close(call)
            onClosed()
        },
    )
}

/** An untrusted app gained special access. «Ver» opens the full explanation, which marks it as seen. */
@Composable
internal fun accessNotice(
    apps: List<AccessApp>,
    onOpen: () -> Unit,
): HeaderNotice? {
    if (apps.isEmpty()) return null
    return HeaderNotice(
        HeaderSlot.SPECIAL_ACCESS,
        stringResource(R.string.access_notice_title),
        apps.joinToString(", ") { it.label },
        R.drawable.ic_stat_nonno,
        action = stringResource(R.string.notice_see),
        onClick = onOpen,
    )
}
