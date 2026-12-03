import SwiftUI

/// One presentation value can drive both a number and its progress indicator.
struct AnimatedScoreValue<Content: View>: View {
    let value: Int
    var duration: Double
    var animateOnAppear: Bool
    var content: (Double) -> Content
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var displayed: Double

    init(value: Int, duration: Double = 0.8, animateOnAppear: Bool = false,
         @ViewBuilder content: @escaping (Double) -> Content) {
        self.value = value; self.duration = duration; self.animateOnAppear = animateOnAppear
        self.content = content
        _displayed = State(initialValue: animateOnAppear ? 0 : Double(value))
    }

    var body: some View {
        ScoreValueFrame(value: displayed, content: content)
            .onAppear {
                displayed = animateOnAppear && !reduceMotion ? 0 : Double(value)
                update(value)
            }
            .onChange(of: value) { _, next in update(next) }
    }

    private func update(_ next: Int) {
        withAnimation(reduceMotion ? nil : .easeOut(duration: duration)) { displayed = Double(next) }
    }
}

private struct ScoreValueFrame<Content: View>: View, Animatable {
    var value: Double
    var content: (Double) -> Content
    nonisolated var animatableData: Double {
        get { value }
        set { value = newValue }
    }
    var body: some View { content(value) }
}
