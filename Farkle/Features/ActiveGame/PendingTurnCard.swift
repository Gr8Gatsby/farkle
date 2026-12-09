import SwiftUI

/// What the Bank button should say. Computed by the parent so the regular and
/// final-round screens can share the same rules as `GameEngine.bank`.
enum BankButtonState: Equatable {
    case empty
    /// Still short of the opening minimum; carries how many more points are needed.
    case needsOpen(required: Int, remaining: Int)
    case ready(amount: Int, totalAfter: Int, note: String?)

    var isEnabled: Bool {
        if case .ready = self { return true }
        return false
    }

    var title: String {
        switch self {
        case .empty: return "Bank"
        case .needsOpen(let mustOpen, _): return "Opens at \(mustOpen.formatted())"
        case .ready(let amount, _, _): return "Bank \(amount.formatted())"
        }
    }

    var caption: String {
        switch self {
        case .empty: return "Add points first"
        case .needsOpen(_, let remaining): return "\(remaining.formatted()) more"
        case .ready(_, let totalAfter, _): return "→ \(totalAfter.formatted())"
        }
    }
}

/// A keyboard-like input dock shared by regular and final turns.
struct PendingTurnCard: View {
    @ScaledMetric(relativeTo: .body) private var minimumKeyWidth: CGFloat = 72
    @Bindable var game: Game
    var onQuickAdd: (Int) -> Void
    var onClear: () -> Void
    var onFarkle: () -> Void
    var onOther: (() -> Void)? = nil
    var bankState: BankButtonState = .empty
    var onBank: (() -> Void)? = nil
    var onGuide: (() -> Void)? = nil
    var spacious = false
    var showsTurnHeading = false
    var scrollsInput = false

    // 350 is a dedicated shortcut in tribute to Kevin's mom.
    private let chips = [50, 100, 300, 350, 500, 1000, 1500]

    var body: some View {
        VStack(spacing: 8) {
            if scrollsInput {
                ScrollView { inputContent }.scrollIndicators(.hidden)
            } else {
                inputContent
            }
            turnActions
        }
        .padding(.horizontal, 16).padding(.top, 8).padding(.bottom, 12)
        .background(Color.paperSurface)
        .overlay(alignment: .top) { Rectangle().fill(Color.walnut.opacity(0.15)).frame(height: 0.5) }
    }

    private var inputContent: some View {
        VStack(spacing: 8) {
            if showsTurnHeading, let player = game.activePlayer {
                VStack(alignment: .leading, spacing: 3) {
                    Text("\(player.name)’s turn").font(.display(32, italic: true))
                        .lineLimit(2)
                }
                .foregroundStyle(Color.ink)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            if showsTurnHeading {
                Text("Pending points")
                    .font(.ui(14, weight: .semibold))
                    .foregroundStyle(Color.ink2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            HStack(spacing: 8) {
                CountUpScore(value: game.pendingTurnScore, duration: 0.6, size: showsTurnHeading ? 52 : (spacious ? 44 : 32), color: .ink, animateOnAppear: false, serif: true)
                    .accessibilityLabel("\(game.pendingTurnScore) points this turn")
                    .frame(maxWidth: .infinity, alignment: .leading)
                Button("Clear", action: onClear)
                    .font(.ui(spacious || showsTurnHeading ? 20 : 13, weight: .semibold))
                    .foregroundStyle(Color.ink3)
                    .frame(minWidth: 44, minHeight: 44)
                    .disabled(game.pendingTurnScore == 0)
                if let onGuide {
                    Button(action: onGuide) {
                        Image(systemName: "book")
                            .font(.system(size: spacious || showsTurnHeading ? 26 : 17))
                            .frame(width: spacious ? 52 : 44, height: spacious ? 52 : 44)
                            .background(Color.walnut.opacity(0.06))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                    .accessibilityLabel("Scoring guide")
                }
            }
            .buttonStyle(.plain)
            .foregroundStyle(Color.walnut)
            .frame(height: spacious || showsTurnHeading ? 60 : 44)

            if showsTurnHeading, let player = game.activePlayer {
                HStack {
                    Text("If banked").font(.ui(14)).foregroundStyle(Color.ink2)
                    Spacer(minLength: 4)
                    Text("\(player.bankedScore.formatted()) → \((player.bankedScore + game.pendingTurnScore).formatted())")
                        .font(.mono(16, weight: .medium)).lineLimit(1).minimumScaleFactor(0.7)
                }
                .foregroundStyle(Color.walnut)
                .accessibilityElement(children: .combine)
            }

            if showsTurnHeading {
                ViewThatFits(in: .horizontal) {
                    scoreKeys(columns: 4)
                        .frame(minWidth: minimumKeyWidth * ThemeStore.shared.theme.fontScale * 4 + 21)
                    scoreKeys(columns: 2)
                }
            } else {
                scoreKeys(columns: 4)
            }
        }
    }

    private func scoreKeys(columns: Int) -> some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 7), count: columns), spacing: 7) {
                ForEach(chips, id: \.self) { value in
                    Button { onQuickAdd(value) } label: { Text(value.formatted()) }
                        .buttonStyle(ChipButtonStyle(size: spacious ? 60 : (showsTurnHeading ? 56 : 46), fontSize: spacious ? 24 : (showsTurnHeading ? 20 : 16), fullWidth: true))
                        .accessibilityLabel("Add \(value) points")
                }
                if let onOther {
                    Button("Other", action: onOther)
                        .buttonStyle(ChipButtonStyle(size: spacious ? 60 : (showsTurnHeading ? 56 : 46), fontSize: spacious ? 24 : (showsTurnHeading ? 20 : 15), fullWidth: true))
                        .accessibilityLabel("Enter a custom amount")
                }
        }
    }

    private var turnActions: some View {
        HStack(spacing: 8) {
                if let onBank {
                    Button(action: onBank) {
                        Group {
                            if showsTurnHeading {
                                Text(bankState.title).font(.ui(20, weight: .bold))
                            } else if spacious {
                                HStack(spacing: 16) {
                                    Text(bankState.title).font(.ui(26, weight: .bold))
                                    Spacer(minLength: 4)
                                    Text(bankState.caption).font(.mono(22, weight: .semibold))
                                }.padding(.horizontal, 20)
                            } else {
                                VStack(spacing: 2) {
                                    Text(bankState.title).font(.ui(16, weight: .bold))
                                    Text(bankState.caption).font(.mono(11))
                                }
                            }
                        }
                        .lineLimit(1).minimumScaleFactor(0.65)
                        .frame(maxWidth: .infinity, minHeight: spacious ? 64 : (showsTurnHeading ? 60 : 52))
                        .foregroundStyle(Color.walnutInk)
                        .background(Color.walnut.opacity(bankState.isEnabled ? 1 : 0.35))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .disabled(!bankState.isEnabled)
                    .accessibilityLabel("\(bankState.title), \(bankState.caption)")
                }
                Button(action: onFarkle) {
                    Text("Farkle").font(.ui(spacious ? 24 : (showsTurnHeading ? 20 : 16), weight: .bold))
                        .frame(maxWidth: .infinity, minHeight: spacious ? 64 : (showsTurnHeading ? 60 : 52))
                        .foregroundStyle(Color.crimson)
                        .background(Color.crimson.opacity(0.10))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .accessibilityLabel("Farkle — lose this turn's points")
            }
            .buttonStyle(.plain)
            .padding(.top, 4)
    }
}
