import SwiftUI

/// A worked example, never a guess about a player's real dice.
struct TurnLesson: View {
    @InterfaceLayout private var layout

    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            Text("Example · 4,500 already saved").font(.ui(layout.text(12))).foregroundStyle(Color.ink3)
            stage(1, "Roll six dice") {
                ScoringDice(groups: [[1,1,1,5,2,6]], size: layout.value(30, 40))
                    .accessibilityHidden(false)
                    .accessibilityLabel("Three ones, a five, a two, and a six")
            }
            stage(2, "Keep what scores") {
                HStack {
                    ScoringDice(groups: [[1,1,1],[5]], size: layout.value(30, 40))
                    Spacer()
                    BigScoreText(value: 350, size: layout.text(32), color: .walnut)
                }.accessibilityElement(children: .ignore)
                    .accessibilityLabel("Three ones score 300, plus a five scores 50: 350 points. Two dice remain.")
                Text("300 + 50 · 2 dice remain").font(.mono(layout.text(12))).foregroundStyle(Color.ink3)
            }
            stage(3, "Bank or roll again") {
                HStack {
                    Label("Bank", systemImage: "tray.and.arrow.down")
                    Spacer()
                    MonoScoreText(value: 4850, size: layout.text(23), weight: .bold, color: .felt)
                }
                .accessibilityElement(children: .ignore)
                .accessibilityLabel("Bank 350: saved total becomes 4,850")
                Divider()
                HStack {
                    ScoringDice(groups: [[2,3]], size: layout.value(26, 36))
                    Image(systemName: "arrow.right").accessibilityHidden(true)
                    Text("Farkle").foregroundStyle(Color.crimson)
                    Spacer()
                    Text("350 → 0").font(.mono(layout.text(19), weight: .bold)).lineLimit(1).minimumScaleFactor(0.7)
                }
                Text("Saved 4,500").font(.mono(layout.text(12))).foregroundStyle(Color.ink3)
            }
            Label("First bank ≥500", systemImage: "lock")
            Label("All six score? Roll all six again.", systemImage: "arrow.clockwise")
            Label("Target 10,000 · others get a final turn", systemImage: "trophy")
        }
        .font(.ui(layout.text(14), weight: .medium))
        .foregroundStyle(Color.ink)
    }

    private func stage<Content: View>(_ number: Int, _ title: String, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                Text(String(format: "%02d", number)).font(.mono(layout.text(12), weight: .bold)).foregroundStyle(Color.walnut)
                Text(title).font(.ui(layout.text(16), weight: .semibold))
            }
            content()
        }
    }
}
