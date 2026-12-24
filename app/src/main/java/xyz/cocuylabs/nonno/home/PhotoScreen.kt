package xyz.cocuylabs.nonno.home

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.NonnoScreen
import xyz.cocuylabs.nonno.ui.theme.NonnoType

/** Plan 021, D5: the family photo full screen, with Volver fixed on top (rule 2). */
@Composable
internal fun PhotoScreen(
    photo: Bitmap?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NonnoScreen(modifier, onBack = onBack) {
        if (photo == null) {
            Text(stringResource(R.string.photo_gone), style = NonnoType.body)
        } else {
            val image = remember(photo) { photo.asImageBitmap() }
            Image(
                image,
                contentDescription = stringResource(R.string.photo_description),
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth,
            )
        }
    }
}
