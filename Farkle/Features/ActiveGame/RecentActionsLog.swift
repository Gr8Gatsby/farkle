import SwiftUI

private struct RecentTurn: Identifiable {
    let id: UUID
    let playerID: UUID
    let kind: ActionKind
    let amount: Int
    let hotDice: Bool
    let timestamp: Date
    init(_ entry: ActionLogEntry) {
        id = entry.id; playerID = entry.playerID; kind = entry.kind
        amount = entry.amount; hotDice = entry.hotDice; timestamp = entry.timestamp
    }
}

struct RecentActionsLog: View {
    let game: Game
    var onTap: (ActionLogEntry) -> Void
    var session: FarkleNetSession? = nil
    var spacious = false

    var body: some View {
        let recent = game.orderedActions.reversed().prefix(5).map(RecentTurn.init)
        if recent.isEmpty {
            EmptyView()
        } else {
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Text("Recent turns").font(.ui(spacious ? 18 : 12, weight: .semibold)).foregroundStyle(Color.ink2)
                    Spacer()
                }
                .padding(.horizontal, 4)

                VStack(spacing: 4) {
                    ForEach(recent, id: \.id) { entry in
                        row(entry: entry)
                    }
                }
            }
        }
    }

    private func row(entry: RecentTurn) -> some View {
        let player = game.players.first(where: { $0.id == entry.playerID })
        return Button {
            if let action = game.actions.first(where: { $0.id == entry.id }) { onTap(action) }
        } label: {
            HStack(spacing: spacious ? 14 : 10) {
                AvatarView(name: player?.name ?? "?",
                           colorIndex: player?.avatarIndex ?? 0,
                           size: spacious ? 36 : 20,
                           photoData: player.flatMap { session?.photoData(for: $0.id) })
                if spacious {
                    VStack(alignment: .leading, spacing: 3) {
                        Text(player?.name ?? "—")
                            .font(.ui(20, weight: .semibold)).foregroundStyle(Color.ink)
                            .lineLimit(1)
                        Text(timeAgo(entry.timestamp))
                            .font(.ui(16)).foregroundStyle(Color.ink2).lineLimit(1)
                    }
                    Spacer(minLength: 8)
                    turnValue(entry)
                } else {
                    HStack(spacing: 4) {
                        Text(player?.name ?? "—")
                            .font(.ui(12, weight: .semibold))
                            .foregroundStyle(Color.ink)
                        Group {
                            switch entry.kind {
                            case .bank:
                                HStack(spacing: 4) {
                                    Text("banked")
                                    Text("+\(entry.amount.formatted())")
                                        .font(.mono(12, weight: .bold)).lineLimit(1).minimumScaleFactor(0.7)
                                        .foregroundStyle(Color.walnut)
                                    if entry.hotDice {
                                        Image(systemName: "flame.fill")
                                            .font(.system(size: 10))
                                            .foregroundStyle(Color.gold)
                                    }
                                }
                            case .bust:
                                HStack(spacing: 4) {
                                    Text("busted")
                                    Text("(Farkle)").foregroundStyle(Color.crimson)
                                }
                            case .startFinalRound:
                                Text("triggered final round").foregroundStyle(Color.crimson)
                            case .endGame:
                                Text("won the game").foregroundStyle(Color.gold)
                            }
                        }
                        .font(.ui(12))
                        .foregroundStyle(Color.ink2)
                    }
                    Spacer()
                    Text(timeAgo(entry.timestamp))
                        .font(.mono(10))
                        .foregroundStyle(Color.ink3.opacity(0.7))
                }
                Image(systemName: "square.and.pencil")
                    .font(.system(size: spacious ? 26 : 20, weight: .medium))
                    .frame(width: 44, height: 44)
                    .foregroundStyle(Color.walnut)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, spacious ? 12 : 8)
            .background(spacious ? Color.clear : Color.paperSurface)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .stroke(Color.walnut.opacity(spacious ? 0 : 0.08), lineWidth: 0.5)
            )
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Edit scoring entry: \(player?.name ?? "Player") \(entry.kind == .bust ? "busted" : "banked \(entry.amount)")")
        .accessibilityAction(named: "Edit or undo this action") { if let action = game.actions.first(where: { $0.id == entry.id }) { onTap(action) } }
    }

    @ViewBuilder
    private func turnValue(_ entry: RecentTurn) -> some View {
        switch entry.kind {
        case .bank:
            HStack(spacing: 6) {
                Text("+\(entry.amount.formatted())")
                    .font(.mono(24, weight: .bold)).foregroundStyle(Color.walnut)
                    .lineLimit(1).fixedSize(horizontal: true, vertical: false)
                if entry.hotDice {
                    Image(systemName: "flame.fill").font(.system(size: 18)).foregroundStyle(Color.gold)
                }
            }
        case .bust:
            Text("Farkle").font(.ui(20, weight: .semibold)).foregroundStyle(Color.crimson)
        case .startFinalRound:
            Text("Final round").font(.ui(18, weight: .semibold)).foregroundStyle(Color.crimson)
        case .endGame:
            Text("Winner").font(.ui(20, weight: .semibold)).foregroundStyle(Color.walnut)
        }
    }

    private func timeAgo(_ date: Date) -> String {
        let f = RelativeDateTimeFormatter()
        f.unitsStyle = .abbreviated
        return f.localizedString(for: date, relativeTo: Date())
    }
}
