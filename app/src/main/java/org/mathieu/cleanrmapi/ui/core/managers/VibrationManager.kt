package org.mathieu.cleanrmapi.ui.core.managers

import android.content.Context
import android.os.VibrationEffect
import org.mathieu.cleanrmapi.ui.core.extensions.getVibrator

/**
 * Encapsulates the device vibration so that neither the UI nor the ViewModel
 * talk to Android hardware services directly.
 *
 * Injected by Koin with the application [Context]; the vibrator itself is
 * obtained through the [getVibrator] extension. Requires the
 * `android.permission.VIBRATE` permission, declared in the Manifest
 * (normal permission, granted at install time).
 *
 * @property context Application context used to reach the vibrator service.
 */
class VibrationManager(private val context: Context) {

    fun vibrate() {
        context.getVibrator().vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}