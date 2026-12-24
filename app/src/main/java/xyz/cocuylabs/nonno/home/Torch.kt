package xyz.cocuylabs.nonno.home

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

/**
 * The flashlight button (plan 011): the camera's torch, without the camera permission. It turns itself off after
 * ten minutes. A phone without a flash never shows the button (rule 6).
 */
object Torch {
    private val OFF_AFTER = TimeUnit.MINUTES.toMillis(10)
    private val _on = MutableStateFlow(false)
    val on: StateFlow<Boolean> = _on.asStateFlow()
    private val handler = Handler(Looper.getMainLooper())
    private var watching = false

    fun available(context: Context): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH) && cameraId(context) != null

    fun toggle(context: Context) = set(context, !_on.value)

    private fun set(
        context: Context,
        wanted: Boolean,
    ) {
        val app = context.applicationContext
        val manager = app.getSystemService(CameraManager::class.java) ?: return
        val id = cameraId(app) ?: return
        watch(manager)
        val done = runCatching { manager.setTorchMode(id, wanted) }.isSuccess
        if (!done) return
        _on.value = wanted
        handler.removeCallbacksAndMessages(null)
        if (wanted) handler.postDelayed({ set(app, false) }, OFF_AFTER)
    }

    // Another app or the quick settings tile can change the torch too; the button follows.
    private fun watch(manager: CameraManager) {
        if (watching) return
        watching = true
        manager.registerTorchCallback(
            object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(
                    cameraId: String,
                    enabled: Boolean,
                ) {
                    _on.value = enabled
                }
            },
            handler,
        )
    }

    private fun cameraId(context: Context): String? =
        runCatching {
            val manager = context.getSystemService(CameraManager::class.java) ?: return null
            manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
}
