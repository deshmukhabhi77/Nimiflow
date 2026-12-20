package com.lagradost.cloudstream3.ui

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class NimiflowOrbNavigationTest {
    private fun luminance(color: Int): Double {
        fun channel(value: Int): Double {
            val component = value / 255.0
            return if (component <= 0.04045) component / 12.92 else ((component + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel((color ushr 16) and 255) +
            0.7152 * channel((color ushr 8) and 255) +
            0.0722 * channel(color and 255)
    }

    private fun contrast(a: Int, b: Int): Double {
        val x = luminance(a)
        val y = luminance(b)
        return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05)
    }

    @Test
    fun darkPaletteKeepsActiveContentReadable() {
        val p = NimiflowOrbNavigation.palette(true)
        assertTrue(contrast(p.onOrb, p.orb) >= 4.5)
        assertTrue(contrast(p.activeLabel, p.dock) >= 4.5)
    }

    @Test
    fun lightPaletteKeepsActiveContentReadable() {
        val p = NimiflowOrbNavigation.palette(false)
        assertTrue(contrast(p.onOrb, p.orb) >= 4.5)
        assertTrue(contrast(p.activeLabel, p.dock) >= 4.5)
    }

    @Test
    fun bothPalettesKeepInactiveIconsDistinctAndReadable() {
        for (dark in listOf(true, false)) {
            val p = NimiflowOrbNavigation.palette(dark)
            assertTrue(contrast(p.inactive, p.dock) >= 3.0)
            assertTrue(contrast(p.orb, p.dock) >= 3.0)
            assertTrue(p.orb != p.dock)
        }
    }
}
