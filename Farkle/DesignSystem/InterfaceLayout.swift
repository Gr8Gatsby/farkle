import SwiftUI

/// Keeps tablet type and controls readable while compact windows retain phone sizing.
@propertyWrapper
struct InterfaceLayout: DynamicProperty {
    @Environment(\.horizontalSizeClass) private var sizeClass

    var wrappedValue: InterfaceMetrics { InterfaceMetrics(isTablet: sizeClass == .regular) }
}

struct InterfaceMetrics {
    let isTablet: Bool

    func value(_ compact: CGFloat, _ tablet: CGFloat) -> CGFloat { isTablet ? tablet : compact }

    /// Tablet hierarchy: secondary 16–18, body 20–22, section/title 28+.
    func text(_ compact: CGFloat) -> CGFloat {
        guard isTablet else { return compact }
        switch compact {
        case ...11: return 16
        case ...13: return 18
        case ...16: return 20
        case ...19: return 22
        case ...24: return 28
        case ...30: return 36
        default: return compact + 8
        }
    }

    func icon(_ compact: CGFloat) -> CGFloat { value(compact, max(22, compact)) }
    var controlHeight: CGFloat { value(48, 56) }
}
