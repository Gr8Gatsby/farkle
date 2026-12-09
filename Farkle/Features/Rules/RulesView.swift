import SwiftUI

struct RulesView: View {
    @InterfaceLayout private var layout

    private var catalog: ScoreSheetCatalog { ScoreSheetCatalog(rules: .default) }

    var body: some View {
        ZStack {
            PaperBackground()
            ScrollView {
                VStack(alignment: .leading, spacing: 24) {
                    Text("One turn").font(.display(layout.text(38))).foregroundStyle(Color.ink)
                    TurnLesson()
                    SectionLabel(text: "All combinations")
                    ForEach(ScoreSheetSection.allCases) { section in
                        VStack(alignment: .leading, spacing: 12) {
                            SectionLabel(text: section.rawValue)
                            ForEach(catalog.entries(in: section)) { entry in
                                HStack {
                                    VStack(alignment: .leading, spacing: 4) {
                                        ScoringDice(groups: entry.groups, size: layout.value(22, 36))
                                        if let caption = entry.visualCaption {
                                            Text(caption).font(.ui(layout.text(12))).foregroundStyle(Color.ink3)
                                        }
                                    }
                                    Spacer()
                                    MonoScoreText(value: entry.points, size: layout.value(15, 24), weight: .bold, color: .walnut)
                                }
                                .accessibilityElement(children: .ignore)
                                .accessibilityLabel("\(entry.label), \(entry.points) points")
                                Divider()
                            }
                        }
                    }
                    Text("Special combinations and the first-bank minimum can be changed in House rules.")
                        .font(.ui(layout.text(12))).foregroundStyle(Color.ink3)
                }
                .padding(20).padding(.bottom, 40)
                .frame(maxWidth: layout.value(680, 800), alignment: .leading).frame(maxWidth: .infinity)
            }.scrollIndicators(.hidden)
        }
    }
}
