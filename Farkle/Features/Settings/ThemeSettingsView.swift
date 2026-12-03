import SwiftUI

/// Theme picker + token controls. Live-updates via the shared ThemeStore.
struct ThemeSettingsView: View {
    @InterfaceLayout private var layout

    @Environment(\.farkleTheme) private var store

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            presetRow
            Divider().overlay(Color.walnut.opacity(0.10))
            colorRow("Walnut", keyPath: \.walnut)
            colorRow("Felt", keyPath: \.felt)
            colorRow("Crimson", keyPath: \.crimson)
            colorRow("Gold", keyPath: \.gold)
            Divider().overlay(Color.walnut.opacity(0.10))
            scaleRow("Corners", keyPath: \.cornerScale, range: 0.5...1.5, step: 0.1, format: "%.1f×")
            scaleRow("Spacing", keyPath: \.spacingScale, range: 0.75...1.5, step: 0.1, format: "%.1f×")
            scaleRow("Font size", keyPath: \.fontScale, range: 0.8...1.3, step: 0.05, format: "%.2f×")
            resetButton
        }
    }

    // MARK: - Presets

    private var presetRow: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Presets")
                .font(.ui(layout.text(11), weight: .semibold))
                .tracking(1.4)
                .foregroundStyle(Color.ink3)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(Array(FarkleTheme.presets.enumerated()), id: \.offset) { _, preset in
                        Button {
                            store.theme = preset.theme
                        } label: {
                            HStack(spacing: 6) {
                                Circle()
                                    .fill(Color(hex: preset.theme.walnut))
                                    .frame(width: 14, height: 14)
                                Text(preset.name)
                                    .font(.ui(layout.text(12), weight: .semibold))
                            }
                            .foregroundStyle(isActive(preset.theme) ? Color.walnutInk : Color.ink)
                            .padding(.horizontal, 12)
                            .padding(.vertical, layout.value(8, 12))
                            .background(isActive(preset.theme) ? Color.walnut : Color.paperSurface)
                            .clipShape(RoundedRectangle(cornerRadius: 10 * store.theme.cornerScale, style: .continuous))
                            .overlay(
                                RoundedRectangle(cornerRadius: 10 * store.theme.cornerScale, style: .continuous)
                                    .stroke(Color.walnut.opacity(0.20), lineWidth: 1)
                            )
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private func isActive(_ preset: FarkleTheme) -> Bool {
        let t = store.theme
        return t.paper == preset.paper && t.walnut == preset.walnut && t.felt == preset.felt && t.crimson == preset.crimson && t.gold == preset.gold
    }

    // MARK: - Color rows

    private func colorRow(_ label: String, keyPath: WritableKeyPath<FarkleTheme, String>) -> some View {
        HStack(spacing: 12) {
            Text(label)
                .font(.ui(layout.text(14)))
                .foregroundStyle(Color.ink)
                .frame(width: layout.value(96, 130), alignment: .leading)
            ColorPicker("", selection: Binding(
                get: { Color(hex: store.theme[keyPath: keyPath]) },
                set: { store.theme[keyPath: keyPath] = hexString(from: $0) }
            ))
            .labelsHidden()
            .frame(width: 44, height: 44)
            Text(store.theme[keyPath: keyPath].uppercased())
                .font(.mono(layout.text(12)))
                .foregroundStyle(Color.ink3)
            Spacer()
        }
    }

    private func hexString(from color: Color) -> String {
        let uiColor = UIColor(color)
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        uiColor.getRed(&r, green: &g, blue: &b, alpha: &a)
        return String(format: "#%02x%02x%02x", Int(round(r * 255)), Int(round(g * 255)), Int(round(b * 255)))
    }

    // MARK: - Scale rows

    private func scaleRow(_ label: String, keyPath: WritableKeyPath<FarkleTheme, Double>, range: ClosedRange<Double>, step: Double, format: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(label)
                    .font(.ui(layout.text(14)))
                    .foregroundStyle(Color.ink)
                Spacer()
                Text(String(format: format, store.theme[keyPath: keyPath]))
                    .font(.mono(layout.text(13)))
                    .foregroundStyle(Color.ink3)
            }
            Slider(
                value: Binding(
                    get: { store.theme[keyPath: keyPath] },
                    set: { store.theme[keyPath: keyPath] = $0 }
                ),
                in: range,
                step: step
            )
            .tint(Color.felt)
        }
    }

    // MARK: - Reset

    private var resetButton: some View {
        Button {
            store.reset()
        } label: {
            Text("Reset theme")
                .font(.ui(layout.text(13), weight: .semibold))
                .foregroundStyle(Color.crimson)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
                .background(Color.crimson.opacity(0.08))
                .clipShape(RoundedRectangle(cornerRadius: 10 * store.theme.cornerScale, style: .continuous))
        }
        .buttonStyle(.plain)
    }
}
