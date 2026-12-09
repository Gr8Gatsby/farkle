import SwiftUI
import SwiftData

@main
struct FarkleApp: App {
    init() {
        DefaultsMigrator.runIfNeeded()
    }

    var body: some Scene {
        WindowGroup {
            StorageGateView()
                .environment(\.farkleTheme, ThemeStore.shared)
                .preferredColorScheme(.light)
        }
    }
}
