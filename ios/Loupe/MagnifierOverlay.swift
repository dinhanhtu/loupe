import SwiftUI

/// Image with a movable, borderless pill lens that minimises to a circle in the corner.
struct MagnifierOverlay: View {
    let image: UIImage
    let zoom: CGFloat

    /// Magnified point in view coordinates; nil until the first drag.
    @State private var focus: CGPoint?
    @State private var minimised = false
    @GestureState private var dragOrigin: CGPoint?

    private let pillHeight: CGFloat = 124
    private let bubbleSize: CGFloat = 56

    var body: some View {
        GeometryReader { geo in
            let container = geo.size
            let pill = CGSize(width: container.width * 0.9, height: pillHeight)
            let frame = fittedRect(in: container)
            let point = clampFocus(focus ?? CGPoint(x: frame.midX, y: frame.midY), in: frame, pill: pill)

            ZStack {
                Image(uiImage: image)
                    .resizable()
                    .scaledToFit()
                    .frame(width: container.width, height: container.height)

                if minimised {
                    bubble
                } else {
                    lens(size: pill, focus: point, frame: frame)
                        .gesture(drag(from: point, in: frame, pill: pill))
                        // The pill stays on screen while the focus travels on to the image edges.
                        .position(
                            x: clamp(point.x, pill.width / 2, container.width - pill.width / 2),
                            y: clamp(point.y, pill.height / 2, container.height - pill.height / 2)
                        )
                }
            }
        }
    }

    private func lens(size: CGSize, focus: CGPoint, frame: CGRect) -> some View {
        Color(.systemBackground)
            .overlay {
                Image(uiImage: image)
                    .resizable()
                    .frame(width: frame.width, height: frame.height)
                    .scaleEffect(zoom)
                    .offset(x: (frame.midX - focus.x) * zoom, y: (frame.midY - focus.y) * zoom)
                    .allowsHitTesting(false)
            }
            .frame(width: size.width, height: size.height)
            .clipShape(Capsule())
            .contentShape(Capsule())
            .shadow(color: .black.opacity(0.3), radius: 10, y: 4)
            .overlay(alignment: .trailing) { minimiseButton }
    }

    private var minimiseButton: some View {
        Button {
            minimised = true
        } label: {
            Image(systemName: "minus")
                .font(.headline)
                .foregroundStyle(.white)
                .frame(width: 44, height: 44)
                .background(Color.black.opacity(0.5), in: Circle())
        }
        .padding(.trailing, 12)
        .accessibilityLabel("Minimise lens")
    }

    private var bubble: some View {
        Button {
            minimised = false
        } label: {
            Image(systemName: "magnifyingglass")
                .font(.title2)
                .foregroundStyle(.white)
                .frame(width: bubbleSize, height: bubbleSize)
                .background(Color.black.opacity(0.6), in: Circle())
        }
        .shadow(color: .black.opacity(0.3), radius: 8, y: 4)
        .padding(12)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
        .accessibilityLabel("Show lens")
    }

    private func drag(from point: CGPoint, in frame: CGRect, pill: CGSize) -> some Gesture {
        // Global space: the pill moves under the finger, so local coordinates would jitter.
        DragGesture(coordinateSpace: .global)
            .updating($dragOrigin) { _, origin, _ in
                if origin == nil { origin = point }
            }
            .onChanged { value in
                let start = dragOrigin ?? point
                let moved = CGPoint(x: start.x + value.translation.width, y: start.y + value.translation.height)
                focus = clampFocus(moved, in: frame, pill: pill)
            }
    }

    /// Stops horizontally where the lens would show past the image, so both edges stay reachable.
    private func clampFocus(_ point: CGPoint, in frame: CGRect, pill: CGSize) -> CGPoint {
        let halfCrop = min(pill.width / zoom, frame.width) / 2
        return CGPoint(
            x: clamp(point.x, frame.minX + halfCrop, frame.maxX - halfCrop),
            y: clamp(point.y, frame.minY, frame.maxY)
        )
    }

    private func clamp(_ value: CGFloat, _ low: CGFloat, _ high: CGFloat) -> CGFloat {
        min(max(value, low), high)
    }

    private func fittedRect(in target: CGSize) -> CGRect {
        let source = image.size
        guard source.width > 0, source.height > 0, target.width > 0, target.height > 0 else {
            return .zero
        }
        let scale = min(target.width / source.width, target.height / source.height)
        let size = CGSize(width: source.width * scale, height: source.height * scale)
        return CGRect(
            x: (target.width - size.width) / 2,
            y: (target.height - size.height) / 2,
            width: size.width,
            height: size.height
        )
    }
}
