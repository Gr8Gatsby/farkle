import Foundation
import Observation
import SwiftData

/// Session-only redo checkpoints. A new scoring operation starts a new branch.
@MainActor @Observable
final class TurnRedoHistory {
    private var checkpoints: [TurnCheckpoint] = []
    private(set) var restoredHotDice = false

    func canRedo(_ gameID: UUID) -> Bool { checkpoints.last?.gameID == gameID }
    func record(_ game: Game, hotDice: Bool) { checkpoints.append(TurnCheckpoint(game: game, hotDice: hotDice)) }
    func clear() { checkpoints.removeAll() }

    func restore(_ game: Game, context: ModelContext) -> Bool {
        guard canRedo(game.id), let checkpoint = checkpoints.popLast() else { return false }
        checkpoint.restore(game, context: context)
        restoredHotDice = checkpoint.hotDice
        return true
    }
}

private struct TurnCheckpoint {
    let gameID: UUID
    let actions: [ActionRecord]
    let pending: Int
    let rolls: Int
    let announcementShown: Bool
    let hotDice: Bool
    let playerResults: [UUID: [Int]]
    let active: Int
    let finalTrigger: UUID?
    let finalRemaining: Int
    let winner: UUID?
    let endedAt: Date?

    init(game: Game, hotDice: Bool) {
        gameID = game.id
        actions = game.orderedActions.map(ActionRecord.init)
        pending = game.pendingTurnScore
        rolls = game.pendingRollCount
        announcementShown = game.finalRoundAnnouncementShown
        self.hotDice = hotDice
        playerResults = Dictionary(uniqueKeysWithValues: game.players.map { ($0.id, [$0.bankedScore, $0.hotDiceCount, $0.farkleCount]) })
        active = game.activePlayerIndex
        finalTrigger = game.finalRoundTriggeredByPlayerID
        finalRemaining = game.finalRoundTurnsRemaining
        winner = game.winnerPlayerID
        endedAt = game.endedAt
    }

    @MainActor func restore(_ game: Game, context: ModelContext) {
        let existing = Dictionary(uniqueKeysWithValues: game.actions.map { ($0.id, $0) })
        let ids = Set(actions.map(\.id))
        for entry in game.actions where !ids.contains(entry.id) { context.delete(entry) }
        game.actions = actions.map { record in
            if let entry = existing[record.id] { return entry }
            let entry = ActionLogEntry(playerID: record.playerID, kind: record.kind, amount: record.amount,
                orderIndex: record.order, roundNumber: record.round, hotDice: record.hotDice,
                pendingTurnAtAction: record.pending)
            entry.id = record.id
            entry.timestamp = record.timestamp
            return entry
        }
        for player in game.players {
            if let result = playerResults[player.id] {
                player.bankedScore = result[0]; player.hotDiceCount = result[1]; player.farkleCount = result[2]
            }
        }
        game.activePlayerIndex = active
        game.finalRoundTriggeredByPlayerID = finalTrigger
        game.finalRoundTurnsRemaining = finalRemaining
        game.winnerPlayerID = winner
        game.endedAt = endedAt
        game.pendingTurnScore = pending
        game.pendingRollCount = rolls
        game.finalRoundAnnouncementShown = announcementShown
        try? context.save()
    }
}

private struct ActionRecord {
    let id: UUID
    let playerID: UUID
    let kind: ActionKind
    let amount: Int
    let order: Int
    let round: Int
    let hotDice: Bool
    let pending: Int
    let timestamp: Date

    init(_ action: ActionLogEntry) {
        id = action.id; playerID = action.playerID; kind = action.kind
        amount = action.amount; order = action.orderIndex; round = action.roundNumber
        hotDice = action.hotDice; pending = action.pendingTurnAtAction; timestamp = action.timestamp
    }
}
