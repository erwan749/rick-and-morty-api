package org.mathieu.cleanrmapi.ui.core.extensions

import android.content.Context
import android.os.Vibrator

/**
 * Take the phone's vibration function
 */
fun Context.getVibrator() : Vibrator =
    getSystemService(Vibrator::class.java)