package com.lagradost.cloudstream3.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsDashboardLayoutTest {
    @Test fun retainsEveryExistingSettingsDestinationExactlyOnce() {
        val original = SettingsFragmentScreen.screens.map { it.navigation }
        val dashboard = SettingsDashboardLayout.tiles.map { it.navigation }
        assertEquals(6, dashboard.size)
        assertEquals(dashboard.size, dashboard.distinct().size)
        assertEquals(original.toSet(), dashboard.toSet())
    }

    @Test fun adaptsPhoneTilesAtSmallWidthsAndLargeText() {
        assertEquals(1, SettingsDashboardLayout.columns(260f, 1f, false))
        assertEquals(2, SettingsDashboardLayout.columns(360f, 1f, false))
        assertEquals(1, SettingsDashboardLayout.columns(360f, 1.6f, false))
    }

    @Test fun usesWideTvGridWithoutLosingTiles() {
        assertEquals(3, SettingsDashboardLayout.columns(900f, 1f, true))
        assertEquals(2, SettingsDashboardLayout.columns(600f, 1f, true))
        assertEquals(1, SettingsDashboardLayout.columns(900f, 1.6f, true))
    }
}
