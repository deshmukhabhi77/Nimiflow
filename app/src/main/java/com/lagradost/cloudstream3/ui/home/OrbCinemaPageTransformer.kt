package com.lagradost.cloudstream3.ui.home

import android.view.View
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.card.MaterialCardView
import com.lagradost.cloudstream3.R

/** Native ViewPager2 peeking coverflow. No bitmap allocation or network work while swiping. */
internal class OrbCinemaPageTransformer : ViewPager2.PageTransformer {
    override fun transformPage(page: View, position: Float) {
        val t = OrbCinemaGeometry.transform(position)
        val density = page.resources.displayMetrics.density
        page.cameraDistance = 8000f * density
        page.scaleX = t.scale
        page.scaleY = t.scale
        page.rotationY = t.rotationY
        page.translationX = t.shift * page.width
        page.alpha = t.alpha
        page.translationZ = if (t.selected) 8f * density else 0f
        page.findViewById<MaterialCardView>(R.id.cinema_poster_card)?.let { card ->
            val color = ContextCompat.getColor(page.context,
                if (t.selected) R.color.nimiflow_cinema_blue else R.color.nimiflow_cinema_edge)
            if (card.strokeColor != color) card.setStrokeColor(color)
        }
    }
}
