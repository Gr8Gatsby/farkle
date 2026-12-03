import XCTest
import SwiftData
@testable import Farkle

@MainActor
final class RedoTurnTests: XCTestCase {
    private func fixture(target: Int = 10000) throws -> (ModelContainer, Game, TurnRedoHistory) {
        let container = try ModelContainer(for: Game.self, Player.self, ActionLogEntry.self,
            configurations: ModelConfiguration(isStoredInMemoryOnly: true))
        let game = Game(name: "Redo", targetScore: target, rules: .default,
            players: [Player(name: "Maya", avatarIndex: 0, orderIndex: 0), Player(name: "Jules", avatarIndex: 1, orderIndex: 1)])
        container.mainContext.insert(game)
        return (container, game, TurnRedoHistory())
    }

    func testRedoRestoresBankPendingPointsAndHotDice() throws {
        let (container, game, history) = try fixture()
        let engine = GameEngine(game: game, context: container.mainContext, redoHistory: history)
        XCTAssertFalse(history.canRedo(game.id))
        engine.addToPending(500); engine.bank(hotDice: true)
        engine.addToPending(350)
        let ids = game.orderedActions.map(\.id)
        XCTAssertTrue(engine.undoLast(pendingHotDice: true))
        XCTAssertTrue(history.canRedo(game.id))
        XCTAssertTrue(engine.redoLast())
        XCTAssertEqual(game.orderedPlayers[0].bankedScore, 500)
        XCTAssertEqual(game.orderedPlayers[0].hotDiceCount, 1)
        XCTAssertEqual(game.activePlayer?.name, "Jules")
        XCTAssertEqual(game.pendingTurnScore, 350)
        XCTAssertEqual(game.pendingRollCount, 1)
        XCTAssertEqual(game.orderedActions.map(\.id), ids)
        XCTAssertTrue(history.restoredHotDice)
        XCTAssertFalse(history.canRedo(game.id))
        XCTAssertEqual(try container.mainContext.fetchCount(FetchDescriptor<ActionLogEntry>()), 1)
    }

    func testRepeatedRedoRestoresFinalRoundAndWinnerExactly() throws {
        let (container, game, history) = try fixture(target: 1000)
        let engine = GameEngine(game: game, context: container.mainContext, redoHistory: history)
        engine.addToPending(1000); engine.bank()
        game.finalRoundAnnouncementShown = true
        engine.addToPending(500); engine.bank()
        let ended = game.endedAt, winner = game.winnerPlayerID, ids = game.orderedActions.map(\.id)
        XCTAssertTrue(engine.undoLast()); XCTAssertTrue(engine.undoLast())
        XCTAssertNil(game.finalRoundTriggeredByPlayerID)
        XCTAssertTrue(engine.redoLast())
        XCTAssertNotNil(game.finalRoundTriggeredByPlayerID)
        XCTAssertTrue(game.finalRoundAnnouncementShown)
        XCTAssertNil(game.endedAt)
        XCTAssertTrue(engine.redoLast())
        XCTAssertEqual(game.endedAt, ended)
        XCTAssertEqual(game.winnerPlayerID, winner)
        XCTAssertEqual(game.orderedActions.map(\.id), ids)
        XCTAssertFalse(history.canRedo(game.id))
    }

    func testNewScoringBranchDiscardsRedo() throws {
        let (container, game, history) = try fixture()
        let engine = GameEngine(game: game, context: container.mainContext, redoHistory: history)
        XCTAssertFalse(engine.undoLast())
        XCTAssertFalse(history.canRedo(game.id))
        engine.addToPending(500); engine.bank(); engine.undoLast()
        engine.addToPending(350)
        XCTAssertFalse(history.canRedo(game.id)); XCTAssertFalse(engine.redoLast())
    }

    func testHistoryCorrectionUndoCanRedoTheWholeRemovedGroup() throws {
        let (container, game, history) = try fixture()
        let engine = GameEngine(game: game, context: container.mainContext, redoHistory: history)
        engine.addToPending(500); engine.bank()
        let first = try XCTUnwrap(game.orderedActions.first?.id)
        engine.addToPending(700); engine.bank()
        engine.undo(actionID: first)
        XCTAssertTrue(game.actions.isEmpty)
        XCTAssertTrue(engine.redoLast())
        XCTAssertEqual(game.orderedPlayers.map(\.bankedScore), [500,700])
        engine.undoLast()
        XCTAssertTrue(engine.setActionAmount(actionID: first, newAmount: 600))
        XCTAssertFalse(history.canRedo(game.id))
    }
}
