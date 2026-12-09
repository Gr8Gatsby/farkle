import XCTest
import SwiftData
@testable import Farkle

@MainActor
final class GameRecoveryTests: XCTestCase {
    private var container: ModelContainer!
    private var game: Game!
    private var engine: GameEngine!

    override func setUp() async throws {
        container = Persistence.previewContainer()
        game = Game(name: "Recovery", targetScore: 1000, rules: .default,
            players: ["Maya", "Jules", "Theo"].enumerated().map {
                Player(name: $0.element, avatarIndex: $0.offset, orderIndex: $0.offset)
            })
        container.mainContext.insert(game)
        engine = GameEngine(game: game, context: container.mainContext)
    }

    func testCorrectionPreservesCurrentTurnAfterReorder() throws {
        engine.addToPending(500); engine.bank()
        let bank = try XCTUnwrap(game.orderedActions.first)
        engine.addToPending(300); engine.addToPending(50)
        engine.reorderPlayers(by: game.orderedPlayers.reversed().map(\.id))
        let active = game.activePlayer?.id
        XCTAssertTrue(engine.setActionAmount(actionID: bank.id, newAmount: 600))
        XCTAssertEqual(game.pendingTurnScore, 350)
        XCTAssertEqual(game.pendingRollCount, 2)
        XCTAssertEqual(game.activePlayer?.id, active)
        XCTAssertEqual(game.players.first { $0.name == "Maya" }?.bankedScore, 600)
    }

    func testUndoRestoresActionPlayerAfterReorderingAndCanRedo() throws {
        let history = TurnRedoHistory()
        engine = GameEngine(game: game, context: container.mainContext, redoHistory: history)
        let seats = game.orderedPlayers
        engine.addToPending(500); engine.bank()
        engine.reorderPlayers(by: [seats[2].id, seats[0].id, seats[1].id])
        engine.addToPending(350)
        XCTAssertTrue(engine.undoLast())
        XCTAssertEqual(game.activePlayer?.id, seats[0].id)
        XCTAssertEqual(game.pendingTurnScore, 500)
        XCTAssertTrue(engine.redoLast())
        XCTAssertEqual(game.activePlayer?.id, seats[1].id)
        XCTAssertEqual(game.pendingTurnScore, 350)
    }

    func testHistoryRowUndoRestoresTheSelectedPlayer() throws {
        let seats = game.orderedPlayers
        engine.addToPending(500); engine.bank()
        let bank = try XCTUnwrap(game.orderedActions.first)
        engine.bust()
        engine.reorderPlayers(by: [seats[2].id, seats[0].id, seats[1].id])
        XCTAssertTrue(engine.undo(actionID: bank.id))
        XCTAssertEqual(game.activePlayer?.id, seats[0].id)
        XCTAssertEqual(game.pendingTurnScore, 500)
        XCTAssertTrue(game.actions.isEmpty)
    }

    func testTriggerWinsTieFromALaterSeatAndRanksFirst() {
        engine.addToPending(500); engine.bank()
        engine.addToPending(1000); engine.bank()
        engine.bust()
        engine.addToPending(500); engine.bank()
        XCTAssertNotNil(game.endedAt)
        XCTAssertEqual(game.winnerPlayerID, game.orderedPlayers[1].id)
        XCTAssertEqual(game.rankedPlayers.map(\.name), ["Jules", "Maya", "Theo"])
    }

    func testFinalQueueExcludesCompletedTurnsAndClearsAfterGameOver() {
        engine.addToPending(1000); engine.bank()
        XCTAssertEqual(game.remainingFinalRoundPlayers.map(\.name), ["Jules", "Theo"])
        engine.bust()
        XCTAssertEqual(game.remainingFinalRoundPlayers.map(\.name), ["Theo"])
        engine.bust()
        XCTAssertTrue(game.remainingFinalRoundPlayers.isEmpty)
        engine.undoLast()
        XCTAssertEqual(game.remainingFinalRoundPlayers.map(\.name), ["Theo"])
    }

    func testCorrectionCrossingTargetCreatesMarkerAndPreservesLaterTurns() throws {
        engine.addToPending(500); engine.bank()
        let bank = try XCTUnwrap(game.orderedActions.first)
        engine.addToPending(600); engine.bank()
        engine.addToPending(350)
        XCTAssertTrue(engine.setActionAmount(actionID: bank.id, newAmount: 1200))
        XCTAssertTrue(game.isInFinalRound)
        XCTAssertEqual(game.finalRoundTriggeredByPlayerID, game.orderedPlayers[0].id)
        XCTAssertEqual(game.finalRoundTurnsRemaining, 1)
        XCTAssertEqual(game.remainingFinalRoundPlayers.map(\.name), ["Theo"])
        XCTAssertEqual(game.pendingTurnScore, 350)
        XCTAssertEqual(game.orderedPlayers.map(\.bankedScore), [1200, 600, 0])
        XCTAssertEqual(game.orderedActions.map(\.kind), [.bank, .startFinalRound, .bank])
        XCTAssertEqual(game.orderedActions.map(\.orderIndex), [0, 1, 2])
        engine.bust()
        XCTAssertNotNil(game.endedAt)
    }

    func testCorrectionBelowTargetRemovesStaleMarkersAndReopensGame() throws {
        engine.addToPending(1000); engine.bank()
        let bank = try XCTUnwrap(game.orderedActions.first)
        engine.bust(); engine.bust()
        XCTAssertNotNil(game.endedAt)
        XCTAssertTrue(engine.setActionAmount(actionID: bank.id, newAmount: 500))
        XCTAssertNil(game.finalRoundTriggeredByPlayerID)
        XCTAssertNil(game.endedAt)
        XCTAssertNil(game.winnerPlayerID)
        XCTAssertEqual(game.activePlayer?.name, "Maya")
        XCTAssertEqual(game.actions.count, 3)
        XCTAssertEqual(try container.mainContext.fetchCount(FetchDescriptor<ActionLogEntry>()), 3)
    }

    func testCorrectionCanMoveTriggerAndFinishFromAlreadyRecordedTurns() throws {
        // These turns were recorded before discovering the earlier target crossing.
        engine.addToPending(500); engine.bank()
        let first = try XCTUnwrap(game.orderedActions.first)
        engine.addToPending(600); engine.bank()
        let second = try XCTUnwrap(game.orderedActions.last)
        engine.bust(); engine.addToPending(500); engine.bank()
        XCTAssertTrue(engine.setActionAmount(actionID: second.id, newAmount: 1200))
        XCTAssertEqual(game.finalRoundTriggeredByPlayerID, game.orderedPlayers[1].id)
        XCTAssertNotNil(game.endedAt)
        XCTAssertTrue(engine.setActionAmount(actionID: first.id, newAmount: 1500))
        XCTAssertEqual(game.finalRoundTriggeredByPlayerID, game.orderedPlayers[0].id)
        XCTAssertEqual(game.winnerPlayerID, game.orderedPlayers[0].id)
        XCTAssertEqual(game.orderedPlayers.map(\.bankedScore), [2000, 1200, 0])
        XCTAssertEqual(game.actions.filter { $0.kind == .startFinalRound }.count, 1)
        XCTAssertEqual(game.actions.filter { $0.kind == .endGame }.count, 1)
        XCTAssertEqual(game.actions.filter { $0.kind == .bank || $0.kind == .bust }.count, 4)
    }
}
