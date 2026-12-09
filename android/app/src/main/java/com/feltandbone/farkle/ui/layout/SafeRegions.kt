package com.feltandbone.farkle.ui.layout

import androidx.compose.ui.geometry.Rect

internal data class FoldPartition(val vertical: Boolean, val start: Float, val end: Float)

/** Translate window coordinates into this app region, including centered/split windows. */
internal fun partitionAtFold(window: Rect, fold: Rect, vertical: Boolean): FoldPartition? {
    if (window.width <= 0 || window.height <= 0) return null
    return if (vertical) {
        if (fold.center.x <= window.left || fold.center.x >= window.right || fold.bottom <= window.top || fold.top >= window.bottom) null
        else FoldPartition(true, (fold.left - window.left).coerceIn(0f, window.width), (fold.right - window.left).coerceIn(0f, window.width))
    } else {
        if (fold.center.y <= window.top || fold.center.y >= window.bottom || fold.right <= window.left || fold.left >= window.right) null
        else FoldPartition(false, (fold.top - window.top).coerceIn(0f, window.height), (fold.bottom - window.top).coerceIn(0f, window.height))
    }
}

internal data class EdgeClearance(val left: Float = 0f, val top: Float = 0f, val right: Float = 0f, val bottom: Float = 0f)

internal fun cutoutClearance(region: Rect, windowWidth: Float, windowHeight: Float,
    safe: EdgeClearance, cutouts: List<Rect>): EdgeClearance {
    if (cutouts.none { it.overlaps(region) }) return EdgeClearance()
    return EdgeClearance(
        (safe.left - region.left).coerceAtLeast(0f),
        (safe.top - region.top).coerceAtLeast(0f),
        (region.right - (windowWidth - safe.right)).coerceAtLeast(0f),
        (region.bottom - (windowHeight - safe.bottom)).coerceAtLeast(0f),
    )
}
