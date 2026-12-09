import SwiftUI

struct InviteViewersSheet: View {
    @InterfaceLayout private var layout

    @Bindable var session: FarkleNetSession
    var onDone: () -> Void

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                ScrollView {
                    VStack(spacing: 24) {
                        roomCodeCard
                        instructions
                        connectedPanel
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 24)
                }
                .scrollIndicators(.hidden)

                Button("Done") { onDone() }
                    .buttonStyle(WalnutButtonStyle(size: .large, fullWidth: true))
                    .padding(.horizontal, 16)
                    .padding(.bottom, 24)
            }
            .background(PaperBackground())
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Stop") {
                        session.stopHosting()
                        onDone()
                    }
                    .font(.ui(layout.text(14), weight: .semibold))
                    .foregroundStyle(Color.crimson)
                }
                ToolbarItem(placement: .principal) {
                    Text("INVITE VIEWERS")
                        .font(.ui(layout.text(11), weight: .semibold))
                        .tracking(1.4)
                        .foregroundStyle(Color.ink3)
                }
            }
            .toolbarBackground(.hidden, for: .navigationBar)
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private var roomCodeCard: some View {
        VStack(spacing: 8) {
            Text("ROOM CODE")
                .font(.ui(layout.text(11), weight: .semibold))
                .tracking(1.6)
                .foregroundStyle(Color.ink3)
            Text(session.roomCode)
                .font(.mono(layout.text(52), weight: .bold)).foregroundStyle(Color.ink)
                .lineLimit(1).minimumScaleFactor(0.7)
                .accessibilityLabel("Room code \(session.roomCode.map(String.init).joined(separator: " "))")
        }
        .padding(20)
        .background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(Color.walnut.opacity(0.10), lineWidth: 0.5)
        )
    }

    private var instructions: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: 12) {
                viewerStep("1", symbol: "eye", title: "Watch nearby")
                Image(systemName: "arrow.right").accessibilityHidden(true)
                viewerStep("2", symbol: "list.bullet", title: "Choose this room")
            }
            VStack(spacing: 12) {
                viewerStep("1", symbol: "eye", title: "Watch nearby")
                viewerStep("2", symbol: "list.bullet", title: "Choose this room")
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("On the other device, open Farkle and choose Watch nearby. Select this room, or enter its code.")
    }

    private func viewerStep(_ number: String, symbol: String, title: String) -> some View {
        VStack(spacing: 12) {
            Text("Farkle").font(.display(layout.text(24)))
            Image(systemName: symbol).font(.system(size: layout.icon(28))).foregroundStyle(Color.walnut)
            Text(title).font(.ui(layout.text(13), weight: .semibold))
            Text(number == "1" ? "On the other device" : "or enter its code").font(.ui(layout.text(11))).foregroundStyle(Color.ink3)
        }
        .padding(16).background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.walnut.opacity(0.25)))
    }

    private var connectedPanel: some View {
        HStack(spacing: 12) {
            ZStack {
                Circle().fill(connected ? Color.felt : Color.ink3.opacity(0.3))
                    .frame(width: 12, height: 12)
                if connected {
                    Circle().stroke(Color.felt.opacity(0.5), lineWidth: 2)
                        .frame(width: 18, height: 18)
                        .scaleEffect(animating ? 1.5 : 1)
                        .opacity(animating ? 0 : 0.6)
                        .animation(.easeOut(duration: 1.4).repeatForever(autoreverses: false), value: animating)
                        .onAppear { animating = true }
                }
            }
            VStack(alignment: .leading, spacing: 1) {
                Text(connected
                     ? "\(session.connectedPeerCount) viewer\(session.connectedPeerCount == 1 ? "" : "s") connected"
                     : "Waiting for viewers…")
                    .font(.ui(layout.text(14), weight: .semibold))
                    .foregroundStyle(Color.ink)
                Text("Keep this app open during the game.")
                    .font(.ui(layout.text(11)))
                    .foregroundStyle(Color.ink3)
            }
            Spacer()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
        .background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(Color.walnut.opacity(0.08), lineWidth: 0.5)
        )
    }

    @State private var animating = false
    private var connected: Bool { session.connectedPeerCount > 0 }
}
