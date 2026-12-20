package com.lagradost.cloudstream3.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbCinemaGeometryTest {
    @Test
    fun responsiveStagePreservesPeekSpaceAndCapsPosterSize() {
        for (width in listOf(240f, 320f, 360f, 412f, 600f, 960f)) {
            val metrics = OrbCinemaGeometry.metrics(width)
            val poster = width - metrics.sideInsetDp * 2
            assertTrue(metrics.sideInsetDp > 0f)
            assertTrue(poster <= 270.01f)
            assertTrue(poster < width)
            assertTrue(metrics.heightDp in 180f..384f)
        }
    }

    @Test
    fun centeredPosterIsUndistortedAndFullyVisible() {
        val center = OrbCinemaGeometry.transform(0f)
        assertEquals(1f, center.scale, 0.001f)
        assertEquals(0f, center.rotationY, 0.001f)
        assertEquals(1f, center.alpha, 0.001f)
        assertTrue(center.selected)
    }

    @Test
    fun sidePostersAreSymmetricAndRemainVisible() {
        val left = OrbCinemaGeometry.transform(-1f)
        val right = OrbCinemaGeometry.transform(1f)
        assertEquals(left.scale, right.scale, 0.001f)
        assertEquals(left.rotationY, -right.rotationY, 0.001f)
        assertEquals(left.shift, -right.shift, 0.001f)
        assertEquals(left.alpha, right.alpha, 0.001f)
        assertTrue(right.scale in 0.7f..0.9f && right.alpha > 0.5f)
        assertFalse(left.selected)
        assertFalse(right.selected)
    }

    @Test
    fun paginationAndEmptyListsKeepSelectionInBounds() {
        assertTrue(OrbCinemaGeometry.visibleDots(0, 5).isEmpty())
        assertEquals(0..1, OrbCinemaGeometry.visibleDots(2, 1))
        assertEquals(3..7, OrbCinemaGeometry.visibleDots(8, 7))
        assertEquals(0..4, OrbCinemaGeometry.visibleDots(80, 0))
        assertTrue(39 in OrbCinemaGeometry.visibleDots(80, 39))
        assertEquals(0, OrbCinemaGeometry.safePage(-1, 3))
        assertEquals(2, OrbCinemaGeometry.safePage(9, 3))
        assertEquals(0, OrbCinemaGeometry.safePage(9, 0))
    }
}
