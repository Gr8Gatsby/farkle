import SwiftUI

/// Uses a full tablet window for readable scores, recovery, and a landscape reference.
struct TabletGameWorkspace: View {
    let game: Game
    var session: FarkleNetSession?
    var scoringDiceVisible: Bool
    var onToggleScoringDice: () -> Void
    var onEditPlayers: () -> Void
    var onEditAction: (ActionLogEntry) -> Void
    var onAdd: (Int, Bool) -> Void
    var onGuide: () -> Void

    var body: some View {
        GeometryReader { geometry in
            let landscape = geometry.size.width >= 1000
            HStack(alignment: .top, spacing: 24) {
                ScrollView {
                    VStack(alignment: .leading, spacing: 24) {
                        TabletStandingsBoard(game: game, session: session, landscape: landscape, onEdit: onEditPlayers)
                        RecentActionsLog(game: game, onTap: onEditAction, session: session, spacious: true)
                    }.padding(.bottom, 20)
                }.scrollIndicators(.hidden)
                if landscape && scoringDiceVisible {
                    TabletScoringReference(rules: game.rules, onAdd: onAdd, onGuide: onGuide, onClose: onToggleScoringDice)
                        .frame(width: 328)
                }
            }.padding(.horizontal, 24).padding(.top, 8)
        }
    }
}
