import SwiftUI

/// Live interpolation, with optional counting from zero for a celebration.
struct CountUpScore: View {
    let value: Int
    var duration: Double = 1.4
    var size: CGFloat = 36
    var color: Color = .walnut
    var animateOnAppear = true
    var serif = false
    @State private var layoutValue: Int

    init(value: Int, duration: Double = 1.4, size: CGFloat = 36, color: Color = .walnut,
         animateOnAppear: Bool = true, serif: Bool = false) {
        self.value = value; self.duration = duration; self.size = size; self.color = color
        self.animateOnAppear = animateOnAppear; self.serif = serif
        _layoutValue = State(initialValue: value)
    }

    var body: some View {
        AnimatedScoreValue(value: value, duration: duration, animateOnAppear: animateOnAppear) { presented in
            Text(layoutValue, format: .number).hidden()
                .overlay(alignment: .leading) { Text(Int(presented.rounded()), format: .number) }
                .font(serif ? .display(size) : .mono(size, weight: .bold))
                .foregroundStyle(color).monospacedDigit()
                .lineLimit(1).minimumScaleFactor(0.5).fixedSize(horizontal: false, vertical: true)
        }
        .accessibilityElement(children: .ignore).accessibilityLabel(value.formatted())
        .onChange(of: value) { _, next in layoutValue = max(layoutValue, next) }
    }
}
