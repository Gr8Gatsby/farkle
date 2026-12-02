import SwiftUI

/// Runtime-switchable design system. Every token is a hex string so it can be
/// persisted as plain data and shown in pickers; computed `Color`s keep call
/// sites readable. Defaults are exactly the pre-theme-support palette, so the
/// default look is unchanged.
struct FarkleTheme: Equatable, Codable {
    // Paper / ink
    var paper: String = "#f3ede0"
    var paper2: String = "#ebe3d2"
    var paperSurface: String = "#fbf7eb"
    var ink: String = "#2a2520"
    var ink2: String = "#5a4f42"
    var ink3: String = "#8a8071"

    // Walnut
    var walnut: String = "#5b3a1f"
    var walnutInk: String = "#f7efde"
    var walnutShadow: String = "#2c1808"

    // Felt
    var felt: String = "#2d5a47"
    var feltDeep: String = "#1f4332"

    // Accents
    var crimson: String = "#a8341a"
    var gold: String = "#b88a3e"
    var gold2: String = "#d4a85a"

    // Bone (dice)
    var bone: String = "#faf6ee"
    var bonePip: String = "#1a120a"

    /// Scale applied to corner radii (0.5 = sharp, 1.5 = very round).
    var cornerScale: Double = 1.0
    /// Scale applied to vertical/horizontal spacing.
    var spacingScale: Double = 1.0
    /// Scale applied to all font sizes.
    var fontScale: Double = 1.0

    static let `default` = FarkleTheme()

    var paperColor: Color { Color(hex: paper) }
    var paper2Color: Color { Color(hex: paper2) }
    var paperSurfaceColor: Color { Color(hex: paperSurface) }
    var inkColor: Color { Color(hex: ink) }
    var ink2Color: Color { Color(hex: ink2) }
    var ink3Color: Color { Color(hex: ink3) }
    var walnutColor: Color { Color(hex: walnut) }
    var walnutInkColor: Color { Color(hex: walnutInk) }
    var walnutShadowColor: Color { Color(hex: walnutShadow) }
    var feltColor: Color { Color(hex: felt) }
    var feltDeepColor: Color { Color(hex: feltDeep) }
    var crimsonColor: Color { Color(hex: crimson) }
    var goldColor: Color { Color(hex: gold) }
    var gold2Color: Color { Color(hex: gold2) }
    var boneColor: Color { Color(hex: bone) }
    var bonePipColor: Color { Color(hex: bonePip) }

    /// Presets shipped with the app. Each is a complete palette; scales stay 1.0.
    static let presets: [(name: String, theme: FarkleTheme)] = [
        ("Classic", .default),
        ("Midnight Felt", FarkleTheme(
            paper: "#1c1a17", paper2: "#26231f", paperSurface: "#2b2823",
            ink: "#f3ede0", ink2: "#c9c0b2", ink3: "#8a8071",
            walnut: "#b88a3e", walnutInk: "#2c1808", walnutShadow: "#000000",
            felt: "#2d5a47", feltDeep: "#1f4332",
            crimson: "#e0563a", gold: "#d4a85a", gold2: "#e0bd7a",
            bone: "#faf6ee", bonePip: "#1a120a")),
        ("Sunset", FarkleTheme(
            paper: "#f7ece0", paper2: "#efe0cf", paperSurface: "#fdf6ee",
            ink: "#33221a", ink2: "#5d4638", ink3: "#8a8071",
            walnut: "#a8341a", walnutInk: "#fdf0e2", walnutShadow: "#2c1808",
            felt: "#2d5a47", feltDeep: "#1f4332",
            crimson: "#a8341a", gold: "#c98a2e", gold2: "#e0b56a",
            bone: "#faf6ee", bonePip: "#1a120a")),
        ("Forest", FarkleTheme(
            paper: "#e8efe6", paper2: "#d8e2d5", paperSurface: "#f2f7ef",
            ink: "#1e2a22", ink2: "#3d4f44", ink3: "#6f7f72",
            walnut: "#2d5a47", walnutInk: "#eef5ee", walnutShadow: "#14261f",
            felt: "#2d5a47", feltDeep: "#1f4332",
            crimson: "#a8341a", gold: "#b88a3e", gold2: "#d4a85a",
            bone: "#faf6ee", bonePip: "#1a120a")),
    ]
}

