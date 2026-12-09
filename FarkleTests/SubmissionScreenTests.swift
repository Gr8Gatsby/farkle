import XCTest
import SwiftUI
import Vision
@testable import Farkle

/// Native fixture renders, not physical-device or App Store verification.
@MainActor
final class SubmissionScreenTests: XCTestCase {
    func testRecoveryAndPolicyAtPhoneTabletAndAccessibilitySizes() throws {
        let scene = try XCTUnwrap(UIApplication.shared.connectedScenes.first as? UIWindowScene)
        let previousWindow = scene.windows.first(where: \.isKeyWindow)
        defer { previousWindow?.makeKeyAndVisible() }
        let folder = URL(fileURLWithPath: #filePath).deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("screenshots/apple-submission-fixes")
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)

        for (condition, width, height, type) in [
            ("phone", 320.0, 568.0, DynamicTypeSize.large),
            ("tablet", 768.0, 1024.0, .large),
            ("large-text", 320.0, 568.0, .accessibility3)
        ] {
            for (name, surface) in [
                ("recovery", AnyView(StorageRecoveryView(onRetry: {}))),
                ("privacy", AnyView(PrivacyPolicyView()))
            ] {
                let controller = UIHostingController(rootView: surface
                    .environment(\.dynamicTypeSize, type)
                    .environment(\.horizontalSizeClass, width >= 740 ? .regular : .compact))
                let window = UIWindow(windowScene: scene)
                window.frame = CGRect(x: 0, y: 0, width: width, height: height)
                window.rootViewController = controller
                window.makeKeyAndVisible()
                controller.view.frame = window.bounds
                defer { window.isHidden = true; window.rootViewController = nil }
                RunLoop.main.run(until: Date().addingTimeInterval(0.2))
                let format = UIGraphicsImageRendererFormat(); format.scale = 1
                let image = UIGraphicsImageRenderer(size: window.bounds.size, format: format).image { _ in
                    controller.view.drawHierarchy(in: controller.view.bounds, afterScreenUpdates: true)
                }
                try XCTUnwrap(image.pngData()).write(to: folder.appendingPathComponent("\(name)-\(condition).png"))
                if name == "recovery" {
                    let request = VNRecognizeTextRequest(); request.recognitionLevel = .accurate
                    try VNImageRequestHandler(cgImage: XCTUnwrap(image.cgImage), options: [:]).perform([request])
                    let text = request.results?.compactMap { $0.topCandidates(1).first?.string }.joined(separator: " ") ?? ""
                    XCTAssertTrue(text.localizedCaseInsensitiveContains("Try again"), "Retry must be visible: \(text)")
                }
                if name == "privacy" || type.isAccessibilitySize {
                    XCTAssertTrue(scrollViews(in: controller.view).contains {
                        $0.contentSize.height > $0.bounds.height && $0.isScrollEnabled
                    }, "Long policy or enlarged content must remain scrollable")
                }
            }
        }
    }

    private func scrollViews(in view: UIView) -> [UIScrollView] {
        (view as? UIScrollView).map { [$0] } ?? view.subviews.flatMap(scrollViews)
    }
}
