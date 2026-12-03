import SwiftUI

struct ScoreHelperSheet: View {
    let rules: HouseRules
    var onAdd: (Int, Bool) -> Void   // (total, usesAllDice for Hot Dice marking)
    var onCancel: () -> Void

    @State private var showLesson = false
    @State private var picks: [ScoreSheetEntry] = []
    @State private var diceUsed: Int = 0  // accumulated dice across picks

    private var catalog: ScoreSheetCatalog { ScoreSheetCatalog(rules: rules) }

    private var total: Int { picks.reduce(0) { $0 + $1.points } }
    private var usesAllDice: Bool { picks.contains(where: { $0.count == 6 }) || diceUsed == 6 }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                runningTotal
                    .padding(.horizontal, 16)
                    .padding(.top, 10)
                    .padding(.bottom, 8)

                ScrollView {
                    LazyVStack(spacing: 14, pinnedViews: []) {
                        ForEach(ScoreSheetSection.allCases) { section in
                            let entries = catalog.entries(in: section)
                            if !entries.isEmpty {
                                sectionBlock(title: section.rawValue, entries: entries)
                            }
                        }
                        Color.clear.frame(height: 8)
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 16)
                }
                .scrollIndicators(.hidden)

                footer
            }
            .background(PaperBackground())
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Cancel") { onCancel() }
                        .font(.ui(14))
                        .foregroundStyle(Color.ink2)
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button { showLesson = true } label: { Image(systemName: "book") }
                        .accessibilityLabel("How to play")
                }
                ToolbarItem(placement: .principal) {
                    Text("SCORING DICE")
                        .font(.ui(11, weight: .semibold))
                        .tracking(1.4)
                        .foregroundStyle(Color.ink3)
                }
            }
            .sheet(isPresented: $showLesson) {
                NavigationStack {
                    RulesView().toolbar {
                        ToolbarItem(placement: .confirmationAction) { Button("Done") { showLesson = false } }
                    }
                }
            }
            .toolbarBackground(.hidden, for: .navigationBar)
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    // MARK: subviews

    private var runningTotal: some View {
        ScrollView(.horizontal) {
            HStack(spacing: 8) {
                if picks.isEmpty {
                    Text("Select scoring dice").font(.ui(13)).foregroundStyle(Color.ink3)
                }
                ForEach(Array(picks.enumerated()), id: \.offset) { index, entry in
                    Button {
                        picks.remove(at: index)
                        diceUsed = min(6, picks.reduce(0) { $0 + $1.count })
                    } label: {
                        Text("\(entry.points.formatted()) ×")
                            .font(.mono(13)).padding(8)
                            .background(Color.walnut.opacity(0.08)).clipShape(Capsule())
                    }
                    .accessibilityLabel("Remove \(entry.label), \(entry.points) points")
                }
                if usesAllDice { Label("Hot dice", systemImage: "flame").font(.ui(12)).foregroundStyle(Color.walnut) }
            }
        }.scrollIndicators(.hidden).frame(minHeight: 44)
    }

    private func sectionBlock(title: String, entries: [ScoreSheetEntry]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            SectionLabel(text: title).padding(.horizontal, 4)
            VStack(spacing: 0) {
                ForEach(Array(entries.enumerated()), id: \.element.id) { idx, entry in
                    entryRow(entry: entry)
                    if idx < entries.count - 1 {
                        Rectangle().fill(Color.walnut.opacity(0.08))
                            .frame(height: 0.5)
                            .padding(.leading, 16)
                    }
                }
            }
            .background(Color.paperSurface)
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .stroke(Color.walnut.opacity(0.10), lineWidth: 0.5)
            )
        }
    }

    private func entryRow(entry: ScoreSheetEntry) -> some View {
        let count = picks.filter { $0.id == entry.id }.count
        return Button { pick(entry) } label: {
            HStack(spacing: 10) {
                VStack(alignment: .leading, spacing: 5) {
                    ScoringDice(groups: entry.groups)
                    if let caption = entry.visualCaption {
                        Text(caption).font(.ui(11)).foregroundStyle(Color.ink3)
                    }
                }
                Spacer(minLength: 4)
                MonoScoreText(value: entry.points, size: 15, weight: .bold, color: .walnut)
                if count > 0 {
                    Text("\(count)").font(.mono(12, weight: .bold))
                        .padding(6).background(Color.felt.opacity(0.15)).clipShape(Circle())
                } else {
                    Image(systemName: "plus").font(.system(size: 15))
                }
            }
            .padding(.horizontal, 12).padding(.vertical, 12)
            .background(count > 0 ? Color.felt.opacity(0.08) : .clear)
            .contentShape(Rectangle())
        }
        .buttonStyle(TapHighlightButtonStyle())
        .accessibilityLabel("Add \(entry.label), \(entry.points) points")
        .accessibilityValue(count == 0 ? "Not selected" : "Selected \(count) times")
    }

    private var footer: some View {
        VStack(spacing: 0) {
            Rectangle().fill(Color.walnut.opacity(0.10)).frame(height: 0.5)
            HStack(spacing: 10) {
                Button {
                    picks.removeAll()
                    diceUsed = 0
                } label: {
                    Text("Clear")
                        .frame(maxWidth: .infinity)
                        .frame(height: 50)
                        .foregroundStyle(Color.ink)
                        .background(Color.clear)
                        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .stroke(Color.walnut.opacity(0.25), lineWidth: 1.5)
                        )
                        .font(.ui(14, weight: .semibold))
                }
                .buttonStyle(.plain)
                .opacity(picks.isEmpty ? 0.4 : 1)
                .disabled(picks.isEmpty)

                Button {
                    onAdd(total, usesAllDice)
                } label: {
                    HStack(spacing: 6) {
                        Text("Add")
                        Text("+\(total.formatted())")
                            .font(.mono(15, weight: .bold)).lineLimit(1).minimumScaleFactor(0.6)
                    }
                }
                .buttonStyle(WalnutButtonStyle(size: .regular, fullWidth: true))
                .disabled(total == 0)
                .opacity(total == 0 ? 0.5 : 1)
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 18)
            .background(Color.paper.opacity(0.85).background(.ultraThinMaterial))
        }
    }

    private func pick(_ entry: ScoreSheetEntry) {
        picks.append(entry)
        diceUsed = min(6, diceUsed + entry.count)
    }
}

struct TapHighlightButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .background(configuration.isPressed ? Color.walnut.opacity(0.08) : Color.clear)
    }
}
