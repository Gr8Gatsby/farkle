import XCTest
@testable import Farkle

final class SubmissionResourcesTests: XCTestCase {
    func testAppBundleDeclaresRequiredReasonAPIUsage() throws {
        let url = try XCTUnwrap(Bundle.main.url(forResource: "PrivacyInfo", withExtension: "xcprivacy"))
        let manifest = try XCTUnwrap(PropertyListSerialization.propertyList(from: Data(contentsOf: url),
            format: nil) as? [String: Any])
        XCTAssertEqual(manifest["NSPrivacyTracking"] as? Bool, false)
        let categories = try XCTUnwrap(manifest["NSPrivacyAccessedAPITypes"] as? [[String: Any]])
        let defaults = try XCTUnwrap(categories.first {
            $0["NSPrivacyAccessedAPIType"] as? String == "NSPrivacyAccessedAPICategoryUserDefaults"
        })
        XCTAssertEqual(defaults["NSPrivacyAccessedAPITypeReasons"] as? [String], ["CA92.1"])
    }

    @MainActor
    func testPrivacyPolicyIsAvailableOffline() throws {
        let document = try XCTUnwrap(PrivacyPolicyView.document)
        XCTAssertTrue(document.hasPrefix("# Privacy Policy"))
        XCTAssertGreaterThan(document.count, 100)
    }
}
