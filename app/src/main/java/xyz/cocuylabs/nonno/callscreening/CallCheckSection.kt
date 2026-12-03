package xyz.cocuylabs.nonno.callscreening

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.theme.MinTouchTarget

/** Asks for the call-screening role. Below Android 10 that role does not exist. */
@Composable
fun CallCheckSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        Text(
            text = stringResource(R.string.help_check_calls_unavailable),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    var held by remember { mutableStateOf(context.holdsCallScreeningRole()) }
    val roleLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            held = context.holdsCallScreeningRole()
        }
    val notificationLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            launchRoleRequest(context, roleLauncher)
        }
    if (held) {
        Text(
            text = stringResource(R.string.help_check_calls_on),
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    OutlinedButton(
        onClick = {
            val needsNotification =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
            if (needsNotification) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                launchRoleRequest(context, roleLauncher)
            }
        },
        modifier = modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
    ) {
        Text(stringResource(R.string.help_check_calls), style = MaterialTheme.typography.labelLarge)
    }
}

private fun launchRoleRequest(
    context: Context,
    launcher: ActivityResultLauncher<Intent>,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
    val roles = context.getSystemService(RoleManager::class.java) ?: return
    if (!roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) || roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
        return
    }
    launcher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
}

private fun Context.holdsCallScreeningRole(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val roles = getSystemService(RoleManager::class.java) ?: return false
    return roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}
