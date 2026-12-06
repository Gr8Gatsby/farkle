import XCTest
import SwiftUI
import SwiftData
import Vision
@testable import Farkle

@MainActor
final class DuoLayoutTests: XCTestCase {
    func testTurnTrayKeepsAmountsAndActionsVisibleInNarrowAndShortPanes() throws {
        let container = Persistence.previewContainer()
        let game = Game(name: "Duo", targetScore: 10000, rules: .default, players: [
            Player(name: "Alexandria Catherine", avatarIndex: 0, orderIndex: 0),
            Player(name: "Morgan", avatarIndex: 1, orderIndex: 1)])
        container.mainContext.insert(game)
        game.orderedPlayers[0].bankedScore = 8450
        game.pendingTurnScore = 350
        let scene = try XCTUnwrap(UIApplication.shared.connectedScenes.first as? UIWindowScene)
        let previousWindow = scene.windows.first(where: \.isKeyWindow)
        let originalTheme = ThemeStore.shared.theme
        defer { ThemeStore.shared.theme = originalTheme; previousWindow?.makeKeyAndVisible() }

        for (name, width, height, scale) in [
            ("wide", 430.0, 650.0, 1.0),
            ("narrow-large", 320.0, 650.0, 1.3),
            ("tabletop-large", 600.0, 420.0, 1.3)
        ] {
            ThemeStore.shared.theme = .default
            ThemeStore.shared.theme.fontScale = scale
            let controller = UIHostingController(rootView:
                DuoTurnTray(separate: true, rules: game.rules, onAdd: { _ in }) { scrollsInput in
                    PendingTurnCard(game: game, onQuickAdd: { _ in }, onClear: {}, onFarkle: {},
                        onOther: {}, bankState: .ready(amount: 350, totalAfter: 8800, note: nil),
                        onBank: {}, onGuide: {}, showsTurnHeading: true, scrollsInput: scrollsInput)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                .background(Color.paper).modelContainer(container))
            let window = UIWindow(windowScene: scene)
            window.frame = CGRect(x: 0, y: 0, width: width, height: height)
            window.rootViewController = controller; window.makeKeyAndVisible()
            controller.view.frame = window.bounds
            RunLoop.main.run(until: Date().addingTimeInterval(0.25))
            // Short panes scroll the input, while the two turn actions stay pinned.
            func scrollViews(_ view: UIView) -> [UIScrollView] {
                (view as? UIScrollView).map { [$0] } ?? view.subviews.flatMap(scrollViews)
            }
            if let scroll = scrollViews(controller.view).first(where: { $0.contentSize.height > $0.bounds.height + 5 }) {
                scroll.setContentOffset(CGPoint(x: 0, y: scroll.contentSize.height - scroll.bounds.height), animated: false)
                RunLoop.main.run(until: Date().addingTimeInterval(0.1))
            }
            let format = UIGraphicsImageRendererFormat(); format.scale = 2
            let image = UIGraphicsImageRenderer(size: window.bounds.size, format: format).image { _ in
                controller.view.drawHierarchy(in: window.bounds, afterScreenUpdates: true)
            }
            let request = VNRecognizeTextRequest(); request.recognitionLevel = .accurate
            try VNImageRequestHandler(cgImage: XCTUnwrap(image.cgImage), options: [:]).perform([request])
            let words = request.results?.compactMap { $0.topCandidates(1).first?.string } ?? []
            let text = words.joined(separator: " ")
            for expected in ["350", "1,000", "1,500", "Other", "Bank", "Farkle"] {
                XCTAssertTrue(text.contains(expected), "\(name): missing intact \(expected): \(text)")
            }
            let folder = URL(fileURLWithPath: #filePath).deletingLastPathComponent().deletingLastPathComponent()
                .appendingPathComponent("screenshots/iphone-duo")
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            try XCTUnwrap(image.pngData()).write(to: folder.appendingPathComponent("tray-\(name).png"))
            window.isHidden = true; window.rootViewController = nil
            RunLoop.main.run(until: Date().addingTimeInterval(0.05))
        }
    }
}
