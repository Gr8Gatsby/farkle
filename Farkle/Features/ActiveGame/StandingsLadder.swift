import SwiftUI

/// Compact turn-order list of everyone at the table. The active row is tinted
/// and carries a progress bar toward the target; everything else is a plain
/// row so the screen stays about the turn, not the standings. Reordering lives
/// in the Edit Players sheet.
struct StandingsLadder: View {
    let game: Game
    var session: FarkleNetSession? = nil
    var onEdit: (() -> Void)? = nil
    var roomy = false

    private func isActive(_ id: UUID) -> Bool {
        id == game.activePlayer?.id
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            header.padding(.horizontal, 4)
            rowsCard
        }
    }

    private var header: some View {
        HStack {
            SectionLabel(text: "At the table")
            Spacer()
            if let onEdit {
                Button(action: onEdit) {
                    HStack(spacing: 5) {
                        Image(systemName: "person.2.fill")
                            .font(.system(size: roomy ? 16 : 11, weight: .semibold))
                        Text("Players")
                            .font(.ui(roomy ? 16 : 12, weight: .semibold))
                            .tracking(0.3)
                    }
                    .foregroundStyle(Color.walnut)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .frame(minHeight: roomy ? 44 : nil)
                    .background(Color.walnut.opacity(0.10))
                    .clipShape(Capsule())
                    .overlay(Capsule().stroke(Color.walnut.opacity(0.18), lineWidth: 0.5))
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Edit players")
            }
        }
    }

    private var rowsCard: some View {
        let ranks = scoreRanks(players: game.orderedPlayers)
        return VStack(spacing: 0) {
            ForEach(Array(game.orderedPlayers.enumerated()), id: \.element.id) { idx, player in
                AnimatedScoreValue(value: player.bankedScore) { presented in
                    playerRow(player: player, rank: ranks[player.id] ?? (idx + 1), presented: presented)
                }
                if idx < game.orderedPlayers.count - 1 {
                    Rectangle().fill(Color.walnut.opacity(0.08)).frame(height: 0.5)
                        .padding(.leading, 54)
                }
            }
        }
        .background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(Color.walnut.opacity(0.10), lineWidth: 0.5)
        )
    }

    private func playerRow(player: Player, rank: Int, presented: Double) -> some View {
        let active = isActive(player.id)

        return HStack(spacing: 12) {
            AvatarView(name: player.name,
                       colorIndex: player.avatarIndex,
                       size: roomy ? 36 : 28,
                       active: active,
                       photoData: session?.photoData(for: player.id))
            Text(player.name)
                .font(.ui(roomy ? 20 : (active ? 16 : 15), weight: active ? .semibold : .medium))
                .foregroundStyle(active ? Color.walnut : Color.ink)
                .lineLimit(1)

            Spacer(minLength: 8)

            Text(Int(presented.rounded()), format: .number)
                .font(.mono(roomy ? 26 : (active ? 17 : 15), weight: .bold)).foregroundStyle(active ? Color.walnut : Color.ink)
                .lineLimit(1).minimumScaleFactor(0.5).monospacedDigit()
                .frame(minWidth: 44, alignment: .trailing)

        }
        .padding(.horizontal, 14)
        .padding(.vertical, roomy ? 16 : 11)
        .background(active ? Color.walnut.opacity(0.07) : Color.clear)
        .overlay(alignment: .bottom) {
            if active {
                GeometryReader { proxy in
                    Rectangle().fill(Color.felt.opacity(0.5))
                        .frame(width: proxy.size.width * min(1, presented / Double(max(1, game.targetScore))))
                }.frame(height: roomy ? 6 : 2)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("\(player.name), \(player.bankedScore) banked, rank \(rank)\(active ? ", current turn" : "")")
        .contentShape(Rectangle())
        .animation(.easeInOut(duration: 0.3), value: active)
    }

    // MARK: - Helpers

    private func scoreRanks(players: [Player]) -> [UUID: Int] {
        let sorted = players.sorted { $0.bankedScore > $1.bankedScore }
        var ranks: [UUID: Int] = [:]
        for (i, p) in sorted.enumerated() {
            if i > 0, sorted[i - 1].bankedScore == p.bankedScore {
                ranks[p.id] = ranks[sorted[i - 1].id]!
            } else {
                ranks[p.id] = i + 1
            }
        }
        return ranks
    }

}
