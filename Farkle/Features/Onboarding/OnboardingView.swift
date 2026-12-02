import SwiftUI

struct OnboardingView: View {
    var onStart: () -> Void

    var body: some View {
        ZStack {
            PaperBackground()
            VStack(spacing: 0) {
                Spacer(minLength: 40)

                // Hero dice cluster
                ZStack {
                    DieView(value: 5, size: 68)
                        .rotationEffect(.degrees(-12))
                        .offset(x: -78, y: 22)
                    DieView(value: 1, size: 84)
                        .rotationEffect(.degrees(6))
                        .offset(y: -8)
                    DieView(value: 1, size: 68)
                        .rotationEffect(.degrees(-3))
                        .offset(x: 78, y: 30)
                }
                .frame(height: 130)
                .padding(.bottom, 36)

                Text("Roll, hold,")
                    .font(.display(56))
                    .foregroundStyle(Color.ink) +
                Text("\nrepeat.")
                    .font(.display(56, italic: true))
                    .foregroundStyle(Color.walnut)

                VStack(alignment: .leading, spacing: 14) {
                    step(1, "Roll six dice.", "1s score 100, 5s score 50. Triples and longer combos score more.")
                    step(2, "Set aside what scored.", "Tap those points into this turn, then roll the rest.")
                    step(3, "Bank before you Farkle.", "Banking keeps the points. Roll with nothing scoring — a Farkle — and the turn is lost.")
                }
                .padding(.horizontal, 32)
                .padding(.top, 28)
                .padding(.bottom, 8)

                Text("By default your first bank needs 500 points, and the first to 10,000 wins — everyone else gets one last turn to catch up.")
                    .font(.ui(12))
                    .foregroundStyle(Color.ink3)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 32)
                    .padding(.top, 4)

                Spacer()

                Button(action: onStart) {
                    Text("Start a game")
                }
                .buttonStyle(WalnutButtonStyle(size: .large, fullWidth: true))
                .padding(.horizontal, 24)
                .padding(.bottom, 36)
            }
            .multilineTextAlignment(.center)
        }
    }

    private func step(_ n: Int, _ title: String, _ detail: String) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 12) {
            Text("\(n)")
                .font(.mono(13, weight: .bold))
                .foregroundStyle(Color.walnut)
                .frame(width: 20, height: 20)
                .background(Color.walnut.opacity(0.10))
                .clipShape(Circle())
                .alignmentGuide(.firstTextBaseline) { $0[.bottom] - 4 }
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.ui(15, weight: .semibold))
                    .foregroundStyle(Color.ink)
                Text(detail)
                    .font(.ui(13))
                    .foregroundStyle(Color.ink2)
                    .lineSpacing(2)
            }
            .multilineTextAlignment(.leading)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .combine)
    }
}

#Preview {
    OnboardingView(onStart: {})
}
