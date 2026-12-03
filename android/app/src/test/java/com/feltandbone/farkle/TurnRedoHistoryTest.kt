package com.feltandbone.farkle

import com.feltandbone.farkle.engine.GameEngine
import com.feltandbone.farkle.engine.TurnRedoHistory
import com.feltandbone.farkle.model.*
import org.junit.Assert.*
import org.junit.Test

class TurnRedoHistoryTest {
    private fun game(target: Int = 10000) = Game.create("Redo", target, HouseRules(), listOf(
        Player(name = "Maya", avatarIndex = 0, orderIndex = 0), Player(name = "Jules", avatarIndex = 1, orderIndex = 1)))

    @Test fun exactBankPendingAndHotDiceStateReturns() {
        val history = TurnRedoHistory()
        var before = GameEngine.bank(GameEngine.addToPending(game(),500), hotDice = true)
        before = GameEngine.addToPending(before,350)
        assertFalse(history.canRedo(before.id))
        val undone = GameEngine.undoLast(before)
        history.record(before,undone,true)
        assertTrue(history.canRedo(before.id))
        val redo = history.restore(undone)!!
        assertEquals(before,redo.game); assertTrue(redo.hotDice)
        assertFalse(history.canRedo(before.id))
    }

    @Test fun multipleUndosRedoFinalRoundAndWin() {
        val history = TurnRedoHistory()
        val final = GameEngine.bank(GameEngine.addToPending(game(1000),1000))
        val winner = GameEngine.bust(final)
        val firstUndo = GameEngine.undoLast(winner)
        history.record(winner,firstUndo,false)
        val secondUndo = GameEngine.undoLast(firstUndo)
        history.record(firstUndo,secondUndo,false)
        val firstRedo = history.restore(secondUndo)!!.game
        assertEquals(firstUndo,firstRedo)
        assertEquals(winner,history.restore(firstRedo)!!.game)
    }

    @Test fun clearAndNoOpUndoDoNotOfferRedo() {
        val history = TurnRedoHistory();val initial = game()
        history.record(initial,GameEngine.undoLast(initial),false)
        assertFalse(history.canRedo(initial.id))
        val banked = GameEngine.bank(GameEngine.addToPending(initial,500))
        history.record(banked,GameEngine.undoLast(banked),false)
        history.clear();assertFalse(history.canRedo(initial.id));assertNull(history.restore(initial))
    }
}
