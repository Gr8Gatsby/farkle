import SwiftUI
import SwiftData

struct StorageGateView: View {
    @State private var storage = PersistenceStore()

    var body: some View {
        Group {
            if let container = storage.container {
                RootView().modelContainer(container)
            } else if storage.failedToOpen {
                StorageRecoveryView(onRetry: storage.load)
            } else {
                ProgressView("Opening saved games…")
            }
        }
        .task { storage.load() }
    }
}

struct StorageRecoveryView: View {
    var onRetry: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Image(systemName: "externaldrive.badge.exclamationmark")
                        .font(.system(size: 40)).foregroundStyle(Color.walnut)
                        .accessibilityHidden(true)
                    Text("Saved games couldn’t open")
                        .font(.display(32)).foregroundStyle(Color.ink)
                    Text("Your saved games haven’t been reset. Try again to open them.")
                        .font(.ui(17)).foregroundStyle(Color.ink2)
                }
                .frame(maxWidth: 480, alignment: .leading)
                .padding(24).frame(maxWidth: .infinity)
            }
            VStack(alignment: .leading, spacing: 8) {
                Button("Try again", action: onRetry)
                    .buttonStyle(WalnutButtonStyle(size: .regular, fullWidth: true))
                Link("Get help", destination: URL(string: "https://github.com/Gr8Gatsby/farkle/issues")!)
                    .font(.ui(17, weight: .semibold)).frame(minHeight: 44)
                    .foregroundStyle(Color.walnut)
            }
            .frame(maxWidth: 480)
            .padding(24).frame(maxWidth: .infinity)
        }
        .background(PaperBackground())
    }
}
