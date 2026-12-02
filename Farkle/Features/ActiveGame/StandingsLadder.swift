import SwiftUI

/// Compact turn-order list of everyone at the table. The active row is tinted
/// and carries a progress bar toward the target; everything else is a plain
/// row so the screen stays about the turn, not the standings. Reordering lives
/// in the Edit Players sheet.
struct StandingsLadder: View {
    let game: Game
    var session: FarkleNetSession? = nil
    var onEdit: (() -> Void)? = nil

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
            SectionLabel(text: "Standings")
            Spacer()
            if let onEdit {
                Button(action: onEdit) {
                    HStack(spacing: 5) {
                        Image(systemName: "person.2.fill")
                            .font(.system(size: 11, weight: .semibold))
                        Text("Edit players")
                            .font(.ui(12, weight: .semibold))
                            .tracking(0.3)
                    }
                    .foregroundStyle(Color.walnut)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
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
                playerRow(player: player, rank: ranks[player.id] ?? (idx + 1))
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

    private func playerRow(player: Player, rank: Int) -> some View {
        let active = isActive(player.id)
        let pct = min(1.0, Double(player.bankedScore) / Double(max(1, game.targetScore)))

        return HStack(spacing: 12) {
            AvatarView(name: player.name,
                       colorIndex: player.avatarIndex,
                       size: 28,
                       active: active,
                       photoData: session?.photoData(for: player.id))
            Text(player.name)
                .font(active ? .ui(16, weight: .semibold) : .ui(15, weight: .medium))
                .foregroundStyle(active ? Color.walnut : Color.ink)
                .lineLimit(1)

            Spacer()

            if active {
                // Progress toward the target, inline so it reads next to the score.
                GeometryReader { proxy in
                    ZStack(alignment: .leading) {
                        Capsule().fill(Color.walnut.opacity(0.12))
                        Capsule().fill(Color.gold).frame(width: proxy.size.width * pct)
                    }
                }
                .frame(width: 56, height: 4)
            }

            MonoScoreText(value: player.bankedScore,
                          size: active ? 17 : 15,
                          weight: .bold,
                          color: active ? .walnut : .ink)
                .frame(minWidth: 44, alignment: .trailing)

            rankBadge(rank, active: active)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 11)
        .background(active ? Color.walnut.opacity(0.07) : Color.clear)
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

    private func rankBadge(_ rank: Int, active: Bool) -> some View {
        Text(ordinal(rank))
            .font(.mono(10, weight: .bold))
            .foregroundStyle(active ? Color.walnut : (rank == 1 ? Color.walnut : Color.ink3))
            .padding(.horizontal, 6)
            .padding(.vertical, 3)
            .background(active
                        ? Color.walnut.opacity(0.10)
                        : (rank == 1 ? Color.gold.opacity(0.25) : Color.walnut.opacity(0.08)))
            .clipShape(RoundedRectangle(cornerRadius: 5, style: .continuous))
    }

    private func ordinal(_ n: Int) -> String {
        let suffix: String
        let ones = n % 10
        let tens = (n / 10) % 10
        if tens == 1 {
            suffix = "th"
        } else {
            switch ones {
            case 1: suffix = "st"
            case 2: suffix = "nd"
            case 3: suffix = "rd"
            default: suffix = "th"
            }
        }
        return "\(n)\(suffix)"
    }
}
