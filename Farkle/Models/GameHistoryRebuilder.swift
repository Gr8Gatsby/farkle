import Foundation
import SwiftData

/// Replays scored turns and reconciles lifecycle markers after a correction or undo.
/// Current-player and pending input belong to the caller and are left intact.
@MainActor
struct GameHistoryRebuilder {
    let game: Game
    let context: ModelContext

    func rebuild() {
        let original = game.orderedActions
        let turns = original.filter { $0.kind == .bank || $0.kind == .bust }
        let oldTrigger = game.finalRoundTriggeredByPlayerID
        let announcementShown = game.finalRoundAnnouncementShown
        for player in game.players {
            player.bankedScore = 0
            player.hotDiceCount = 0
            player.farkleCount = 0
        }
        game.finalRoundTriggeredByPlayerID = nil
        game.finalRoundTurnsRemaining = 0
        game.winnerPlayerID = nil
        game.endedAt = nil

        var rebuilt: [ActionLogEntry] = []
        for turn in turns {
            rebuilt.append(turn)
            guard let player = game.players.first(where: { $0.id == turn.playerID }) else { continue }
            if turn.kind == .bank {
                player.bankedScore += turn.amount
                if turn.hotDice { player.hotDiceCount += 1 }
            } else {
                player.farkleCount += 1
            }
            if game.finalRoundTriggeredByPlayerID != nil {
                game.finalRoundTurnsRemaining = max(0, game.finalRoundTurnsRemaining - 1)
            } else if turn.kind == .bank, player.bankedScore >= game.targetScore {
                game.finalRoundTriggeredByPlayerID = player.id
                game.finalRoundTurnsRemaining = max(0, game.players.count - 1)
                rebuilt.append(marker(.startFinalRound, after: turn, playerID: player.id,
                    amount: 0, original: original))
            }
        }

        // Corrections retain every recorded score, including turns played before
        // the scorer discovered that an earlier bank had crossed the target.
        if game.finalRoundTriggeredByPlayerID != nil, game.finalRoundTurnsRemaining == 0,
           let lastTurn = turns.last, let winner = game.rankedPlayers.first {
            let end = marker(.endGame, after: lastTurn, playerID: winner.id,
                amount: winner.bankedScore, original: original)
            rebuilt.append(end)
            game.winnerPlayerID = winner.id
            game.endedAt = end.timestamp
        }
        game.finalRoundAnnouncementShown = game.finalRoundTriggeredByPlayerID == oldTrigger
            ? announcementShown : game.finalRoundTriggeredByPlayerID == nil

        let retainedIDs = Set(rebuilt.map(\.id))
        game.actions = rebuilt
        for (index, entry) in rebuilt.enumerated() { entry.orderIndex = index }
        for entry in original where !retainedIDs.contains(entry.id) { context.delete(entry) }
    }

    private func marker(_ kind: ActionKind, after turn: ActionLogEntry, playerID: UUID,
                        amount: Int, original: [ActionLogEntry]) -> ActionLogEntry {
        // Reuse a marker only when it still belongs to the same scoring turn.
        let index = original.firstIndex { $0.id == turn.id }
        let following = index.map { original.dropFirst($0 + 1).prefix(while: {
            $0.kind != .bank && $0.kind != .bust
        }) }
        let existing = following?.first { $0.kind == kind }
        let entry = existing ?? ActionLogEntry(playerID: playerID, kind: kind, amount: amount,
            orderIndex: 0, roundNumber: turn.roundNumber)
        entry.playerID = playerID
        entry.amount = amount
        if existing == nil { entry.timestamp = turn.timestamp }
        return entry
    }
}
