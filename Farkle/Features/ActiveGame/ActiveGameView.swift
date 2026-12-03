import SwiftUI
import SwiftData

struct ActiveGameView: View {
    @Bindable var game: Game
    /// nil = leave to Home; non-nil = switch to that game id (rematch).
    var onExit: (PersistentIdentifier?) -> Void

    @Environment(\.modelContext) private var context
    @State private var showBankConfirm = false
    @State private var showBustConfirm = false
    @State private var showScoreHelper = false
    @State private var showKeypad = false
    @State private var showExitConfirm = false
    @State private var showInvite = false
    @State private var showEditPlayers = false
    @State private var markHotDice = false
    /// Shown briefly after an ordinary bank so it can be undone in one tap.
    @State private var toast: BankToast?

    private struct BankToast: Equatable {
        let playerID: UUID
        let amount: Int
    }

    @State private var netSession = FarkleNetSession()

    private var engine: GameEngine { GameEngine(game: game, context: context) }

    var body: some View {
        bodyContent
            .hostBroadcaster(game: game, session: netSession)
            .onAppear { startHostingIfNeeded() }
            .onDisappear {
                // Closing the active-game view also wraps up hosting cleanly,
                // so joiners on an ended-game scoreboard get a graceful end.
                netSession.stopHosting()
            }
    }

    @ViewBuilder
    private var bodyContent: some View {
        if game.endedAt != nil {
            GameOverView(game: game,
                         onUndo: {
                             engine.undoLast()  // undoes endGame entry; rebuild restores game
                         },
                         onExit: { onExit(nil) },
                         onRematch: rematch,
                         session: netSession)
        } else if game.isInFinalRound {
            FinalRoundView(game: game, onExit: { onExit(nil) }, session: netSession)
        } else {
            ZStack(alignment: .bottom) {
                PaperBackground()
                VStack(spacing: 0) {
                    topBar
                    ScrollView {
                        VStack(spacing: 12) {
                            StandingsLadder(game: game,
                                            session: netSession,
                                            onEdit: { showEditPlayers = true })
                            Color.clear.frame(height: 8)
                        }
                        .padding(.horizontal, 14)
                        .padding(.top, 8)
                    }
                    .scrollIndicators(.hidden)
                    .overlay(alignment: .bottom) {
                        if let toast {
                            bankToast(toast)
                                .padding(.horizontal, 24)
                                .padding(.bottom, 12)
                                .transition(.move(edge: .bottom).combined(with: .opacity))
                        }
                    }
                    turnCard
                        .padding(.horizontal, 14)
                        .padding(.top, 8)
                    scoreHelperLink
                }
            }
            .animation(.spring(response: 0.35, dampingFraction: 0.8), value: toast)
            .sheet(isPresented: $showBankConfirm) {
                BankConfirmSheet(
                    game: game,
                    hotDice: markHotDice,
                    onConfirm: {
                        performBank()
                        showBankConfirm = false
                    },
                    session: netSession
                )
                .presentationDetents([.medium])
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
                .presentationDetents([.fraction(0.4)])
                .presentationBackground(Color.paper)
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
            .sheet(isPresented: $showKeypad) {
                KeypadSheet(initial: 0,
                            onAdd: { engine.addToPending($0); showKeypad = false },
                            onCancel: { showKeypad = false })
                    .presentationDetents([.large])
                    .presentationDragIndicator(.visible)
                    .presentationBackground(Color.paper)
            }
            .sheet(isPresented: $showInvite) {
                InviteViewersSheet(session: netSession) {
                    showInvite = false
                }
                .presentationDetents([.large])
                .presentationDragIndicator(.visible)
            }
            .sheet(isPresented: $showEditPlayers) {
                EditPlayersSheet(game: game,
                                 onDone: { showEditPlayers = false },
                                 session: netSession)
                    .presentationDetents([.large])
                    .presentationDragIndicator(.visible)
            }
            .alert("Leave game?", isPresented: $showExitConfirm) {
                Button("Leave", role: .destructive) {
                    netSession.stopHosting()
                    onExit(nil)
                }
                Button("Stay", role: .cancel) {}
            } message: {
                Text("Your game is saved. You can resume it from Home.")
            }
            .task(id: toast) {
                guard toast != nil else { return }
                try? await Task.sleep(for: .seconds(5))
                withAnimation { toast = nil }
            }
        }
    }

    // MARK: - Top bar

    private var topBar: some View {
        ZStack {
            HStack(spacing: 8) {
                Button {
                    showExitConfirm = true
                } label: {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 13, weight: .semibold))
                        .frame(width: 36, height: 36)
                        .background(Color.walnut.opacity(0.08))
                        .foregroundStyle(Color.ink)
                        .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Leave game")

                viewersButton

                Spacer()

                Button {
                    engine.undoLast()
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "arrow.uturn.backward")
                            .font(.system(size: 11, weight: .semibold))
                        Text("Undo")
                            .font(.ui(12, weight: .semibold))
                    }
                    .padding(.horizontal, 12)
                    .frame(height: 36)
                    .background(Color.walnut.opacity(0.08))
                    .foregroundStyle(Color.ink)
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                }
                .buttonStyle(.plain)
                .disabled(game.actions.isEmpty)
                .opacity(game.actions.isEmpty ? 0.4 : 1)
            }

