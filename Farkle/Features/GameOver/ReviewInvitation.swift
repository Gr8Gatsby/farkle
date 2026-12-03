import SwiftUI

/// A voluntary link: no timer, StoreKit prompt, or automatic presentation.
struct ReviewInvitation: View {
    @InterfaceLayout private var layout

    static let reviewURL = URL(string: "https://apps.apple.com/app/id6770128907?action=write-review")!

    var body: some View {
        Link(destination: Self.reviewURL) {
            VStack(spacing: 3) {
                Text("Enjoy the game?")
                    .font(.ui(layout.text(12)))
                    .foregroundStyle(Color.ink2)
                HStack(spacing: 6) {
                    Image(systemName: "star")
                        .font(.system(size: layout.icon(12), weight: .medium))
                    Text("Leave a 5-star review")
                        .font(.ui(layout.text(13), weight: .semibold))
                }
                .foregroundStyle(Color.walnut)
            }
            .frame(maxWidth: .infinity, minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Enjoy the game? Leave a 5-star review on the App Store")
    }
}
