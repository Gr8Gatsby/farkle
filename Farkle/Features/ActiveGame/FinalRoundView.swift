import SwiftUI
import SwiftData

/// The "special screen" used for every remaining player's last roll once the
/// target has been crossed. Felt-green theme, prominent score-to-beat coaching,
/// and the same bank / bust / score-helper controls as the regular game.
struct FinalRoundView: View {
    @InterfaceLayout private var layout
    @Bindable var game: Game
    var onExit: () -> Void
    @Bindable var session: FarkleNetSession
    var redoHistory: TurnRedoHistory
    @Binding var scoringDiceVisible: Bool

    @Environment(\.modelContext) private var context
    @State private var showBankConfirm = false
    @State private var showBustConfirm = false
    @State private var showScoreHelper = false
    @State private var showKeypad = false
    @State private var showExitConfirm = false
    @State private var showInvite = false
    @State private var markHotDice = false

    private var engine: GameEngine { GameEngine(game: game, context: context, redoHistory: redoHistory) }

    private var trigger: Player? {
        guard let id = game.finalRoundTriggeredByPlayerID else { return nil }
        return game.players.first(where: { $0.id == id })
    }
    private var scoreToBeat: Int { game.scoreToBeat ?? game.targetScore }

    var body: some View {
        ZStack {
            Color.felt.ignoresSafeArea()
            LinearGradient(
                colors: [Color.white.opacity(0.06), .clear, Color.black.opacity(0.25)],
                startPoint: .top, endPoint: .bottom
            )
            .ignoresSafeArea()

            ScorebookLayout(boardColor: .felt) { placement in
                VStack(spacing: 0) {
                    if placement.sideTools {
                        finalRoundHeading(spacious: false)
                    } else {
                        topBar(spacious: placement.spacious, wide: placement.wide)
                    }
                    HStack(alignment: .top, spacing: 24) {
                        ScrollView {
                            VStack(spacing: 14) {
                                hero(spacious: placement.spacious || placement.separated)
                                currentPlayerCard(spacious: placement.spacious || placement.separated)
                                remainingPanel(spacious: placement.spacious || placement.separated)
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                        }
                        .scrollIndicators(.hidden)
                        if placement.wide && scoringDiceVisible {
                            TabletScoringReference(rules: game.rules,
                                onAdd: { points, hot in engine.addToPending(points); if hot { markHotDice = true } },
                                onGuide: { showScoreHelper = true }, onClose: { scoringDiceVisible = false })
                                .frame(width: 328).padding(.trailing, 24)
                        }
                    }
                }
            } tray: { spacious, separate in
                pendingTurnPanel(spacious: spacious, separate: separate)
            } tools: {
                leaveButton(spacious: false)
                inviteButton(spacious: false)
                historyButtons(spacious: false)
            }
        }
        .sheet(isPresented: $showBankConfirm) {
            BankConfirmSheet(
                game: game,
                hotDice: markHotDice,
                onConfirm: {
                    engine.bank(hotDice: markHotDice)
                    markHotDice = false
                    showBankConfirm = false
                },
                session: session
            )
            .presentationDetents(layout.isTablet ? [.height(480), .large] : [.medium])
            .presentationBackground(Color.paper)
        }
        .sheet(isPresented: $showBustConfirm) {
            BustConfirmSheet(
                game: game,
                onConfirm: {
                    engine.bust()
                    markHotDice = false
                    showBustConfirm = false
                }
            )
            .presentationDetents([.height(layout.value(280, 340))])
            .presentationBackground(Color.paper)
        }
        .sheet(isPresented: $showKeypad) {
            KeypadSheet(initial: 0, onAdd: { engine.addToPending($0); showKeypad = false }, onCancel: { showKeypad = false })
                .presentationDetents([.large])
        }
        .sheet(isPresented: $showScoreHelper) {
            ScoreHelperSheet(
                rules: game.rules,
                onAdd: { total, hot in
                    engine.addToPending(total)
                    if hot { markHotDice = true }
                    showScoreHelper = false
                },
                onCancel: { showScoreHelper = false }
            )
            .presentationDetents([.large])
            .presentationDragIndicator(.visible)
            .presentationBackground(Color.paper)
        }
        .sheet(isPresented: $showInvite) {
            InviteViewersSheet(session: session) { showInvite = false }
                .presentationDetents([.large])
                .presentationDragIndicator(.visible)
        }
        .alert("Leave game?", isPresented: $showExitConfirm) {
            Button("Leave", role: .destructive) {
                session.stopHosting()
                onExit()
            }
            Button("Stay", role: .cancel) {}
        } message: {
            Text("Your game is saved. You can resume it from Home.")
        }
        .onAppear {
            // Final-round screen IS the announcement now; mark it acknowledged so
            // the persisted flag stays consistent.
            if !game.finalRoundAnnouncementShown {
                engine.markFinalRoundAnnouncementShown()
            }
        }
    }

    // MARK: top bar

    private func topBar(spacious: Bool, wide: Bool) -> some View {
        HStack(spacing: 8) {
            leaveButton(spacious: spacious)
            inviteButton(spacious: spacious)
            if wide {
                Button { scoringDiceVisible.toggle() } label: {
                    Label("Scoring Dice", systemImage: "sidebar.right").font(.ui(spacious ? 20 : 17, weight: .semibold))
                }.foregroundStyle(Color.paper).frame(minHeight: 44)
                    .accessibilityValue(scoringDiceVisible ? "Open" : "Closed")
            }
            Spacer()
            finalRoundHeading(spacious: spacious)
            Spacer()
            historyButtons(spacious: spacious)
        }
        .padding(.horizontal, 14)
        .padding(.top, 8)
        .padding(.bottom, 6)
    }

    private func leaveButton(spacious: Bool) -> some View {
        Button {
            showExitConfirm = true
        } label: {
            Image(systemName: "chevron.left")
                .font(.system(size: spacious ? 22 : 13, weight: .semibold))
                .frame(width: 44, height: 44)
                .background(Color.white.opacity(0.10))
                .foregroundStyle(Color.paper)
                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Leave game")
    }

    private func finalRoundHeading(spacious: Bool) -> some View {
        VStack(spacing: 0) {
            Text("FINAL ROUND · \(game.finalRoundTurnsRemaining) LEFT")
                .font(.mono(spacious ? 16 : 10, weight: .bold))
                .tracking(1.4)
                .foregroundStyle(Color.gold)
        }
    }

    @ViewBuilder
    private func historyButtons(spacious: Bool) -> some View {
        if redoHistory.canRedo(game.id) {
            Button {
                if engine.redoLast() { markHotDice = redoHistory.restoredHotDice }
            } label: { Image(systemName: "arrow.uturn.forward").font(.system(size: spacious ? 22 : 17)).frame(width: 44, height: 44) }
            .foregroundStyle(Color.paper).accessibilityLabel("Redo last undo")
        }
        Button {
            undoLastTurn()
        } label: {
            HStack(spacing: 6) {
                Image(systemName: "arrow.uturn.backward")
                    .font(.system(size: spacious ? 22 : 11, weight: .semibold))
                Text("Undo")
                    .font(.ui(spacious ? 20 : 12, weight: .semibold))
            }
            .padding(.horizontal, 12)
            .frame(height: 44)
            .background(Color.white.opacity(0.10))
            .foregroundStyle(Color.paper)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
        .buttonStyle(.plain)
        .disabled(game.actions.isEmpty)
        .opacity(game.actions.isEmpty ? 0.4 : 1)
    }

    // MARK: hero

    private func hero(spacious: Bool) -> some View {
        VStack(spacing: 6) {
            Text("FINAL ROUND")
                .font(.ui(spacious ? 16 : 11, weight: .bold))
                .tracking(2.4)
                .foregroundStyle(Color.gold)
            if let player = game.activePlayer {
                let needs = scoreToBeat - player.bankedScore + 50
                if needs > 0 {
                    ViewThatFits(in: .horizontal) {
                        HStack(alignment: .firstTextBaseline, spacing: 8) {
                            Text("\(player.name) needs").font(.display(spacious ? 30 : 22))
                            winningAmount(needs, spacious: spacious)
                            Text("to win").font(.display(spacious ? 30 : 22))
                        }.fixedSize(horizontal: true, vertical: false)
                        VStack(spacing: 4) {
                            Text("\(player.name) needs").font(.display(spacious ? 30 : 22))
                            HStack(alignment: .firstTextBaseline, spacing: 8) {
                                winningAmount(needs, spacious: spacious)
                                Text("to win").font(.display(spacious ? 30 : 22))
                            }
                        }
                    }
                    .foregroundStyle(Color.paper)
                } else {
                    Text("Banking wins!")
                        .font(.display(spacious ? 36 : 28))
                        .foregroundStyle(Color.gold)
                }
            }
            if let trigger {
                Text("\(trigger.name) set the bar at \(scoreToBeat.formatted()).")
                    .font(.ui(spacious ? 18 : 12))
                    .foregroundStyle(Color.paper.opacity(0.7))
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
    }

    private func winningAmount(_ amount: Int, spacious: Bool) -> some View {
        Text(amount.formatted())
            .font(.display(spacious ? 48 : 36, italic: true))
            .lineLimit(1).minimumScaleFactor(0.6)
            .foregroundStyle(Color.gold2)
    }

    // MARK: current player

    @ViewBuilder
    private func currentPlayerCard(spacious: Bool) -> some View {
        if let player = game.activePlayer {
            let pending = game.pendingTurnScore
            let projected = player.bankedScore + pending
            let needs = scoreToBeat - player.bankedScore + 50

            HStack(spacing: 12) {
                AvatarView(name: player.name,
                           colorIndex: player.avatarIndex,
                           size: spacious ? 68 : 56,
                           active: true,
                           photoData: session.photoData(for: player.id))
                VStack(alignment: .leading, spacing: 2) {
                    Text(player.name)
                        .font(.display(spacious ? 36 : 28, italic: true))
                        .foregroundStyle(Color.paper)
                    if projected > scoreToBeat && pending > 0 {
                        Text("banking this wins!")
                            .font(.ui(spacious ? 20 : 13, weight: .bold))
                            .foregroundStyle(Color.gold)
                    } else {
                        Text("needs \(needs.formatted()) to win")
                            .font(.ui(spacious ? 18 : 12))
                            .foregroundStyle(Color.paper.opacity(0.75))
                    }
                }
                Spacer()
                if projected > scoreToBeat && pending > 0 {
                    Text("WIN")
                        .font(.mono(spacious ? 16 : 11, weight: .bold))
                        .tracking(1.4)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(Color.gold)
                        .foregroundStyle(Color.walnut)
                        .clipShape(Capsule())
                }
            }
            .padding(14)
            .background(Color.black.opacity(0.28))
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(Color.gold.opacity(0.45), lineWidth: 1)
            )
        }
    }

    // MARK: pending turn

    private func pendingTurnPanel(spacious: Bool, separate: Bool) -> some View {
        DuoTurnTray(separate: separate, rules: game.rules,
            onAdd: { engine.addToPending($0) }) { scrollsInput in
            PendingTurnCard(
                game: game,
                onQuickAdd: { engine.addToPending($0) },
                onClear: { engine.clearPending(); markHotDice = false },
                onFarkle: { showBustConfirm = true },
                onOther: { showKeypad = true },
                bankState: finalBankState,
                onBank: { showBankConfirm = true },
                onGuide: { showScoreHelper = true },
                spacious: spacious,
                showsTurnHeading: separate,
                scrollsInput: scrollsInput
            )
        }
    }

    // MARK: remaining players

    @ViewBuilder
    private func remainingPanel(spacious: Bool) -> some View {
        // Exclude the player currently rolling — they're shown in the hero card above.
        let queue = game.remainingFinalRoundPlayers.filter { $0.id != game.activePlayer?.id }
        if !queue.isEmpty {
            VStack(alignment: .leading, spacing: 8) {
                Text("STILL TO ROLL")
                    .font(.ui(spacious ? 16 : 10, weight: .bold))
                    .tracking(1.6)
                    .foregroundStyle(Color.paper.opacity(0.55))
                    .padding(.horizontal, 4)
                VStack(spacing: 0) {
                    ForEach(Array(queue.enumerated()), id: \.element.id) { idx, player in
                        rowRemaining(player: player, isNext: idx == 0, spacious: spacious)
                        if idx < queue.count - 1 {
                            Rectangle().fill(Color.paper.opacity(0.08)).frame(height: 0.5)
                        }
                    }
                }
                .padding(8)
                .background(Color.black.opacity(0.22))
                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(Color.paper.opacity(0.06), lineWidth: 0.5)
                )
            }
        }
    }

    private func rowRemaining(player: Player, isNext: Bool, spacious: Bool) -> some View {
        HStack(spacing: 10) {
            AvatarView(name: player.name,
                       colorIndex: player.avatarIndex,
                       size: spacious ? 36 : 24,
                       active: isNext,
                       photoData: session.photoData(for: player.id))
            VStack(alignment: .leading, spacing: 1) {
                HStack(spacing: 6) {
                    Text(player.name)
                        .font(.ui(spacious ? 20 : 13, weight: .semibold))
                        .foregroundStyle(Color.paper)
                    if isNext {
                        Text("UP NEXT")
                            .font(.mono(spacious ? 14 : 8, weight: .bold))
                            .tracking(0.6)
                            .padding(.horizontal, 5)
                            .padding(.vertical, 2)
                            .background(Color.gold)
                            .foregroundStyle(Color.walnut)
                            .clipShape(RoundedRectangle(cornerRadius: 3, style: .continuous))
                    }
                }
                let needs = scoreToBeat - player.bankedScore + 50
                Text("needs \(needs.formatted()) to win")
                    .font(.ui(spacious ? 17 : 10))
                    .foregroundStyle(Color.paper.opacity(0.65))
            }
            Spacer()
        }
        .padding(.horizontal, 6)
        .padding(.vertical, 6)
    }

    private func inviteButton(spacious: Bool) -> some View {
        let watching = session.connectedPeerCount > 0
        return Button {
            if session.role == .idle {
                session.startHosting(initialSnapshot: GameSnapshot(game: game, seq: 0,
                    roomCode: RoomCode.generate(), hostName: UIDevice.current.name))
            }
            showInvite = true
        } label: {
            HStack(spacing: 5) {
                if watching {
                    Image(systemName: "person.fill")
                        .font(.system(size: spacious ? 20 : 10, weight: .semibold))
                    Text("\(session.connectedPeerCount)")
                        .font(.mono(spacious ? 20 : 12, weight: .bold))
                } else {
                    Image(systemName: "dot.radiowaves.left.and.right")
                        .font(.system(size: spacious ? 22 : 12, weight: .semibold))
                }
            }
            .frame(width: watching ? nil : 44, height: 44)
            .padding(.horizontal, watching ? 12 : 0)
            .background(watching ? Color.gold.opacity(0.85) : Color.white.opacity(0.10))
            .foregroundStyle(watching ? Color.walnut : Color.paper)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(watching
                            ? "\(session.connectedPeerCount) viewers. Manage viewers."
                            : "Invite viewers")
    }

    private var finalBankState: BankButtonState {
        guard let player = game.activePlayer, game.pendingTurnScore > 0 else { return .empty }
        if let minimum = game.rules.mustOpenWith, player.bankedScore == 0, game.pendingTurnScore < minimum {
            return .needsOpen(required: minimum, remaining: minimum - game.pendingTurnScore)
        }
        let total = player.bankedScore + game.pendingTurnScore
        return .ready(amount: game.pendingTurnScore, totalAfter: total, note: hint(newTotal: total))
    }

    private func hint(newTotal: Int) -> String {
        if newTotal > scoreToBeat { return "WINS!" }
        if newTotal == scoreToBeat { return "TIE — TRIGGER WINS" }
        return "SHORT BY \((scoreToBeat - newTotal).formatted())"
    }
    private func undoLastTurn() {
        let turn = game.orderedActions.last { $0.kind == .bank || $0.kind == .bust }
        engine.undoLast(pendingHotDice: markHotDice)
        markHotDice = turn?.hotDice ?? false
    }

}
