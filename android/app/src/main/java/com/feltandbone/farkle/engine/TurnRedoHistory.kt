package com.feltandbone.farkle.engine

import com.feltandbone.farkle.model.Game

/** Session-only undo branches. Game is immutable, so each checkpoint is an exact state. */
class TurnRedoHistory {
    data class Checkpoint(val game: Game, val hotDice: Boolean)
    private val checkpoints = mutableListOf<Checkpoint>()
    fun canRedo(gameId: String): Boolean = checkpoints.lastOrNull()?.game?.id == gameId
    fun record(before: Game, after: Game, hotDice: Boolean) {
        if (before != after) checkpoints.add(Checkpoint(before, hotDice))
    }
    fun clear() = checkpoints.clear()
    fun restore(current: Game): Checkpoint? {
        if (!canRedo(current.id)) return null
        val checkpoint = checkpoints.removeAt(checkpoints.lastIndex)
        // A live viewer may have supplied a photo since Undo. Keep identity metadata current.
        val players = checkpoint.game.players.map { saved ->
            val latest = current.player(saved.id)
            if (latest == null) saved else saved.copy(photoBase64 = latest.photoBase64)
        }
        return checkpoint.copy(game = checkpoint.game.copy(players = players))
    }
}
