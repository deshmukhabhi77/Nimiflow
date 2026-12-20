package com.lagradost.cloudstream3.ui.settings

import com.lagradost.cloudstream3.R

internal object SettingsDashboardLayout {
    data class Tile(
        val navigation: Int,
        val title: Int,
        val summary: Int,
        val darkAccent: Long,
        val lightAccent: Long,
        val icon: Int? = null,
    )

    val tiles = listOf(
        Tile(R.id.action_navigation_global_to_navigation_settings_general,
            R.string.category_general, R.string.nimiflow_dashboard_general,
            0xFF8AB4F8L, 0xFF27549BL),
        Tile(R.id.action_navigation_global_to_navigation_settings_player,
            R.string.category_player, R.string.nimiflow_dashboard_player,
            0xFFC4B5FDL, 0xFF6242A2L),
        Tile(R.id.action_navigation_global_to_navigation_settings_ui,
            R.string.nimiflow_dashboard_appearance, R.string.nimiflow_dashboard_appearance_summary,
            0xFFFDA4AFL, 0xFF983F57L),
        Tile(R.id.action_navigation_global_to_navigation_settings_extensions,
            R.string.pref_category_extensions, R.string.nimiflow_dashboard_extensions,
            0xFFFDBA74L, 0xFF8C4B11L),
        Tile(R.id.action_navigation_global_to_navigation_settings_account,
            R.string.nimiflow_dashboard_security, R.string.nimiflow_dashboard_security_summary,
            0xFF86EFACL, 0xFF266A42L),
        Tile(R.id.action_navigation_global_to_navigation_settings_updates,
            R.string.nimiflow_dashboard_backup, R.string.nimiflow_dashboard_backup_summary,
            0xFF67E8F9L, 0xFF166475L, R.drawable.save_as_24px),
    )

    // One column at narrow widths or large font sizes; TV adapts to wide displays.
    fun columns(widthDp: Float, fontScale: Float, isTv: Boolean): Int = when {
        widthDp < 300f || fontScale >= 1.4f -> 1
        isTv && widthDp >= 720f -> 3
        else -> 2
    }
}
