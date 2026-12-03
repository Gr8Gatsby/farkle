import SwiftUI

/// A single row the user can tap to add a known scoring combo to their pending turn.
/// Stays a reference list (the player still has to recognize their hand) — not a calculator.
struct ScoreSheetEntry: Identifiable, Equatable {
    let id: String
    let face: Int       // the die face this row is about (0 for combos)
    let count: Int      // how many dice form the combo (0 for combos)
    let label: String
    let points: Int

    var groups: [[Int]] {
        switch id {
        case "straight": return [[1,2,3,4,5,6]]
        case "three-pair": return [[2,2],[4,4],[6,6]]
        case "two-triples": return [[3,3,3],[5,5,5]]
        case "four-pair": return [[4,4,4,4],[6,6]]
        default: return [Array(repeating: face == 0 ? 4 : face, count: count)]
        }
    }
    var visualCaption: String? {
        if id.hasSuffix("oak") { return "Any matching face" }
        return face == 0 ? label : nil
    }
}

enum ScoreSheetSection: String, CaseIterable, Identifiable {
    case singles = "Singles"
    case threeOfAKind = "Three of a kind"
    case ofAKind = "Four / Five / Six of a kind"
    case specials = "Special combos"
    var id: String { rawValue }
}

struct ScoreSheetCatalog {
    let rules: HouseRules

    func entries(in section: ScoreSheetSection) -> [ScoreSheetEntry] {
        switch section {
        case .singles:
            return [
                ScoreSheetEntry(id: "single-1", face: 1, count: 1, label: "Single 1", points: 100),
                ScoreSheetEntry(id: "single-5", face: 5, count: 1, label: "Single 5", points: 50)
            ]
        case .threeOfAKind:
            return (1...6).map { face in
                let pts = face == 1 ? 300 : face * 100
                return ScoreSheetEntry(id: "three-\(face)", face: face, count: 3,
                                       label: "Three \(face)s", points: pts)
            }
        case .ofAKind:
            return [
                ScoreSheetEntry(id: "four-oak", face: 0, count: 4,
                                label: "Four of a kind", points: 1000),
                ScoreSheetEntry(id: "five-oak", face: 0, count: 5,
                                label: "Five of a kind", points: 2000),
                ScoreSheetEntry(id: "six-oak", face: 0, count: 6,
                                label: "Six of a kind", points: 3000)
            ]
        case .specials:
            var out: [ScoreSheetEntry] = []
            if rules.straight {
                out.append(ScoreSheetEntry(id: "straight", face: 0, count: 6,
                                           label: "Straight 1–6", points: 1500))
            }
            if rules.threePair {
                out.append(ScoreSheetEntry(id: "three-pair", face: 0, count: 6,
                                           label: "Three pairs", points: 1500))
            }
            if rules.twoTriples {
                out.append(ScoreSheetEntry(id: "two-triples", face: 0, count: 6,
                                           label: "Two triplets", points: 2500))
            }
            if rules.fourOfAKindWithPair {
                out.append(ScoreSheetEntry(id: "four-pair", face: 0, count: 6,
                                           label: "4 of a kind w/ pair", points: 1500))
            }
            return out
        }
    }
}

