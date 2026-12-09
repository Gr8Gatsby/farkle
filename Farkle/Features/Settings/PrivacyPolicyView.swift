import SwiftUI

struct PrivacyPolicyView: View {
    @InterfaceLayout private var layout
    @Environment(\.dismiss) private var dismiss
    static let onlineURL = URL(string: "https://github.com/Gr8Gatsby/farkle/blob/main/PRIVACY.md")!

    /// One canonical policy is bundled so it also works without a network connection.
    static var document: String? {
        guard let url = Bundle.main.url(forResource: "PRIVACY", withExtension: "md") else { return nil }
        return try? String(contentsOf: url, encoding: .utf8)
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let document = Self.document {
                        ForEach(Array(document.components(separatedBy: "\n\n").enumerated()), id: \.offset) { _, block in
                            policyBlock(block)
                        }
                    } else {
                        Text("The bundled policy couldn’t open. Read the policy online below.")
                            .font(.ui(layout.text(15))).foregroundStyle(Color.ink2)
                    }
                    Link("Read the policy online", destination: Self.onlineURL)
                        .font(.ui(layout.text(15), weight: .semibold))
                        .foregroundStyle(Color.walnut).frame(minHeight: 44)
                }
                .frame(maxWidth: 640, alignment: .leading)
                .padding(24).frame(maxWidth: .infinity)
            }
            .background(PaperBackground())
            .navigationTitle("Privacy Policy")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
    }

    @ViewBuilder
    private func policyBlock(_ block: String) -> some View {
        if block.hasPrefix("# ") {
            Text(String(block.dropFirst(2)))
                .font(.display(layout.text(28))).foregroundStyle(Color.ink)
                .accessibilityAddTraits(.isHeader)
        } else if block.hasPrefix("## ") {
            Text(String(block.dropFirst(3)))
                .font(.ui(layout.text(18), weight: .semibold)).foregroundStyle(Color.ink)
                .accessibilityAddTraits(.isHeader)
        } else {
            Text(.init(block.replacingOccurrences(of: "\n", with: " ")))
                .font(.ui(layout.text(15))).foregroundStyle(Color.ink2)
                .tint(Color.walnut)
        }
    }
}
