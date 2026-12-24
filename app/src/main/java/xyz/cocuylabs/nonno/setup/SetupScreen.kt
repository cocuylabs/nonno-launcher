package xyz.cocuylabs.nonno.setup

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.family.HomeMode
import xyz.cocuylabs.nonno.family.callScreeningHeld
import xyz.cocuylabs.nonno.family.nonnoIsHome
import xyz.cocuylabs.nonno.family.openCallRole
import xyz.cocuylabs.nonno.family.openHomeRole
import xyz.cocuylabs.nonno.ui.FeatureToggle
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.SetupStepScreen
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.features.FeatureCatalog
import xyz.cocuylabs.nonno.ui.theme.NonnoType

/**
 * The first setup (plan 005). Each step opens what already lives in Settings (D2), and each can be skipped
 * (D3). Volver leaves and keeps where the helper was; Settings → About offers to go through it again.
 */
@Composable
internal fun SetupScreen(
    progress: SetupProgress,
    paired: Boolean,
    homeMode: HomeMode,
    onHomeMode: (HomeMode) -> Unit,
    onDone: (SetupStep) -> Unit,
    onSkip: (SetupStep) -> Unit,
    onPair: () -> Unit,
    onHomeTiles: () -> Unit,
    onAllowedApps: () -> Unit,
    onChecklist: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // Bumped when a system screen comes back, so each status line reads the phone again.
    var refresh by remember { mutableIntStateOf(0) }
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { refresh++ }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }
    val step = progress.next
    if (step == null) {
        Summary(progress, onFinish, modifier)
        return
    }
    val title =
        stringResource(
            when (step) {
                SetupStep.HOME_ROLE -> R.string.setup_home_title
                SetupStep.CALLS -> R.string.setup_calls_title
                SetupStep.PAIRING -> R.string.setup_pair_title
                SetupStep.HOME_LOOK -> R.string.setup_look_title
                SetupStep.APPS -> R.string.setup_apps_title
                SetupStep.PROTECTION -> R.string.setup_protect_title
            },
        )
    SetupStepScreen(
        number = progress.number,
        total = SetupProgress.TOTAL,
        title = title,
        onBack = onBack,
        onNext = { onDone(step) },
        onSkip = { onSkip(step) },
        modifier = modifier,
    ) {
        val done = stringResource(R.string.setup_done_line)
        when (step) {
            SetupStep.HOME_ROLE -> {
                InfoNote(explanation = stringResource(R.string.setup_home_body))
                val home = remember(refresh) { runCatching { nonnoIsHome(context) }.getOrDefault(false) }
                if (home) {
                    Text(done, style = NonnoType.body)
                } else {
                    WideButton(
                        stringResource(R.string.setup_home_action),
                        { openHomeRole(context, roleLauncher) },
                        filled = false,
                    )
                }
            }

            SetupStep.CALLS -> {
                InfoNote(explanation = stringResource(R.string.setup_calls_body))
                val calls = remember(refresh) { runCatching { callScreeningHeld(context) }.getOrNull() }
                if (calls == false) {
                    WideButton(
                        stringResource(R.string.setup_calls_action),
                        { openCallRole(context, roleLauncher) },
                        filled = false,
                    )
                }
                if (!granted(context, Manifest.permission.READ_CONTACTS, refresh)) {
                    WideButton(
                        stringResource(R.string.ban_allow_contacts),
                        { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                        filled = false,
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !granted(context, Manifest.permission.POST_NOTIFICATIONS, refresh)
                ) {
                    WideButton(
                        stringResource(R.string.setup_notifications_action),
                        { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        filled = false,
                    )
                }
            }

            SetupStep.PAIRING -> {
                InfoNote(explanation = stringResource(R.string.setup_pair_body))
                if (paired) {
                    Text(
                        done,
                        style = NonnoType.body,
                    )
                } else {
                    WideButton(stringResource(R.string.setup_pair_action), onPair, filled = false)
                }
            }

            SetupStep.HOME_LOOK -> {
                FeatureCatalog.features.firstOrNull { it.id == FeatureCatalog.HOME_MODE }?.let { feature ->
                    FeatureToggle(feature, if (homeMode == HomeMode.CLASSIC) 1 else 0) {
                        onHomeMode(if (it == 1) HomeMode.CLASSIC else HomeMode.BASIC)
                    }
                }
                WideButton(stringResource(R.string.setup_tiles_action), onHomeTiles, filled = false)
            }

            SetupStep.APPS -> {
                InfoNote(explanation = stringResource(R.string.setup_apps_body))
                WideButton(stringResource(R.string.setup_apps_action), onAllowedApps, filled = false)
            }

            SetupStep.PROTECTION -> {
                InfoNote(explanation = stringResource(R.string.setup_protect_body))
                WideButton(stringResource(R.string.setup_protect_action), onChecklist, filled = false)
            }
        }
    }
}

@Composable
private fun Summary(
    progress: SetupProgress,
    onFinish: () -> Unit,
    modifier: Modifier,
) {
    val names = SetupStep.entries.associateWith { stepName(it) }
    NonnoScreen(modifier) {
        ScreenHeader(stringResource(R.string.setup_summary_title))
        val done = SetupStep.entries.filter { it in progress.done }.mapNotNull { names[it] }
        val skipped = SetupStep.entries.filter { it in progress.skipped }.mapNotNull { names[it] }
        if (done.isNotEmpty()) {
            Text(
                stringResource(R.string.setup_summary_done, done.joinToString(", ")),
                style = NonnoType.body,
            )
        }
        if (skipped.isNotEmpty()) {
            Text(
                stringResource(R.string.setup_summary_skipped, skipped.joinToString(", ")),
                style = NonnoType.body,
            )
        }
        WideButton(stringResource(R.string.setup_finish), onFinish)
    }
}

@Composable
internal fun stepName(step: SetupStep): String =
    stringResource(
        when (step) {
            SetupStep.HOME_ROLE -> R.string.setup_home_title
            SetupStep.CALLS -> R.string.setup_calls_title
            SetupStep.PAIRING -> R.string.setup_pair_title
            SetupStep.HOME_LOOK -> R.string.setup_look_title
            SetupStep.APPS -> R.string.setup_apps_title
            SetupStep.PROTECTION -> R.string.setup_protect_title
        },
    )

@Composable
private fun granted(
    context: android.content.Context,
    permission: String,
    refresh: Int,
): Boolean =
    remember(refresh, permission) {
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }
