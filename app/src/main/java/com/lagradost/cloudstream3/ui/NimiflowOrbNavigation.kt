package com.lagradost.cloudstream3.ui

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlin.math.roundToInt

internal object NimiflowOrbNavigation {
    data class Palette(
        val dock: Int,
        val stroke: Int,
        val orb: Int,
        val onOrb: Int,
        val inactive: Int,
        val activeLabel: Int
    )

    fun palette(dark: Boolean): Palette = if (dark) {
        Palette(0xFF161824.toInt(), 0xFF303B55.toInt(), 0xFF9AB9FF.toInt(), 0xFF10203D.toInt(), 0xFFC4C9D4.toInt(), 0xFF9AB9FF.toInt())
    } else {
        Palette(0xFFE9EFFE.toInt(), 0xFFC9D6ED.toInt(), 0xFF234F9C.toInt(), 0xFFF5F8FF.toInt(), 0xFF56657F.toInt(), 0xFF234F9C.toInt())
    }

    fun apply(view: BottomNavigationView, dark: Boolean) {
        val p = palette(dark)
        val density = view.resources.displayMetrics.density
        view.backgroundTintList = null
        view.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(p.dock)
            cornerRadius = 96f * density
            setStroke(density.roundToInt().coerceAtLeast(1), p.stroke)
        }
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf(android.R.attr.state_focused), intArrayOf())
        view.itemIconTintList = ColorStateList(states, intArrayOf(p.onOrb, p.activeLabel, p.inactive))
        view.itemTextColor = ColorStateList(states, intArrayOf(p.activeLabel, p.activeLabel, p.inactive))
        view.itemActiveIndicatorColor = ColorStateList.valueOf(p.orb)
        view.itemRippleColor = ColorStateList.valueOf((p.activeLabel and 0x00FFFFFF) or (34 shl 24))
    }
}
