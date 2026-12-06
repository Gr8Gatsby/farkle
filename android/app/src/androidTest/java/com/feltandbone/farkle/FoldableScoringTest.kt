package com.feltandbone.farkle

import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowLayoutInfo
import androidx.window.testing.layout.FoldingFeature as TestFold
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.feltandbone.farkle.data.GameStore
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.screens.ActiveGameScreen
import com.feltandbone.farkle.ui.theme.FarkleTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Test real WindowManager updates, including an off-center, opaque hinge. */
class FoldableScoringTest {
    @get:Rule(order = 0) val publisher = WindowLayoutInfoPublisherRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<ComponentActivity>()

    private fun start(large: Boolean = false, rtl: Boolean = false): AppViewModel {
        val app = fixtureApplication()
        val players = listOf("Maya", "Alexandria Catherine", "Camille").mapIndexed { i, name ->
            Player(name = name, avatarIndex = i, orderIndex = i)
        }
        val game = Game.create("Fold test", 10000, HouseRules(), players)
        GameStore(app).saveActiveGame(game)
        val vm = AppViewModel(app)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, if (large) 1.3f else 1f),
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                FarkleTheme { Box(Modifier.fillMaxSize()) { ActiveGameScreen(vm) } }
            }
        }
        return vm
    }

    private fun fold(vertical: Boolean, flat: Boolean = false): FoldingFeature {
        val width = compose.activity.resources.displayMetrics.widthPixels
        val feature = TestFold(activity = compose.activity, center = if (vertical) (width * .46f).toInt() else -1,
            size = 24, state = if (flat) FoldingFeature.State.FLAT else FoldingFeature.State.HALF_OPENED,
            orientation = if (vertical) FoldingFeature.Orientation.VERTICAL else FoldingFeature.Orientation.HORIZONTAL)
        publisher.overrideWindowLayoutInfo(WindowLayoutInfo(listOf(feature)))
        compose.waitUntil { compose.onAllNodesWithTag("scorebook-tray").fetchSemanticsNodes().isNotEmpty() }
        return feature
    }

    private fun assertAvoidsHinge(vertical: Boolean, rtl: Boolean = false) {
        compose.waitUntil(5000) {
            val board = compose.onAllNodesWithTag("scorebook-board").fetchSemanticsNodes().firstOrNull()?.boundsInRoot
            val tray = compose.onAllNodesWithTag("scorebook-tray").fetchSemanticsNodes().firstOrNull()?.boundsInRoot
            board != null && tray != null && if (!vertical) board.bottom + 23 <= tray.top
                else if (rtl) tray.right + 23 <= board.left else board.right + 23 <= tray.left
        }
        val board = compose.onNodeWithTag("scorebook-board").fetchSemanticsNode().boundsInRoot
        val tray = compose.onNodeWithTag("scorebook-tray").fetchSemanticsNode().boundsInRoot
        if (!vertical) assertTrue("tabletop panes overlap", board.bottom + 23 <= tray.top)
        else if (rtl) assertTrue("RTL panes overlap", tray.right + 23 <= board.left)
        else assertTrue("book panes overlap", board.right + 23 <= tray.left)
        compose.onNodeWithTag("bank-turn").assertIsDisplayed()
        compose.onNodeWithTag("farkle-turn").assertIsDisplayed()
    }

    @Test fun bankUndoRedoAndCustomEntrySurvivePostureChanges() {
        val vm = start()
        try {
            fold(vertical = true, flat = true); assertAvoidsHinge(true)
            compose.onNodeWithContentDescription("Add 350 points").performScrollTo().performClick()
            compose.onNodeWithContentDescription("Add 350 points").performClick()
            compose.onNodeWithTag("bank-turn").performClick()
            compose.runOnIdle { assertEquals(700, vm.activeGame!!.players[0].bankedScore) }
            compose.onNodeWithContentDescription("Undo last turn").performClick()
            compose.runOnIdle { assertTrue("Undo must make a redo checkpoint", vm.canRedo) }
            fold(vertical = false); assertAvoidsHinge(false)
            compose.runOnIdle { assertTrue("Posture must preserve redo", vm.canRedo) }
            compose.waitUntil(5000) { compose.onAllNodesWithContentDescription("Redo last undo").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Redo last undo").performClick()
            compose.runOnIdle { assertEquals(700, vm.activeGame!!.players[0].bankedScore); assertEquals(0, vm.activeGame!!.pendingTurnScore) }
            compose.onNodeWithContentDescription("Enter a custom amount").performScrollTo().performClick()
            compose.onNodeWithText("Points").performTextInput("125")
            fold(vertical = true)
            compose.onNodeWithText("125").assertExists()
            compose.onNodeWithText("Add", substring = false).performClick()
            publisher.overrideWindowLayoutInfo(WindowLayoutInfo(emptyList()))
            compose.waitForIdle()
            compose.runOnIdle { assertEquals(125, vm.activeGame!!.pendingTurnScore); assertEquals(700, vm.activeGame!!.players[0].bankedScore) }
            compose.onNodeWithTag("bank-turn").assertIsDisplayed()
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }

    @Test fun largerTextKeepsAmountsIntactAndActionsPinnedThroughFinalRound() {
        val vm = start(large = true)
        try {
            fold(vertical = false); assertAvoidsHinge(false)
            for (value in listOf("350", "1,000", "1,500")) {
                val node = compose.onNodeWithText(value).performScrollTo().assertIsDisplayed()
                val result = mutableListOf<TextLayoutResult>()
                node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(result) }
                assertTrue("$value overflows", result.isNotEmpty() && result.all { it.lineCount == 1 && !it.hasVisualOverflow })
                compose.onNodeWithTag("bank-turn").assertIsDisplayed()
            }
            compose.runOnIdle { vm.addToPending(10000); vm.bank() }
            compose.onNodeWithText("FINAL ROUND").assertIsDisplayed()
            assertAvoidsHinge(false)
            fold(vertical = true); assertAvoidsHinge(true)
            compose.onNodeWithContentDescription("Scoring guide").performScrollTo().assertIsDisplayed()
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }

    @Test fun rtlBookUsesThePhysicalHingeAndLogicalReadingOrder() {
        val vm = start(rtl = true)
        try { fold(vertical = true); assertAvoidsHinge(true, rtl = true) }
        finally { compose.runOnIdle { vm.stopHosting() } }
    }
}
