package com.feltandbone.farkle.ui.layout

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import kotlinx.coroutines.flow.flowOf

internal val LocalWindowFolds = staticCompositionLocalOf<List<FoldingFeature>?> { null }

/** WindowManager reports window coordinates, including on dual-screen devices. */
@Composable
internal fun rememberWindowFolds(): List<FoldingFeature> {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val flow = remember(context, lifecycle) {
        val activity = context.activity()
        if (activity == null) flowOf(WindowLayoutInfo(emptyList()))
        else WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).flowWithLifecycle(lifecycle)
    }
    val info by flow.collectAsState(initial = WindowLayoutInfo(emptyList()))
    // Flat flexible folds also keep the scorebook and entry on their own sides.
    return info.displayFeatures.filterIsInstance<FoldingFeature>()
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
