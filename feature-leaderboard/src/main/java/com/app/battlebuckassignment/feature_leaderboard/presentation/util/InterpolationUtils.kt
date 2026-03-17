package com.app.battlebuckassignment.feature_leaderboard.presentation.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp as lerpDp

/**
 * Linearly interpolates between this value and [stop] by [fraction].
 */
fun Float.smoothTo(stop: Float, fraction: Float): Float {
    return this + fraction * (stop - this)
}

/**
 * Linearly interpolates between this Dp value and [stop] by [fraction].
 */
fun Dp.smoothTo(stop: Dp, fraction: Float): Dp {
    return lerpDp(this, stop, fraction)
}
