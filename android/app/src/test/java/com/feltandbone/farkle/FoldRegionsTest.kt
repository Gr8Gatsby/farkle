package com.feltandbone.farkle

import androidx.compose.ui.geometry.Rect
import com.feltandbone.farkle.ui.layout.*
import org.junit.Assert.*
import org.junit.Test

class FoldRegionsTest {
    @Test fun hingeUsesWindowOffsetAndReservesItsWholeWidth() {
        assertEquals(FoldPartition(true, 350f, 374f),
            partitionAtFold(Rect(100f, 24f, 1000f, 700f), Rect(450f, 0f, 474f, 724f), true))
    }
    @Test fun tabletopAcceptsZeroHeightFoldAndAvoidsStatusInsetTwice() {
        assertEquals(FoldPartition(false, 326f, 326f),
            partitionAtFold(Rect(0f, 24f, 900f, 700f), Rect(0f, 350f, 900f, 350f), false))
    }
    @Test fun foldOutsideSplitWindowDoesNotCreateASecondPane() {
        assertNull(partitionAtFold(Rect(500f, 24f, 1000f, 700f), Rect(450f, 0f, 450f, 724f), true))
        assertNull(partitionAtFold(Rect(0f, 0f, 450f, 700f), Rect(450f, 0f, 450f, 724f), true))
    }
    @Test fun lowerPadReclaimsTheSideCameraStrip() {
        val camera = listOf(Rect(0f, 130f, 80f, 200f))
        val safe = EdgeClearance(left = 80f)
        assertEquals(EdgeClearance(left = 60f), cutoutClearance(Rect(20f, 24f, 1000f, 400f), 1000f, 700f, safe, camera))
        assertEquals(EdgeClearance(), cutoutClearance(Rect(0f, 400f, 1000f, 700f), 1000f, 700f, safe, camera))
    }
    @Test fun rightCameraAndAlreadyInsetContentRemainSafe() {
        val camera = listOf(Rect(940f, 130f, 1000f, 200f))
        val safe = EdgeClearance(right = 60f)
        assertEquals(EdgeClearance(right = 60f), cutoutClearance(Rect(500f, 24f, 1000f, 400f), 1000f, 700f, safe, camera))
        assertEquals(EdgeClearance(), cutoutClearance(Rect(500f, 24f, 940f, 400f), 1000f, 700f, safe, camera))
    }
}
