import SwiftUI

/// Always available beside a wide table; exact combinations follow this game's house rules.
struct TabletScoringReference: View {
    let rules: HouseRules
    var onAdd: (Int, Bool) -> Void
    var onGuide: () -> Void
    var onClose: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 6) {
                HStack {
                    Text("Scoring Dice").font(.ui(17, weight: .semibold))
                    Spacer()
                    Button(action: onGuide) { Image(systemName: "book").frame(width: 44, height: 44) }
                        .font(.system(size: 32)).accessibilityLabel("Full scoring guide")
                    Button(action: onClose) { Image(systemName: "xmark").frame(width: 44, height: 44) }
                        .font(.system(size: 19)).accessibilityLabel("Close Scoring Dice")
                }
                ForEach(ScoreSheetSection.allCases) { section in
                    let entries = ScoreSheetCatalog(rules: rules).entries(in: section)
                    if !entries.isEmpty {
                        Text(section.rawValue).font(.ui(14, weight: .semibold)).foregroundStyle(Color.ink3).padding(.top, 4)
                        ForEach(entries) { entry in
                            Button { onAdd(entry.points, entry.count == 6) } label: {
                                HStack(spacing: 8) {
                                    VStack(alignment: .leading, spacing: 4) {
                                        ScoringDice(groups: entry.groups, size: 32)
                                        if let caption = entry.visualCaption {
                                            Text(caption).font(.ui(13)).foregroundStyle(Color.ink3)
                                        }
                                    }
                                    Spacer(minLength: 4)
                                    Text("+\(entry.points.formatted())").font(.mono(17, weight: .bold))
                                        .lineLimit(1).minimumScaleFactor(0.7)
                                }.frame(minHeight: 44).contentShape(Rectangle())
                            }
                            .accessibilityLabel("Add \(entry.label), \(entry.points) points")
                            Divider()
                        }
                    }
                }
            }.padding(.horizontal, 10).padding(.bottom, 8)
        }
        .scrollIndicators(.hidden)
        .foregroundStyle(Color.walnut)
        .buttonStyle(.plain)
        .background(Color.paperSurface.opacity(0.55))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}
