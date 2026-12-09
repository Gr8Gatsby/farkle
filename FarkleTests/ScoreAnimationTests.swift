import XCTest
import SwiftUI
import Observation
import Vision
import SwiftData
@testable import Farkle

@MainActor
final class ScoreAnimationTests: XCTestCase {
    func testLiveScoresCountThroughIntermediateValues() throws {
        guard !UIAccessibility.isReduceMotionEnabled else { throw XCTSkip("Reduce Motion is enabled") }
        let scene = try XCTUnwrap(UIApplication.shared.connectedScenes.first as? UIWindowScene)
        for serif in [false, true] {
            let probe = ScoreAnimationProbe()
            let controller = UIHostingController(rootView: ScoreAnimationProbeView(probe: probe, serif: serif))
            let previousWindow = scene.windows.first(where: { $0.isKeyWindow })
            let window = UIWindow(windowScene: scene)
            window.frame = CGRect(x: 0, y: 0, width: 320, height: 240)
            window.rootViewController = controller
            window.makeKeyAndVisible()
            controller.view.frame = window.bounds
            RunLoop.main.run(until: Date().addingTimeInterval(0.15))
            let start = snapshot(controller.view)
            probe.value = 700
            RunLoop.main.run(until: Date().addingTimeInterval(0.22))
            let middle = snapshot(controller.view)
            RunLoop.main.run(until: Date().addingTimeInterval(0.8))
            let finish = snapshot(controller.view)
            window.isHidden = true
            window.rootViewController = nil
            previousWindow?.makeKeyAndVisible()
            RunLoop.main.run(until: Date().addingTimeInterval(0.05))
            XCTAssertEqual(try number(in: start), 350)
            let intermediate = try number(in: middle)
            XCTAssertGreaterThan(intermediate, 350)
            XCTAssertLessThan(intermediate, 700)
            XCTAssertEqual(try number(in: finish), 700)
            let folder = URL(fileURLWithPath: #filePath).deletingLastPathComponent().deletingLastPathComponent()
                .appendingPathComponent("screenshots/ipad-layout/animation-\(serif ? "pending" : "banked")")
            try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
            for (name, image) in [("start", start), ("middle", middle), ("finish", finish)] {
                try XCTUnwrap(image.pngData()).write(to: folder.appendingPathComponent(name + ".png"))
            }
        }
    }

    func testProgressBarMatchesTheRenderedIntermediateScore() throws {
        guard !UIAccessibility.isReduceMotionEnabled else { throw XCTSkip("Reduce Motion is enabled") }
        let oldTheme = ThemeStore.shared.theme
        ThemeStore.shared.theme = .default
        defer { ThemeStore.shared.theme = oldTheme }
        let container = Persistence.previewContainer()
        let maya = Player(name: "Maya", avatarIndex: 0, orderIndex: 0)
        let jules = Player(name: "Jules", avatarIndex: 1, orderIndex: 1)
        let game = Game(name: "Progress", targetScore: 1000, rules: .default, players: [maya, jules])
        container.mainContext.insert(game)
        maya.bankedScore = 350
        game.activePlayerIndex = 1
        let scene = try XCTUnwrap(UIApplication.shared.connectedScenes.first as? UIWindowScene)
        let controller = UIHostingController(rootView: TabletStandingsBoard(game: game, landscape: false, onEdit: {})
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top).background(Color.paper).modelContainer(container))
        let window = UIWindow(windowScene: scene)
        window.frame = CGRect(x: 0, y: 0, width: 360, height: 480)
        window.rootViewController = controller; window.makeKeyAndVisible()
        controller.view.frame = window.bounds
        RunLoop.main.run(until: Date().addingTimeInterval(0.15))
        maya.bankedScore = 700
        RunLoop.main.run(until: Date().addingTimeInterval(0.25))
        let middle = snapshot(controller.view)
        window.isHidden = true; window.rootViewController = nil
        RunLoop.main.run(until: Date().addingTimeInterval(0.05))
        let request = VNRecognizeTextRequest(); request.recognitionLevel = .accurate
        try VNImageRequestHandler(cgImage: XCTUnwrap(middle.cgImage), options: [:]).perform([request])
        let values = request.results?.compactMap { observation -> Int? in
            let text = observation.topCandidates(1).first?.string ?? ""
            let digits = text.filter(\.isNumber)
            return digits.count >= 3 ? Int(digits) : nil
        } ?? []
        let score = try XCTUnwrap(values.first { $0 > 350 && $0 < 700 })
        let image = try XCTUnwrap(middle.cgImage)
        var pixels = [UInt8](repeating: 0, count: image.width * image.height * 4)
        let bitmap = try XCTUnwrap(CGContext(data: &pixels, width: image.width, height: image.height,
            bitsPerComponent: 8, bytesPerRow: image.width * 4, space: CGColorSpaceCreateDeviceRGB(),
            bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue))
        bitmap.draw(image, in: CGRect(x: 0, y: 0, width: image.width, height: image.height))
        var end = 0
        for y in 0..<image.height {
            for x in 0..<image.width {
                let offset = (y * image.width + x) * 4
                let red = Int(pixels[offset]), green = Int(pixels[offset + 1]), blue = Int(pixels[offset + 2])
                if green > red + 10 && green > blue + 5 { end = max(end, x + 1) }
            }
        }
        XCTAssertEqual(Double(end), Double(image.width) * Double(score) / 1000, accuracy: 3)
    }

    private func snapshot(_ view: UIView) -> UIImage {
        let format = UIGraphicsImageRendererFormat(); format.scale = 1
        return UIGraphicsImageRenderer(size: view.bounds.size, format: format).image { _ in
            view.drawHierarchy(in: view.bounds, afterScreenUpdates: true)
        }
    }

    private func number(in image: UIImage) throws -> Int {
        let request = VNRecognizeTextRequest()
        request.recognitionLevel = .accurate
        try VNImageRequestHandler(cgImage: XCTUnwrap(image.cgImage), options: [:]).perform([request])
        let words = request.results?.compactMap { $0.topCandidates(1).first?.string }.joined() ?? ""
        return try XCTUnwrap(Int(words.filter(\.isNumber)), "No rendered score: \(words)")
    }
}

@MainActor @Observable private final class ScoreAnimationProbe { var value = 350 }
private struct ScoreAnimationProbeView: View {
    let probe: ScoreAnimationProbe
    let serif: Bool
    var body: some View {
        CountUpScore(value: probe.value, duration: 0.8, size: 64, color: .ink, animateOnAppear: false, serif: serif)
            .frame(maxWidth: .infinity, maxHeight: .infinity).background(Color.paper)
    }
}
