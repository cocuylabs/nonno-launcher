package xyz.cocuylabs.nonno.magnifier

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.TorchState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.ui.BackButton
import xyz.cocuylabs.nonno.ui.NonnoForm
import xyz.cocuylabs.nonno.ui.ScreenHeader
import xyz.cocuylabs.nonno.ui.WideButton
import xyz.cocuylabs.nonno.ui.theme.NonnoType
import xyz.cocuylabs.nonno.ui.theme.Radius
import xyz.cocuylabs.nonno.ui.theme.Space
import xyz.cocuylabs.nonno.ui.theme.Stroke

@Composable
internal fun MagnifierScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasCamera()) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
            granted = ok || context.hasCamera()
            asked = true
        }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) granted = context.hasCamera()
            }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    if (granted) {
        CameraMagnifier(onBack, modifier)
    } else {
        // After a «no» Android may stop showing its dialog; then only Nonno's page in Android settings can turn it on.
        val blocked =
            asked && context.findActivity()?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) != true
        NonnoForm(
            modifier = modifier,
            onBack = onBack,
            bottom = {
                if (blocked) {
                    WideButton(stringResource(R.string.magnifier_open_settings), { context.openAppDetails() })
                } else {
                    WideButton(
                        stringResource(R.string.magnifier_allow),
                        { launcher.launch(Manifest.permission.CAMERA) },
                    )
                }
            },
        ) {
            ScreenHeader(stringResource(R.string.tile_magnifier))
            Text(stringResource(R.string.magnifier_camera_body), style = NonnoType.body)
            if (blocked) Text(stringResource(R.string.magnifier_blocked_body), style = NonnoType.body)
        }
    }
}

@Composable
private fun CameraMagnifier(
    onBack: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val previewView =
        remember {
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                // A TextureView, so the rounded frame clips it and the frame can be copied for «Congelar».
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var failed by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(1f) }
    var light by remember { mutableStateOf(false) }
    var frozen by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(owner) {
        val bound =
            runCatching {
                val provider = ProcessCameraProvider.awaitInstance(context)
                val preview = Preview.Builder().build()
                preview.surfaceProvider = previewView.surfaceProvider
                // A tablet with only a front camera still gets a magnifier, mirrored but bigger.
                val lens =
                    if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                provider.unbindAll()
                provider.bindToLifecycle(owner, lens, preview)
            }.getOrNull()
        if (bound == null) {
            failed = true
            return@LaunchedEffect
        }
        camera = bound
        bound.cameraInfo.zoomState.observe(owner) { state ->
            zoom = state.zoomRatio
            maxZoom = state.maxZoomRatio
        }
        bound.cameraInfo.torchState.observe(owner) { light = it == TorchState.ON }
    }

    val hasLight = camera?.cameraInfo?.hasFlashUnit() == true
    val shape = RoundedCornerShape(Radius.card)
    val viewWords = stringResource(R.string.magnifier_view)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = Space.edge),
        ) {
            BackButton(onBack, Modifier.padding(top = Space.md))
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(shape)
                        .border(Stroke, MaterialTheme.colorScheme.outline, shape)
                        .semantics { contentDescription = viewWords },
                contentAlignment = Alignment.Center,
            ) {
                if (failed) {
                    Text(
                        stringResource(R.string.magnifier_failed),
                        style = NonnoType.body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(Space.lg),
                    )
                } else {
                    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                    frozen?.let {
                        Image(
                            it,
                            contentDescription = null,
                            Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(vertical = Space.md),
                verticalArrangement = Arrangement.spacedBy(Space.sm),
            ) {
                Text(
                    if (frozen != null) {
                        stringResource(R.string.magnifier_frozen)
                    } else {
                        stringResource(R.string.magnifier_zoom, zoomLabel(zoom))
                    },
                    style = NonnoType.label,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                val moving = camera != null && frozen == null
                Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                    WideButton(
                        stringResource(R.string.magnifier_closer),
                        { camera?.setZoom(MagnifierZoom.closer(zoom, maxZoom)) },
                        modifier = Modifier.weight(1f),
                        enabled = moving && MagnifierZoom.canGoCloser(zoom, maxZoom),
                    )
                    WideButton(
                        stringResource(R.string.magnifier_farther),
                        { camera?.setZoom(MagnifierZoom.farther(zoom, maxZoom)) },
                        modifier = Modifier.weight(1f),
                        enabled = moving && MagnifierZoom.canGoFarther(zoom),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                    if (hasLight) {
                        WideButton(
                            stringResource(if (light) R.string.magnifier_light_off else R.string.magnifier_light),
                            { camera?.setLight(!light) },
                            modifier = Modifier.weight(1f),
                            filled = false,
                        )
                    }
                    WideButton(
                        stringResource(if (frozen != null) R.string.magnifier_unfreeze else R.string.magnifier_freeze),
                        { frozen = if (frozen != null) null else previewView.bitmap?.asImageBitmap() },
                        modifier = Modifier.weight(1f),
                        enabled = camera != null,
                        filled = false,
                    )
                }
            }
        }
    }
}

/** The camera answers through its zoom and torch states; a call that fails changes nothing on screen (rule 6). */
private fun Camera.setZoom(ratio: Float): Boolean = runCatching { cameraControl.setZoomRatio(ratio) }.isSuccess

private fun Camera.setLight(on: Boolean): Boolean = runCatching { cameraControl.enableTorch(on) }.isSuccess

/** «2×», or «1,5×» in the phone's own decimal style. */
@Composable
private fun zoomLabel(ratio: Float): String {
    val locale = LocalLocale.current.platformLocale
    return if (ratio % 1f < 0.05f) ratio.toInt().toString() else String.format(locale, "%.1f", ratio)
}

private fun Context.hasCamera(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

private fun Context.openAppDetails(): Boolean =
    runCatching {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess
