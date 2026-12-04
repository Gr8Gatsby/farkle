package com.feltandbone.farkle

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.data.GameStore
import com.feltandbone.farkle.model.*
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.screens.ActiveGameScreen
import com.feltandbone.farkle.ui.theme.FarkleTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TabletParityTest {
    @get:Rule val compose = createComposeRule()

    @Test fun correctionsRedoAndReferenceRemainReachable() {
        val app = fixtureApplication()
        val players = listOf("Maya", "Jules", "Camille").mapIndexed { i, name -> Player(name = name, avatarIndex = i, orderIndex = i, bankedScore = listOf(1900,700,1000)[i]) }
        val actions = players.mapIndexed { i,p -> ActionLogEntry(playerId = p.id, kind = ActionKind.BANK, amount = p.bankedScore, timestamp = System.currentTimeMillis() - (3 - i) * 65000L, orderIndex = i, roundNumber = 1, pendingTurnAtAction = p.bankedScore) }
        GameStore(app).saveActiveGame(Game.create("Parity",10000,HouseRules(),players).copy(actions = actions, pendingTurnScore = 350))
        val vm = AppViewModel(app)
        var wide = false
        compose.setContent {
            FarkleTheme {
                wide = LocalConfiguration.current.screenWidthDp >= 1000
                Box(Modifier.widthIn(max = 1280.dp).fillMaxSize()) { ActiveGameScreen(vm) }
            }
        }
        try {
            compose.runOnIdle { vm.markPendingHotDice() }
            compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
            compose.onNodeWithContentDescription("Edit scoring entry: Maya +1,900").performScrollTo().performClick()
            compose.onNodeWithText("Points").performTextReplacement("2250")
            compose.onNodeWithText("Saving resets this turn to 0.").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Save").performScrollTo().performClick()
            compose.runOnIdle {
                assertEquals(2250, vm.activeGame!!.players[0].bankedScore)
                assertEquals(700, vm.activeGame!!.players[1].bankedScore)
                assertEquals(1000, vm.activeGame!!.players[2].bankedScore)
                // A correction rebuilds the pending turn: its old hot-dice flag must not leak.
                vm.addToPending(500); vm.bank()
                assertFalse(vm.activeGame!!.orderedActions.last().hotDice)
                vm.undoLast(); vm.clearPending()
            }
            compose.onNodeWithContentDescription("Undo last turn").performClick()
            compose.onNodeWithContentDescription("Redo last undo").performClick()
            compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
            compose.onNodeWithContentDescription("Edit scoring entry: Maya +2,250").performScrollTo().performClick()
            compose.onNodeWithText("Undo", substring = false).performScrollTo().performClick()
            compose.runOnIdle { assertTrue(vm.activeGame!!.players.all { it.bankedScore == 0 }) }
            compose.onNodeWithContentDescription("Redo last undo").performClick()
            compose.runOnIdle { assertEquals(2250, vm.activeGame!!.players[0].bankedScore); assertEquals(3,vm.activeGame!!.actions.size) }
            compose.onNodeWithContentDescription("Undo last turn").performClick()
            compose.onNode(hasText("50") and hasClickAction()).performClick()
            compose.onNodeWithContentDescription("Redo last undo").assertDoesNotExist()
            if (wide) {
                compose.onNodeWithContentDescription("Close Scoring Dice").performClick()
                compose.onNodeWithContentDescription("Close Scoring Dice").assertDoesNotExist()
                compose.onNodeWithContentDescription("Toggle Scoring Dice").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Closed")).performClick()
                compose.onNodeWithContentDescription("Close Scoring Dice").assertIsDisplayed()
                val before = vm.activeGame!!.pendingTurnScore
                compose.onNodeWithContentDescription("Add Single five, 50 points").performClick()
                compose.runOnIdle { assertEquals(before+50,vm.activeGame!!.pendingTurnScore) }
                compose.onNodeWithContentDescription("Close Scoring Dice").performClick()
                compose.runOnIdle { vm.clearPending(); vm.addToPending(10000); vm.bank() }
                compose.onNodeWithContentDescription("Toggle Scoring Dice").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Closed")).performClick()
                compose.onNodeWithContentDescription("Close Scoring Dice").assertIsDisplayed()
            }
        } finally { compose.runOnIdle { vm.stopHosting() } }
    }
}
