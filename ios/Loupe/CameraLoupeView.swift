import SwiftUI

/// Live camera magnifier with zoom presets, freeze-frame and torch controls.
struct CameraLoupeView: View {
    @StateObject private var camera = CameraController()
    private let zoomLevels: [CGFloat] = [1.5, 2.0, 3.0, 4.0]

    var body: some View {
        VStack(spacing: 12) {
            ZStack {
                CameraPreview(session: camera.session)
                if camera.isFrozen, let frozen = camera.frozenImage {
                    Image(uiImage: frozen)
                        .resizable()
                        .scaledToFill()
                }
                if camera.denied {
                    VStack(spacing: 8) {
                        Image(systemName: "camera.fill")
                            .font(.system(size: 40))
                        Text("Camera access is required.")
                            .font(.subheadline)
                    }
                    .foregroundStyle(.white)
                    .padding()
                    .background(Color.black.opacity(0.6))
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .padding(.horizontal)

            controls
        }
        .onAppear { camera.start() }
        .onDisappear { camera.stop() }
    }

    private var controls: some View {
        VStack(spacing: 10) {
            HStack(spacing: 8) {
                ForEach(zoomLevels, id: \.self) { level in
                    Button {
                        camera.setZoom(level)
                    } label: {
                        Text(level == floor(level) ? "\(Int(level))x" : String(format: "%.1fx", level))
                            .font(.subheadline.weight(.semibold))
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(camera.zoom == level ? Color.red.opacity(0.18) : Color(.secondarySystemBackground))
                            .foregroundStyle(camera.zoom == level ? .red : .primary)
                            .clipShape(Capsule())
                    }
                }
            }

            HStack(spacing: 12) {
                Button {
                    camera.toggleFreeze()
                } label: {
                    Label(camera.isFrozen ? "Unfreeze" : "Freeze", systemImage: camera.isFrozen ? "snowflake" : "pause.circle")
                        .font(.subheadline.weight(.medium))
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(Color(.secondarySystemBackground))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }

                Button {
                    camera.setTorch(!camera.torchOn)
                } label: {
                    Label(camera.torchOn ? "Torch On" : "Torch", systemImage: camera.torchOn ? "flashlight.on.fill" : "flashlight.off.fill")
                        .font(.subheadline.weight(.medium))
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(camera.torchOn ? Color.yellow.opacity(0.25) : Color(.secondarySystemBackground))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
            }
            .padding(.horizontal)
        }
        .padding(.bottom, 12)
    }
}
