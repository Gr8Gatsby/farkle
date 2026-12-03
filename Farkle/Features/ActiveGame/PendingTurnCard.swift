import SwiftUI

/// What the Bank button should say. Computed by the parent so the regular and
/// final-round screens can share the same rules as `GameEngine.bank`.
enum BankButtonState: Equatable {
    case empty
    /// Still short of the opening minimum; carries how many more points are needed.
    case needsOpen(Int)
    case ready(amount: Int, totalAfter: Int, note: String?)

    var isEnabled: Bool {
        if case .ready = self { return true }
        return false
    }

    var title: String {
        switch self {
        case .empty: return "Bank"
        case .needsOpen(let mustOpen): return "Opens at \(mustOpen.formatted())"
        case .ready(let amount, _, _): return "Bank \(amount.formatted())"
        }
    }

    var caption: String {
        switch self {
        case .empty: return "Add points first"
        case .needsOpen(let remaining): return "\(remaining.formatted()) more"
        case .ready(_, let totalAfter, let note): return note ?? "→ \(totalAfter.formatted())"
        }
    }
}

/// The per-turn controls: scoring chips, the running pending total, Farkle,
/// and (when `onBank` is provided) the Bank button. The final-round screen
/// keeps its own coaching bar, so it passes `onBank: nil`.
struct PendingTurnCard: View {
    @Bindable var game: Game
    var onQuickAdd: (Int) -> Void
    var onClear: () -> Void
    var onFarkle: () -> Void
    var onOther: (() -> Void)? = nil
    var bankState: BankButtonState = .empty
    var onBank: (() -> Void)? = nil

    /// Scoring values a player most often sets aside. Anything else goes
    /// through the keypad ("Other…"), and full combos through the Score helper.
    // Keep 350 as a dedicated shortcut: it is a tribute to the owner's mom.
    private let chips = [50, 100, 300, 350, 500, 1000, 1500]
    private let columns = Array(repeating: GridItem(.flexible(), spacing: 8), count: 4)

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            header

            LazyVGrid(columns: columns, spacing: 8) {
                ForEach(chips, id: \.self) { v in
                    Button { onQuickAdd(v) } label: { Text("\(v)") }
                        .buttonStyle(ChipButtonStyle(fullWidth: true))
                        .accessibilityLabel("Add \(v)")
                }
                if let onOther {
                    Button(action: onOther) { Text("Other") }
                        .buttonStyle(ChipButtonStyle(size: 48, fontSize: 15, fullWidth: true))
                        .accessibilityLabel("Enter a custom amount")
                }
            }

            // Score on the left, Farkle on the right; Bank gets its own full-width
            // row so neither label truncates once the total reaches four digits.
            HStack(alignment: .firstTextBaseline, spacing: 8) {
                BigScoreText(value: game.pendingTurnScore, size: 44, color: .ink)
                    .contentTransition(.numericText(value: Double(game.pendingTurnScore)))
                    .animation(.easeOut(duration: 0.35), value: game.pendingTurnScore)
                Text("pending")
                    .font(.ui(13))
                    .foregroundStyle(Color.ink3)
                Spacer()
                farkleButton
            }

            if let onBank {
                bankButton(action: onBank)
                    .frame(maxWidth: .infinity)
            }
        }
        .padding(14)
        .background(Color.paperSurface)
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .shadow(color: Color.ink.opacity(0.10), radius: 12, x: 0, y: 4)
        .shadow(color: Color.ink.opacity(0.05), radius: 2, x: 0, y: 1)
    }

    private var header: some View {
        HStack {
            Text("THIS TURN · NOT BANKED YET")
                .font(.ui(10, weight: .bold))
                .tracking(1.4)
                .foregroundStyle(Color.ink3)
            Spacer()
            HStack(spacing: 8) {
                Text("\(game.pendingRollCount) dice")
                    .font(.mono(10))
                    .foregroundStyle(Color.ink3)
                if game.pendingTurnScore > 0 {
                    Button("Clear") { onClear() }
                        .font(.ui(12, weight: .semibold))
                        .foregroundStyle(Color.ink3)
                }
            }
        }
    }

    private var farkleButton: some View {
        Button {
            onFarkle()
        } label: {
            Text("FARKLE")
                .font(.ui(14, weight: .bold))
                .tracking(1.2)
                .foregroundStyle(Color.crimson)
                .padding(.horizontal, 16)
                .frame(height: 52)
                .background(Color.crimson.opacity(0.10))
                .clipShape(Capsule())
                .overlay(Capsule().stroke(Color.crimson.opacity(0.35), lineWidth: 1))
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Farkle — bust this turn")
    }

    private func bankButton(action: @escaping () -> Void) -> some View {
        let enabled = bankState.isEnabled
        return Button(action: action) {
            HStack {
                Text(bankState.title)
                    .font(.display(20, italic: true))
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                Spacer()
                Text(bankState.caption.uppercased())
                    .font(.mono(10, weight: .semibold))
                    .tracking(0.8)
                    .lineLimit(1)
                    .opacity(0.85)
            }
            .foregroundStyle(Color.walnutInk)
            .padding(.horizontal, 18)
            .frame(height: 52)
            .background(enabled ? Color.walnut : Color.walnut.opacity(0.35))
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            .shadow(color: enabled ? Color.walnutShadow : .clear, radius: 0, x: 0, y: 2)
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .accessibilityLabel("\(bankState.title), \(bankState.caption)")
    }
}

/// Minimal flow layout for chips.
struct FlowLayout: Layout {
    var spacing: CGFloat = 6

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let width = proposal.width ?? .infinity
        var rowWidth: CGFloat = 0
        var rowHeight: CGFloat = 0
        var totalHeight: CGFloat = 0
        var maxRowWidth: CGFloat = 0

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if rowWidth + size.width > width {
                totalHeight += rowHeight + spacing
                maxRowWidth = max(maxRowWidth, rowWidth - spacing)
                rowWidth = 0
                rowHeight = 0
            }
            rowWidth += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
        totalHeight += rowHeight
        maxRowWidth = max(maxRowWidth, rowWidth - spacing)
        return CGSize(width: maxRowWidth, height: totalHeight)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX
        var y = bounds.minY
        var rowHeight: CGFloat = 0

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x + size.width > bounds.maxX {
                x = bounds.minX
                y += rowHeight + spacing
                rowHeight = 0
            }
            subview.place(at: CGPoint(x: x, y: y), proposal: .unspecified)
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
    }
}
