import XCTest
import SwiftData
@testable import Farkle

@MainActor
final class PersistenceRecoveryTests: XCTestCase {
    func testFailedOpenBlocksPlayAndRetryCanRecover() {
        enum OpenFailure: Error { case unavailable }
        var attempts = 0
        let diskContainer = Persistence.previewContainer()
        let store = PersistenceStore {
            attempts += 1
            if attempts == 1 { throw OpenFailure.unavailable }
            return diskContainer
        }
        store.load()
        XCTAssertTrue(store.failedToOpen)
        XCTAssertNil(store.container, "Failure must never create a temporary playable store")
        store.load()
        XCTAssertFalse(store.failedToOpen)
        XCTAssertTrue(store.container === diskContainer)
        store.load()
        XCTAssertEqual(attempts, 2, "Once opened, retain the same container")
    }

    func testSavedGamesSurviveOpeningANewDiskContainer() throws {
        let folder = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        defer { try? FileManager.default.removeItem(at: folder) }
        let configuration = ModelConfiguration(schema: Persistence.schema,
            url: folder.appendingPathComponent("games.store"))
        let id: UUID = try autoreleasepool {
            let container = try ModelContainer(for: Persistence.schema, configurations: [configuration])
            let game = Game(name: "Saved", targetScore: 1000, rules: .default,
                players: [Player(name: "Maya", avatarIndex: 0, orderIndex: 0)])
            container.mainContext.insert(game)
            let engine = GameEngine(game: game, context: container.mainContext)
            engine.addToPending(350)
            try container.mainContext.save()
            return game.id
        }
        let reopened = try ModelContainer(for: Persistence.schema, configurations: [configuration])
        let restored = try XCTUnwrap(reopened.mainContext.fetch(FetchDescriptor<Game>()).first)
        XCTAssertEqual(restored.id, id)
        XCTAssertEqual(restored.pendingTurnScore, 350)
        XCTAssertEqual(restored.activePlayer?.name, "Maya")
    }
}
