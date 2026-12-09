import SwiftUI

/// Keep entry within reach; use taller panes for a small, tappable dice reference.
/// Every combination remains available in the full guide, including in short panes.
struct DuoTurnTray<Controls: View>: View {
    let separate: Bool
    let rules: HouseRules
    var onAdd: (Int) -> Void
    @ViewBuilder var controls: (_ scrollsInput: Bool) -> Controls

    var body: some View {
        if separate {
            ViewThatFits(in: .vertical) {
                VStack(spacing: 20) {
                    reference
                    controls(false)
                }.fixedSize(horizontal: false, vertical: true)
                controls(false).fixedSize(horizontal: false, vertical: true)
                controls(true)
            }
        } else {
            controls(false)
        }
    }

    private var reference: some View {
        let catalog = ScoreSheetCatalog(rules: rules)
        let triples = catalog.entries(in: .threeOfAKind)
        let entries = catalog.entries(in: .singles) + [triples[0], triples[4]]
        return VStack(alignment: .leading, spacing: 8) {
            Text("Scoring Dice").font(.ui(18, weight: .semibold)).foregroundStyle(Color.ink2)
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
                ForEach(entries) { entry in
                    Button { onAdd(entry.points) } label: {
                        HStack(spacing: 6) {
                            ScoringDice(groups: entry.groups, size: 26)
                            Spacer(minLength: 0)
                            Text("+\(entry.points.formatted())").font(.mono(16, weight: .semibold))
                                .lineLimit(1).minimumScaleFactor(0.8)
                        }.frame(minHeight: 44).contentShape(Rectangle())
                    }.accessibilityLabel("Add \(entry.label), \(entry.points) points")
                }
            }
        }
        .buttonStyle(.plain).foregroundStyle(Color.walnut)
        .padding(.horizontal, 16).padding(.top, 12)
    }
}
