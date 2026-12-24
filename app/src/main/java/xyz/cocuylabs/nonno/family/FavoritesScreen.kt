package xyz.cocuylabs.nonno.family

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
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
import xyz.cocuylabs.nonno.ui.ActionRow
import xyz.cocuylabs.nonno.ui.ConfirmRemove
import xyz.cocuylabs.nonno.ui.InfoNote
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Space

/**
 * The person's Favorites (plan 002): one big button per person. They call even with Phone hidden (D3); with
 * CALL_PHONE denied the dialer opens with the number typed. Empty, it says so and offers to call the helper.
 */
@Composable
internal fun FavoritesScreen(
    favorites: List<Favorite>,
    helperE164: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<String?>(null) }
    val callPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            pending?.let { MessageIntents.openCall(context, it, canCall = granted) }
        }
    val call: (String) -> Unit = { e164 ->
        val allowed =
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
                PackageManager.PERMISSION_GRANTED
        if (allowed) {
            MessageIntents.openCall(context, e164, canCall = true)
        } else {
            pending = e164
            callPermission.launch(Manifest.permission.CALL_PHONE)
        }
    }
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.favorites_title))
        if (favorites.isEmpty()) {
            Text(stringResource(R.string.favorites_empty), style = NonnoType.body)
            if (helperE164 != null) WideButton(stringResource(R.string.call_helper), { call(helperE164) })
        }
        favorites.forEach { favorite ->
            Text(favorite.name, style = NonnoType.title)
            ActionCallButton(stringResource(R.string.favorites_call, favorite.name)) { call(favorite.e164) }
        }
    }
}

@Composable
private fun ActionCallButton(
    label: String,
    onClick: () -> Unit,
) {
    WideButton(label, onClick, action = true)
}

/** The helper's list, behind the PIN: add from contacts or by number, move up or down, remove (plan 002). */
@Composable
internal fun FavoritesEditScreen(
    favorites: List<Favorite>,
    onAdd: (Favorite) -> Unit,
    onTypeNumber: () -> Unit,
    onMove: (Int, Int) -> Unit,
    onRemove: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // The system contact picker grants access to the one picked number: no contacts permission needed.
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data ?: return@rememberLauncherForActivityResult
            pickedFavorite(context, uri)?.let(onAdd)
        }
    val full = favorites.size >= FavoriteList.MAX
    NonnoScreen(modifier, onBack = onBack) {
        ScreenHeader(stringResource(R.string.favorites_edit_title))
        InfoNote(
            explanation = stringResource(R.string.favorites_edit_body),
            example = stringResource(R.string.favorites_button_hint),
        )
        favorites.forEachIndexed { index, favorite ->
            Text(favorite.name, style = NonnoType.label)
            Text(
                HelperNumbers.display(favorite.e164),
                style = NonnoType.help,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                if (index > 0) {
                    WideButton(
                        stringResource(R.string.favorites_up),
                        { onMove(index, -1) },
                        Modifier.weight(1f),
                        filled = false,
                    )
                }
                if (index < favorites.lastIndex) {
                    WideButton(
                        stringResource(R.string.favorites_down),
                        { onMove(index, 1) },
                        Modifier.weight(1f),
                        filled = false,
                    )
                }
            }
            ConfirmRemove(
                stringResource(R.string.favorites_remove, favorite.name),
                stringResource(R.string.favorites_remove_question, favorite.name),
            ) { onRemove(favorite.e164) }
        }
        if (full) {
            Text(stringResource(R.string.favorites_full), style = NonnoType.body)
        } else {
            ActionRow(stringResource(R.string.favorites_add_contact)) {
                picker.launch(
                    android.content.Intent(
                        android.content.Intent.ACTION_PICK,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    ),
                )
            }
            ActionRow(stringResource(R.string.favorites_add_number), onTypeNumber)
        }
    }
}

private fun pickedFavorite(
    context: android.content.Context,
    uri: Uri,
): Favorite? =
    runCatching {
        context.contentResolver
            .query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ),
                null,
                null,
                null,
            )?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                val number = cursor.getString(0).orEmpty()
                val name = cursor.getString(1).orEmpty()
                val e164 = HelperNumbers.toE164(number, HomeRegion.numberRegion(context)) ?: return@use null
                Favorite(e164, name.ifBlank { HelperNumbers.display(e164) })
            }
    }.getOrNull()