            // Whose turn it is — the question everyone at the table is asking.
            if let player = game.activePlayer {
                VStack(spacing: 1) {
                    Text("\(player.name)'s turn")
                        .font(.display(20, italic: true))
                        .foregroundStyle(Color.ink)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                    Text("ROUND \(game.currentRound) · TO \(game.targetScore.formatted())")
                        .font(.mono(10, weight: .semibold))
                        .tracking(1.2)
                        .foregroundStyle(Color.ink3)
                }
                .padding(.horizontal, 56)
                .allowsHitTesting(false)
            }
        }
        .padding(.horizontal, 14)
        .padding(.top, 8)
        .padding(.bottom, 6)
    }

    // MARK: - Turn

    private var turnCard: some View {
        PendingTurnCard(
            game: game,
            onQuickAdd: { engine.addToPending($0) },
            onClear: { engine.clearPending() },
            onFarkle: { showBustConfirm = true },
            onOther: { showKeypad = true },
            bankState: bankState,
            onBank: { requestBank() }
        )
    }

    private var bankState: BankButtonState {
        guard let player = game.activePlayer else { return .empty }
        let pending = game.pendingTurnScore
        guard pending > 0 else { return .empty }
        if let mustOpen = game.rules.mustOpenWith, player.bankedScore == 0, pending < mustOpen {
            return .needsOpen(mustOpen - pending)
        }
        let total = player.bankedScore + pending
        let note: String? = total >= game.targetScore ? "HITS TARGET" : nil
        return .ready(amount: pending, totalAfter: total, note: note)
    }

    /// Ordinary banks go straight through (undoable via the toast). Only a bank
    /// that crosses the target — which starts the final round — asks first.
    private func requestBank() {
        if case .ready(_, let total, _) = bankState, total >= game.targetScore {
            showBankConfirm = true
        } else {
            performBank()
        }
    }

    private func performBank() {
        guard let player = game.activePlayer, game.pendingTurnScore > 0 else { return }
        let amount = game.pendingTurnScore
        engine.bank(hotDice: markHotDice)
        markHotDice = false
        withAnimation { toast = BankToast(playerID: player.id, amount: amount) }
    }

    private func bankToast(_ toast: BankToast) -> some View {
        let name = game.players.first(where: { $0.id == toast.playerID })?.name ?? "Player"
        return HStack(spacing: 10) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundStyle(Color.felt)
            Text("\(name) banked \(toast.amount.formatted())")
                .font(.ui(13, weight: .semibold))
                .foregroundStyle(Color.ink)
            Spacer()
            Button {
                engine.undoLast()
                withAnimation { self.toast = nil }
            } label: {
                Text("Undo")
                    .font(.ui(13, weight: .bold))
                    .foregroundStyle(Color.walnut)
            }
            .accessibilityLabel("Undo bank")
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(Color.walnut.opacity(0.12), lineWidth: 0.5)
        )
        .shadow(color: Color.ink.opacity(0.14), radius: 14, x: 0, y: 6)
        .accessibilityElement(children: .combine)
    }

    // MARK: - Secondary

    private var scoreHelperLink: some View {
        Button {
            showScoreHelper = true
        } label: {
            HStack(spacing: 6) {
                Image(systemName: "die.face.5")
                    .font(.system(size: 13, weight: .semibold))
                Text("What's this worth?")
                    .font(.ui(13, weight: .semibold))
            }
            .foregroundStyle(Color.walnut)
        }
        .padding(.top, 8)
        .padding(.bottom, 20)
        .accessibilityLabel("Open score helper")
    }

    /// Spectator broadcast. Shows a viewer count once someone is watching;
    /// otherwise just an unobtrusive icon so the room code doesn't compete
    /// with the turn for attention.
    @ViewBuilder
    private var viewersButton: some View {
        let watching = netSession.connectedPeerCount > 0
        Button {
            showInvite = true
        } label: {
            HStack(spacing: 5) {
                if watching {
                    Image(systemName: "person.fill")
                        .font(.system(size: 10, weight: .semibold))
                    Text("\(netSession.connectedPeerCount)")
                        .font(.mono(12, weight: .bold))
                } else {
                    Image(systemName: "dot.radiowaves.left.and.right")
                        .font(.system(size: 12, weight: .semibold))
                }
            }
            .frame(width: watching ? nil : 36, height: 36)
            .padding(.horizontal, watching ? 12 : 0)
            .background(watching ? Color.felt.opacity(0.85) : Color.walnut.opacity(0.08))
            .foregroundStyle(watching ? Color.paper : Color.ink)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(watching
                            ? "\(netSession.connectedPeerCount) viewers. Manage viewers."
                            : "Invite viewers")
    }

    private func startHostingIfNeeded() {
        guard netSession.role == .idle else { return }
        let snapshot = GameSnapshot(
            game: game,
            seq: 0,
            roomCode: RoomCode.generate(),
            hostName: UIDevice.current.name
        )
        netSession.startHosting(initialSnapshot: snapshot)
    }

    private func rematch() {
        let next = Game(name: Game.generateName(),
                        targetScore: game.targetScore,
                        rules: game.rules,
                        players: game.orderedPlayers.enumerated().map { idx, p in
                            Player(name: p.name, avatarIndex: p.avatarIndex, orderIndex: idx)
                        })
        context.insert(next)
        try? context.save()
        netSession.stopHosting()  // close the old session; new game can re-host on appear
        onExit(next.persistentModelID)
    }
}
