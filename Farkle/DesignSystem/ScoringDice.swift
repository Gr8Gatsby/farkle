import SwiftUI

/// Space and underlines show which physical dice belong together.
struct ScoringDice: View {
    let groups: [[Int]]
    var size: CGFloat = 22

    var body: some View {
        HStack(alignment: .top, spacing: 7) {
            ForEach(Array(groups.enumerated()), id: \.offset) { _, faces in
                VStack(spacing: 4) {
                    HStack(spacing: 2) {
                        ForEach(Array(faces.enumerated()), id: \.offset) { _, face in
                            DieView(value: face, size: size)
                        }
                    }
                    if groups.count > 1 {
                        Rectangle().fill(Color.walnut.opacity(0.35)).frame(height: 1)
                    }
                }.fixedSize()
            }
        }
        .accessibilityHidden(true)
    }
}
