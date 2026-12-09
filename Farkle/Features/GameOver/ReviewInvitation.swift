import SwiftUI

/// A voluntary link: no timer, StoreKit prompt, or automatic presentation.
struct ReviewInvitation: View {
    @InterfaceLayout private var layout

    static let reviewURL = URL(string: "https://apps.apple.com/app/id6770128907?action=write-review")!

    var body: some View {
        Link(destination: Self.reviewURL) {
            HStack(spacing: 6) {
                Image(systemName: "star")
                    .font(.system(size: layout.icon(12), weight: .medium))
                    .accessibilityHidden(true)
                Text("Write a review")
                    .font(.ui(layout.text(13), weight: .semibold))
            }
            .foregroundStyle(Color.walnut)
            .frame(maxWidth: .infinity, minHeight: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Write a review on the App Store")
    }
}