extension Color {
    /// Hex string → Color, with a safe fallback.
    init(hex: String) {
        let h = hex.trimmingCharacters(in: .whitespacesAndNewlines).trimmingCharacters(in: CharacterSet(charactersIn: "#"))
        var r: UInt8 = 0, g: UInt8 = 0, b: UInt8 = 0
        if h.count == 6, let v = UInt32(h, radix: 16) {
            r = UInt8((v >> 16) & 0xFF)
            g = UInt8((v >> 8) & 0xFF)
            b = UInt8(v & 0xFF)
        } else if h.count == 3, let v = UInt32(h, radix: 16) {
            let rN = (v >> 8) & 0xF
            let gN = (v >> 4) & 0xF
            let bN = v & 0xF
            r = UInt8(rN * 0x11)
            g = UInt8(gN * 0x11)
            b = UInt8(bN * 0x11)
        }
        self.init(red: Double(r) / 255, green: Double(g) / 255, blue: Double(b) / 255)
    }
}

/// App-wide theme store. Reads/writes a single persisted `FarkleTheme`.
/// Views observe this via the environment, so the whole tree re-renders on change.
@Observable
final class ThemeStore {
    static let shared = ThemeStore()

    private static let key = "settings.theme"

    var theme: FarkleTheme {
        didSet { persist() }
    }

    private init() {
        if let data = UserDefaults.standard.data(forKey: Self.key),
           let decoded = try? JSONDecoder().decode(FarkleTheme.self, from: data) {
            theme = decoded
        } else {
            theme = .default
        }
    }

    private func persist() {
        if let data = try? JSONEncoder().encode(theme) {
            UserDefaults.standard.set(data, forKey: Self.key)
        }
    }

    func reset() { theme = .default }
}

extension EnvironmentValues {
    @Entry var farkleTheme: ThemeStore = .shared
}

// MARK: - Design-system token accessors
// These keep existing call sites (`Color.walnut`, `.font(.ui(15))`) working
// while making them theme-aware. They read from the shared store, so any view
// that observes `farkleTheme` re-renders with the new palette.

extension Color {
    static var paper: Color { ThemeStore.shared.theme.paperColor }
    static var paper2: Color { ThemeStore.shared.theme.paper2Color }
    static var paperSurface: Color { ThemeStore.shared.theme.paperSurfaceColor }
    static var ink: Color { ThemeStore.shared.theme.inkColor }
    static var ink2: Color { ThemeStore.shared.theme.ink2Color }
    static var ink3: Color { ThemeStore.shared.theme.ink3Color }

    static var walnut: Color { ThemeStore.shared.theme.walnutColor }
    static var walnutInk: Color { ThemeStore.shared.theme.walnutInkColor }
    static var walnutShadow: Color { ThemeStore.shared.theme.walnutShadowColor }

    static var felt: Color { ThemeStore.shared.theme.feltColor }
    static var feltDeep: Color { ThemeStore.shared.theme.feltDeepColor }

    static var crimson: Color { ThemeStore.shared.theme.crimsonColor }
    static var gold: Color { ThemeStore.shared.theme.goldColor }
    static var gold2: Color { ThemeStore.shared.theme.gold2Color }

    static var bone: Color { ThemeStore.shared.theme.boneColor }
    static var bonePip: Color { ThemeStore.shared.theme.bonePipColor }
}

enum AvatarPalette {
    static let pairs: [(bg: Color, fg: Color)] = [
        (Color(red: 0.659, green: 0.204, blue: 0.102), Color(red: 0.984, green: 0.898, blue: 0.867)),
        (Color(red: 0.176, green: 0.353, blue: 0.278), Color(red: 0.867, green: 0.910, blue: 0.886)),
        (Color(red: 0.357, green: 0.227, blue: 0.122), Color(red: 0.922, green: 0.851, blue: 0.753)),
        (Color(red: 0.722, green: 0.541, blue: 0.243), Color(red: 0.953, green: 0.902, blue: 0.788)),
        (Color(red: 0.290, green: 0.357, blue: 0.541), Color(red: 0.871, green: 0.886, blue: 0.933)),
        (Color(red: 0.431, green: 0.239, blue: 0.420), Color(red: 0.914, green: 0.867, blue: 0.906)),
        (Color(red: 0.227, green: 0.420, blue: 0.357), Color(red: 0.863, green: 0.918, blue: 0.894)),
        (Color(red: 0.545, green: 0.290, blue: 0.227), Color(red: 0.925, green: 0.851, blue: 0.824)),
    ]

    static func colors(for index: Int) -> (bg: Color, fg: Color) {
        pairs[((index % pairs.count) + pairs.count) % pairs.count]
    }
}
