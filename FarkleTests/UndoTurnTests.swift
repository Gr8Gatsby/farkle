import XCTest
import SwiftData
@testable import Farkle

@MainActor
final class UndoTurnTests: XCTestCase {
    func testUndoRestoresPendingAndKeepsSavedScores() throws {
        let container = try ModelContainer(for: Game.self, Player.self, ActionLogEntry.self,
            configurations: ModelConfiguration(isStoredInMemoryOnly: true))
        let game = Game(name: "Undo", targetScore: 10000, rules: .default,
            players: [Player(name: "Maya", avatarIndex: 0, orderIndex: 0), Player(name: "Jules", avatarIndex: 1, orderIndex: 1)])
        container.mainContext.insert(game)
        let engine = GameEngine(game: game, context: container.mainContext)
        engine.addToPending(500); engine.bank()
        engine.addToPending(350); engine.bust()
        XCTAssertTrue(engine.undoLast())
        XCTAssertEqual(game.activePlayer?.name, "Jules")
        XCTAssertEqual(game.pendingTurnScore, 350)
        XCTAssertEqual(game.orderedPlayers[0].bankedScore, 500)
        XCTAssertTrue(engine.undoLast())
        XCTAssertEqual(game.pendingTurnScore, 500)
        XCTAssertEqual(game.activePlayer?.name, "Maya")
        XCTAssertEqual(game.orderedPlayers[0].bankedScore, 0)
    }

    func testUndoTreatsFinalRoundAndWinMarkersAsPartOfTheTurn() throws {
        let container = try ModelContainer(for: Game.self, Player.self, ActionLogEntry.self,
            configurations: ModelConfiguration(isStoredInMemoryOnly: true))
        let game = Game(name: "Final", targetScore: 1000, rules: .default,
            players: [Player(name: "Maya", avatarIndex: 0, orderIndex: 0), Player(name: "Jules", avatarIndex: 1, orderIndex: 1)])
        container.mainContext.insert(game)
        let engine = GameEngine(game: game, context: container.mainContext)
        engine.addToPending(1000); engine.bank()
        engine.addToPending(350); engine.bust()
        XCTAssertNotNil(game.endedAt)
        XCTAssertTrue(engine.undoLast())
        XCTAssertNil(game.endedAt)
        XCTAssertEqual(game.finalRoundTurnsRemaining, 1)
        XCTAssertEqual(game.pendingTurnScore, 350)
        XCTAssertTrue(engine.undoLast())
        XCTAssertNil(game.finalRoundTriggeredByPlayerID)
        XCTAssertEqual(game.pendingTurnScore, 1000)
        XCTAssertEqual(game.activePlayer?.name, "Maya")
    }
}
