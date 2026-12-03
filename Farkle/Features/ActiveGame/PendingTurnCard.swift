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
    @Bindable var game: Game
    var onQuickAdd: (Int) -> Void
    var onClear: () -> Void
    var onFarkle: () -> Void
    var onOther: (() -> Void)? = nil
    var bankState: BankButtonState = .empty
    var onBank: (() -> Void)? = nil
    var onGuide: (() -> Void)? = nil
    var spacious = false

    // 350 is a dedicated shortcut in tribute to Kevin's mom.
    private let chips = [50, 100, 300, 350, 500, 1000, 1500]
    private let columns = Array(repeating: GridItem(.flexible(), spacing: 7), count: 4)

    var body: some View {
        VStack(spacing: 8) {
            HStack(spacing: 8) {
                CountUpScore(value: game.pendingTurnScore, duration: 0.6, size: spacious ? 44 : 32, color: .ink, animateOnAppear: false, serif: true)
                    .accessibilityLabel("\(game.pendingTurnScore) points this turn")
                    .frame(maxWidth: .infinity, alignment: .leading)
                Button("Clear", action: onClear)
                    .font(.ui(spacious ? 20 : 13, weight: .semibold))
                    .foregroundStyle(Color.ink3)
                    .frame(minWidth: 44, minHeight: 44)
                    .disabled(game.pendingTurnScore == 0)
                if let onGuide {
                    Button(action: onGuide) {
                        Image(systemName: "book")
                            .font(.system(size: spacious ? 26 : 17))
                            .frame(width: spacious ? 52 : 44, height: spacious ? 52 : 44)
                            .background(Color.walnut.opacity(0.06))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                    .accessibilityLabel("Scoring guide")
                }
            }
            .buttonStyle(.plain)
            .foregroundStyle(Color.walnut)
            .frame(height: spacious ? 60 : 44)

            LazyVGrid(columns: columns, spacing: 7) {
                ForEach(chips, id: \.self) { value in
                    Button { onQuickAdd(value) } label: { Text(value.formatted()) }
                        .buttonStyle(ChipButtonStyle(size: spacious ? 60 : 46, fontSize: spacious ? 24 : 16, fullWidth: true))
                        .accessibilityLabel("Add \(value) points")
                }
                if let onOther {
                    Button("Other", action: onOther)
                        .buttonStyle(ChipButtonStyle(size: spacious ? 60 : 46, fontSize: spacious ? 24 : 15, fullWidth: true))
                        .accessibilityLabel("Enter a custom amount")
                }
            }
            HStack(spacing: 8) {
                if let onBank {
                    Button(action: onBank) {
                        Group {
                            if spacious {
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
                        .frame(maxWidth: .infinity, minHeight: spacious ? 64 : 52)
                        .foregroundStyle(Color.walnutInk)
                        .background(Color.walnut.opacity(bankState.isEnabled ? 1 : 0.35))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .disabled(!bankState.isEnabled)
                    .accessibilityLabel("\(bankState.title), \(bankState.caption)")
                }
                Button(action: onFarkle) {
                    Text("Farkle").font(.ui(spacious ? 24 : 16, weight: .bold))
                        .frame(maxWidth: .infinity, minHeight: spacious ? 64 : 52)
                        .foregroundStyle(Color.crimson)
                        .background(Color.crimson.opacity(0.10))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .accessibilityLabel("Farkle — lose this turn's points")
            }
            .buttonStyle(.plain)
            .padding(.top, 4)
        }
        .padding(.horizontal, 16).padding(.top, 8).padding(.bottom, 12)
        .background(Color.paperSurface)
        .overlay(alignment: .top) { Rectangle().fill(Color.walnut.opacity(0.15)).frame(height: 0.5) }
    }
}
