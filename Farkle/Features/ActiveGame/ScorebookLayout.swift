import SwiftUI

struct ScorebookPlacement {
    var spacious = false
    var wide = false
    var sideTools = false
    var separated = false
}

struct ScorebookLayout<Board: View, Tray: View, Tools: View>: View {
    var boardColor: Color = .paper
    @ViewBuilder var board: (ScorebookPlacement) -> Board
    @ViewBuilder var tray: (_ spacious: Bool, _ separate: Bool) -> Tray
    @ViewBuilder var tools: () -> Tools
    @State private var isClosed = false

    var body: some View {
        GeometryReader { geometry in
            #if compiler(>=6.4)
            if #available(iOS 27.1, *) {
                contemporaryLayout(geometry)
                    .onHingeChange { _, context in
                        let closed = context.hinge?.status == .closed
                        if closed != isClosed { isClosed = closed }
                    }
            } else {
                stacked(geometry)
            }
            #else
            stacked(geometry)
            #endif
        }
    }

    #if compiler(>=6.4)
    @available(iOS 27.1, *)
    @ViewBuilder
    private func contemporaryLayout(_ geometry: GeometryProxy) -> some View {
        if geometry.reservedRegions(kind: .division, options: .includeInactive).contains(where: {
            let rect = $0.frame
            let size = geometry.size
            if rect.height > rect.width {
                return rect.midX > 0 && rect.midX < size.width
            }
            return rect.midY > 0 && rect.midY < size.height
        }) {
            ArrangementView {
                board(ScorebookPlacement(separated: true))
            } secondary: {
                tray(false, true)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                .background(Color.paperSurface)
            }
            .arrangementViewStyle(.split)
        } else if isClosed {
            VStack(spacing: 0) {
                NavigationStack {
                    board(ScorebookPlacement(sideTools: true))
                        .background(boardColor.ignoresSafeArea())
                        .toolbar { ToolbarItemGroup(placement: .primaryAction) { tools() } }
                        .navigationBarTitleDisplayMode(.inline)
                        .toolbarBackground(boardColor, for: .navigationBar)
                }
                // The bar belongs to the scorebook, not the keyboard. Its controls
                // overflow within that region, leaving the lower strip free to use.
                tray(false, false)
                    .ignoresSafeArea(.container, edges: .horizontal)
            }
            .background(boardColor)
        } else {
            stacked(geometry)
        }
    }
    #endif

    private func stacked(_ geometry: GeometryProxy) -> some View {
        let placement = ScorebookPlacement(spacious: geometry.size.width >= 740, wide: geometry.size.width >= 1000)
        return VStack(spacing: 0) {
            board(placement)
            tray(placement.spacious, false)
        }
    }
}
