import SwiftUI

/// Table-distance scores. A narrow window falls back to StandingsLadder in the parent.
struct TabletStandingsBoard: View {
    let game: Game
    var session: FarkleNetSession?
    var landscape: Bool
    var onEdit: () -> Void

    private var columnCount: Int {
        if landscape { return min(3, max(1, game.players.count)) }
        return game.players.count > 4 ? 2 : 1
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("At the table").font(.ui(16, weight: .semibold)).foregroundStyle(Color.ink3)
                Spacer()
                Button(action: onEdit) { Label("Players", systemImage: "person.2") }
                    .font(.ui(16, weight: .semibold)).foregroundStyle(Color.walnut)
                    .frame(minHeight: 44)
            }
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 14), count: columnCount), spacing: 14) {
                ForEach(game.orderedPlayers) { player in
                    AnimatedScoreValue(value: player.bankedScore) { presented in scoreCard(player, presented: presented) }
                }
            }
        }
    }

    private func scoreCard(_ player: Player, presented: Double) -> some View {
        let active = player.id == game.activePlayer?.id
        let foreground: Color = active ? .walnutInk : .ink
        return VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 12) {
                AvatarView(name: player.name, colorIndex: player.avatarIndex, size: 40,
                    active: active, photoData: session?.photoData(for: player.id))
                Text(player.name).font(.ui(23, weight: .semibold))
                    .lineLimit(1).minimumScaleFactor(0.65)
                Spacer(minLength: 0)
                if active { Image(systemName: "die.face.5").accessibilityHidden(true) }
            }
            Text(Int(presented.rounded()), format: .number)
                .font(.mono(landscape ? 64 : 72, weight: .bold)).foregroundStyle(foreground)
                .monospacedDigit().lineLimit(1).minimumScaleFactor(0.5)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .foregroundStyle(foreground)
        .padding(18)
        .background(active ? Color.walnut : Color.paperSurface)
        .overlay(alignment: .bottomLeading) {
            GeometryReader { proxy in
                Rectangle().fill(active ? Color.gold : Color.felt.opacity(0.5))
                    .frame(width: proxy.size.width * min(1, presented / Double(max(1, game.targetScore))))
            }.frame(height: 10)
        }
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(player.name), \(player.bankedScore) banked\(active ? ", current turn" : "")")
    }
}
