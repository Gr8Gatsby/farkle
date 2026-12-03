import SwiftUI

struct BustConfirmSheet: View {
    @InterfaceLayout private var layout

    let game: Game
    var onConfirm: () -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Text("Farkle?").font(.display(layout.text(28), italic: true)).foregroundStyle(Color.ink)
                HStack {
                    Text("\(game.pendingTurnScore.formatted()) → 0")
                        .font(.mono(layout.text(26), weight: .bold)).foregroundStyle(Color.crimson)
                        .lineLimit(1).minimumScaleFactor(0.6)
                    Spacer()
                    Label("This turn", systemImage: "xmark.circle").font(.ui(layout.text(12))).foregroundStyle(Color.ink3)
                }
                Label("Saved \((game.activePlayer?.bankedScore ?? 0).formatted())", systemImage: "tray")
                    .font(.mono(layout.text(13))).foregroundStyle(Color.ink3)
                    .lineLimit(1).minimumScaleFactor(0.7)
                HStack {
                    Button("Keep rolling") { dismiss() }
                        .buttonStyle(ChipButtonStyle(fullWidth: true))
                    Button(action: onConfirm) {
                        Text("Farkle").font(.ui(layout.text(15), weight: .bold))
                            .frame(maxWidth: .infinity, minHeight: layout.value(50, 56))
                            .foregroundStyle(Color.paper).background(Color.crimson)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }.buttonStyle(.plain)
                }
            }.padding(16)
        }
    }
}
