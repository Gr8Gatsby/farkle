import XCTest
import MultipeerConnectivity
import UIKit
@testable import Farkle

@MainActor
final class JoinLifecycleTests: XCTestCase {
    func testDismissalCancelsDiscoveryAndRestoresScreenSleep() {
        let net = FarkleNetSession()
        defer { net.leaveSession() }
        net.startBrowsing()
        XCTAssertEqual(net.role, .joiner)
        XCTAssertTrue(UIApplication.shared.isIdleTimerDisabled)
        net.finishJoining(keepingConnection: false)
        XCTAssertEqual(net.role, .idle)
        XCTAssertEqual(net.joinState, .disconnected)
        XCTAssertEqual(net.connectedPeerCount, 0)
        XCTAssertTrue(net.availableHosts.isEmpty)
        XCTAssertNil(net.latestSnapshot)
        XCTAssertFalse(UIApplication.shared.isIdleTimerDisabled)
    }

    func testSuccessfulHandoffKeepsSessionAlive() {
        let net = FarkleNetSession()
        defer { net.leaveSession() }
        net.startBrowsing()
        net.finishJoining(keepingConnection: true)
        XCTAssertEqual(net.role, .joiner)
        XCTAssertTrue(UIApplication.shared.isIdleTimerDisabled)
    }

    func testOldCallbacksCannotJoinOrPopulateANewDiscoverySession() async throws {
        let net = FarkleNetSession()
        defer { net.leaveSession() }
        net.startBrowsing()
        net.finishJoining(keepingConnection: false)
        net.startBrowsing()
        let peer = MCPeerID(displayName: "Old host")
        let oldSession = MCSession(peer: peer)
        let oldBrowser = MCNearbyServiceBrowser(peer: peer, serviceType: "farkle-game")
        net.session(oldSession, peer: peer, didChange: .connected)
        net.browser(oldBrowser, foundPeer: peer, withDiscoveryInfo: ["code": "1234"])
        let game = Game(name: "Old", targetScore: 1000, rules: .default, players: [])
        let snapshot = GameSnapshot(game: game, seq: 1, roomCode: "1234", hostName: "Old host")
        net.session(oldSession, didReceive: try JSONEncoder().encode(MultipeerMessage.snapshot(snapshot)), fromPeer: peer)
        try await Task.sleep(for: .milliseconds(30))
        XCTAssertEqual(net.joinState, .browsing)
        XCTAssertFalse(net.availableHosts.contains { $0.peerID == peer })
        XCTAssertNil(net.latestSnapshot)
    }
}
