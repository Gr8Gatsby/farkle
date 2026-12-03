import SwiftUI

struct WalnutButtonStyle: ButtonStyle {
    @InterfaceLayout private var layout
    var size: Size = .regular
    var fullWidth: Bool = false

    enum Size { case regular, large, compact }

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.ui(fontSize, weight: .semibold))
            .foregroundStyle(Color.walnutInk)
            .padding(.horizontal, paddingH)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .frame(height: height)
            .background(
                ZStack {
                    Color.walnut
                    LinearGradient(
                        colors: [Color.white.opacity(0.06), .clear, Color.black.opacity(0.06)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                }
            )
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(Color.black.opacity(0.18), lineWidth: 0.5)
            )
            .shadow(color: Color.walnutShadow.opacity(0.9), radius: 0, x: 0, y: configuration.isPressed ? 0 : 3)
            .shadow(color: Color.black.opacity(0.18), radius: 8, x: 0, y: 4)
            .offset(y: configuration.isPressed ? 2 : 0)
            .animation(.spring(response: 0.15, dampingFraction: 0.7), value: configuration.isPressed)
    }

    private var height: CGFloat {
        switch size { case .large: return layout.value(56, 64); case .regular: return layout.value(48, 56); case .compact: return layout.value(40, 48) }
    }
    private var paddingH: CGFloat {
        switch size { case .large: return 28; case .regular: return 22; case .compact: return 16 }
    }
    private var cornerRadius: CGFloat {
        let base: CGFloat
        switch size { case .large: base = 14; case .regular: base = 12; case .compact: base = 10 }
        return base * ThemeStore.shared.theme.cornerScale
    }
    private var fontSize: CGFloat {
        switch size { case .large: return layout.value(17, 22); case .regular: return layout.value(15, 20); case .compact: return layout.value(13, 18) }
    }
}

struct ChipButtonStyle: ButtonStyle {
    @InterfaceLayout private var layout
    var accent: Bool = false
    var size: CGFloat = 48
    var fontSize: CGFloat = 16
    var fullWidth: Bool = false

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.mono(layout.value(fontSize, max(20, fontSize)), weight: .semibold))
            .foregroundStyle(accent ? Color.walnutInk : Color.ink)
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .padding(.horizontal, fullWidth ? 6 : 14)
            .frame(minWidth: fullWidth ? nil : 64, maxWidth: fullWidth ? .infinity : nil)
            .frame(height: layout.value(size, max(56, size)))
            .background(
                Group {
                    if accent { Color.walnut } else { Color.paperSurface }
                }
            )
            .clipShape(RoundedRectangle(cornerRadius: 11 * ThemeStore.shared.theme.cornerScale, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 11 * ThemeStore.shared.theme.cornerScale, style: .continuous)
                    .stroke(accent ? Color.clear : Color.walnut.opacity(0.20), lineWidth: 1)
            )
            .shadow(color: accent ? Color.walnutShadow : Color.black.opacity(0.04), radius: 0, x: 0, y: accent ? 2 : 1)
            .scaleEffect(configuration.isPressed ? 0.96 : 1)
            .animation(.spring(response: 0.15, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

struct PaperCard<Content: View>: View {
    var padding: CGFloat = 16
    @ViewBuilder var content: Content

    var body: some View {
        content
            .padding(padding)
            .background(Color.paperSurface)
            .clipShape(RoundedRectangle(cornerRadius: 16 * ThemeStore.shared.theme.cornerScale, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16 * ThemeStore.shared.theme.cornerScale, style: .continuous)
                    .stroke(Color.walnut.opacity(0.10), lineWidth: 0.5)
            )
            .shadow(color: Color.ink.opacity(0.08), radius: 18, x: 0, y: 6)
            .shadow(color: Color.ink.opacity(0.06), radius: 2, x: 0, y: 1)
    }
}
