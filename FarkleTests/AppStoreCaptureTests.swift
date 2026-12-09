import XCTest
import SwiftUI
import SwiftData
@testable import Farkle

/// Opt-in native captures of the shipping views, with fictional but internally
/// consistent games. Run on the matching App Store simulator sizes.
@MainActor
final class AppStoreCaptureTests: XCTestCase {
    func testCaptureSubmissionScreens() throws {
        guard ProcessInfo.processInfo.environment["FARKLE_APP_STORE_CAPTURES"] == "1" else {
            throw XCTSkip("Opt-in App Store captures")
        }
        let scene = try XCTUnwrap(UIApplication.shared.connectedScenes.first as? UIWindowScene)
        let previousWindow = scene.windows.first(where: \.isKeyWindow)
        let theme = ThemeStore.shared.theme
        ThemeStore.shared.theme = .default
        defer { ThemeStore.shared.theme = theme; previousWindow?.makeKeyAndVisible() }
        let folder = URL(fileURLWithPath: #filePath).deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("screenshots/app-store-1.1.0")
            .appendingPathComponent(scene.screen.bounds.width > 700 ? "ipad-13" : "iphone-6.9")
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)

        for name in ["01-scorebook", "02-scoring-guide", "03-final-round", "04-winner", "05-setup"] {
            let container = Persistence.previewContainer()
            let game = makeGame(in: container, stage: name)
            let net = FarkleNetSession()
            let view: AnyView
            switch name {
            case "01-scorebook":
                view = AnyView(ActiveGameView(game: game, onExit: { _ in }))
            case "02-scoring-guide":
                view = AnyView(ScoreHelperSheet(rules: game.rules, onAdd: { _, _ in }, onCancel: {}))
            case "03-final-round":
                view = AnyView(FinalRoundView(game: game, onExit: {}, session: net,
                    redoHistory: TurnRedoHistory(), markHotDice: .constant(false), scoringDiceVisible: .constant(true)))
            case "04-winner":
                view = AnyView(GameOverView(game: game, onUndo: {}, onExit: {}, onRematch: {}))
            default:
                view = AnyView(NewGameView(onStart: { _ in }))
            }
            let controller = UIHostingController(rootView: view.modelContainer(container)
                .environment(\.dynamicTypeSize, .large)
                .environment(\.accessibilityReduceMotion, true).preferredColorScheme(.light))
            let window = UIWindow(windowScene: scene)
            window.frame = scene.screen.bounds
            window.rootViewController = controller
            window.makeKeyAndVisible()
            controller.view.frame = window.bounds
            RunLoop.main.run(until: Date().addingTimeInterval(1.8))
            let format = UIGraphicsImageRendererFormat()
            format.scale = scene.screen.scale
            format.opaque = true
            let image = UIGraphicsImageRenderer(size: window.bounds.size, format: format).image { _ in
                controller.view.drawHierarchy(in: controller.view.bounds, afterScreenUpdates: true)
            }
            try XCTUnwrap(image.pngData()).write(to: folder.appendingPathComponent(name + ".png"))
            window.isHidden = true; window.rootViewController = nil
            RunLoop.main.run(until: Date().addingTimeInterval(0.1))
        }
    }

    private func makeGame(in container: ModelContainer, stage: String) -> Game {
        let game = Game(name: "Friday Night Roll", targetScore: 10000, rules: .default,
            players: ["Maya", "Jules", "Theo", "Sloane"].enumerated().map {
                Player(name: $0.element, avatarIndex: $0.offset, orderIndex: $0.offset)
            })
        container.mainContext.insert(game)
        game.createdAt = Date().addingTimeInterval(-25 * 60)
        let engine = GameEngine(game: game, context: container.mainContext)
        for score in [8450, 7300, 9150, 6700] { engine.addToPending(score); engine.bank() }
        if stage == "03-final-round" || stage == "04-winner" {
            engine.addToPending(1750); engine.bank()
            engine.markFinalRoundAnnouncementShown()
            if stage == "04-winner" {
                engine.addToPending(500); engine.bank()
                engine.addToPending(1500); engine.bank(); engine.bust()
            } else { engine.addToPending(1500) }
        } else { engine.addToPending(350) }
        for (index, entry) in game.orderedActions.enumerated() {
            entry.timestamp = Date().addingTimeInterval(-Double(game.actions.count - index) * 90)
        }
        return game
    }
}
