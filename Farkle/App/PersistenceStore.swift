import Observation
import OSLog
import SwiftData

/// A failed disk store never becomes a playable, temporary game store.
@MainActor @Observable
final class PersistenceStore {
    private(set) var container: ModelContainer?
    private(set) var failedToOpen = false
    private let open: () throws -> ModelContainer

    init(open: @escaping () throws -> ModelContainer = Persistence.openContainer) {
        self.open = open
    }

    func load() {
        guard container == nil else { return }
        do {
            container = try open()
            failedToOpen = false
        } catch {
            failedToOpen = true
            Logger(subsystem: "com.kevin.farkle", category: "Persistence")
                .error("Unable to open saved games: \(error.localizedDescription)")
        }
    }
}
