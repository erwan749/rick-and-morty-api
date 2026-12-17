package org.mathieu.cleanrmapi.ui.core.extensions

import android.content.Context
import android.os.Vibrator

/**
 * Get the vibration service from this [Context]
 */
fun Context.getVibrator() : Vibrator =
    getSystemService(Vibrator::class.java)