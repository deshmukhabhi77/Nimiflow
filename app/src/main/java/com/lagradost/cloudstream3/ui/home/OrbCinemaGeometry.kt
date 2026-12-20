package com.lagradost.cloudstream3.ui.home

import kotlin.math.abs

/** Pure layout rules shared by the phone carousel and JVM regression tests. */
internal object OrbCinemaGeometry {
    data class Metrics(val sideInsetDp: Float, val heightDp: Float)
    data class Transform(val scale: Float, val rotationY: Float, val alpha: Float, val shift: Float, val selected: Boolean)

    fun metrics(widthDp: Float): Metrics {
        val safeWidth = widthDp.coerceAtLeast(1f)
        val posterWidth = (safeWidth * 0.68f).coerceAtMost(270f)
        return Metrics((safeWidth - posterWidth) / 2f, (posterWidth * 1.42f).coerceIn(180f, 384f))
    }

    fun transform(position: Float): Transform {
        val distance = abs(position).coerceAtMost(1f)
        val direction = position.coerceIn(-1f, 1f)
        return Transform(
            scale = 1f - 0.20f * distance,
            rotationY = -13f * direction,
            alpha = 1f - 0.27f * distance,
            shift = -0.09f * direction,
            selected = abs(position) < 0.12f
        )
    }

    /** At most five dots, sliding with the selected index as providers paginate. */
    fun visibleDots(count: Int, current: Int): IntRange {
        if (count <= 0) return IntRange.EMPTY
        val selected = current.coerceIn(0, count - 1)
        val start = (selected - 2).coerceIn(0, (count - 5).coerceAtLeast(0))
        return start until minOf(count, start + 5)
    }

    fun safePage(requested: Int, count: Int): Int =
        if (count <= 0) 0 else requested.coerceIn(0, count - 1)
}
