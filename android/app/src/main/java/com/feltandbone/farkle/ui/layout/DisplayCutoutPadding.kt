package com.feltandbone.farkle.ui.layout

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat

/** Reclaim the space beside a notch when this region doesn't cross the notch. */
internal fun Modifier.avoidDisplayCutouts(): Modifier = composed {
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val density = LocalDensity.current
    val view = LocalView.current
    val cutout = WindowInsets.displayCutout
    // Reading Compose's insets also observes rotation/cutout changes.
    val left = cutout.getLeft(density, androidx.compose.ui.unit.LayoutDirection.Ltr)
    val right = cutout.getRight(density, androidx.compose.ui.unit.LayoutDirection.Ltr)
    val top = cutout.getTop(density)
    val bottom = cutout.getBottom(density)
    val rectangles = ViewCompat.getRootWindowInsets(view)?.displayCutout?.boundingRects
    val region = bounds
    val safe = EdgeClearance(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
    val clearance = if (region == null || rectangles == null) safe else cutoutClearance(region,
        view.rootView.width.toFloat(), view.rootView.height.toFloat(), safe,
        rectangles.map { Rect(it.left.toFloat(), it.top.toFloat(), it.right.toFloat(), it.bottom.toFloat()) })
    this.onGloballyPositioned { bounds = it.boundsInWindow() }.absolutePadding(
        left = with(density) { clearance.left.toDp() },
        right = with(density) { clearance.right.toDp() },
        top = with(density) { clearance.top.toDp() },
        bottom = with(density) { clearance.bottom.toDp() },
    )
}
