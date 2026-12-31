import SwiftUI
import PhotosUI

struct ContentView: View {
    enum Mode: String, CaseIterable {
        case photos = "Photos"
        case camera = "Camera"
    }

    @State private var mode: Mode = .photos
    @State private var selectedItem: PhotosPickerItem?
    @State private var loadedImage: UIImage?
    @State private var zoom: CGFloat = 2.0

    private let zoomLevels: [CGFloat] = [1.5, 2.0, 3.0, 4.0]

    var body: some View {
        NavigationStack {
            VStack(spacing: 12) {
                Picker("Mode", selection: $mode) {
                    ForEach(Mode.allCases, id: \.self) { mode in
                        Text(mode.rawValue).tag(mode)
                    }
                }
                .pickerStyle(.segmented)
                .padding(.horizontal)

                switch mode {
                case .photos:
                    photosView
                case .camera:
                    CameraLoupeView()
                }
            }
            .navigationTitle("Loupe")
            .navigationBarTitleDisplayMode(.inline)
            .onChange(of: selectedItem) { newItem in
                Task {
                    if let data = try? await newItem?.loadTransferable(type: Data.self),
                       let img = UIImage(data: data) {
                        loadedImage = img
                    }
                }
            }
        }
    }

    private var photosView: some View {
        VStack(spacing: 16) {
            if let uiImage = loadedImage {
                // Full width so the pill spans 90% of the screen; a new image resets the lens.
                MagnifierOverlay(image: uiImage, zoom: zoom)
                    .id(uiImage)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                VStack(spacing: 12) {
                    Image(systemName: "magnifyingglass.circle")
                        .font(.system(size: 56))
                        .foregroundStyle(.secondary)
                    Text("Pick a screenshot or photo to magnify")
                        .font(.headline)
                    Text("For system-wide zoom over other iOS apps, enable Settings → Accessibility → Zoom → Zoom Region: Window Zoom.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 32)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }

            // Bottom controls
            VStack(spacing: 10) {
                HStack(spacing: 8) {
                    ForEach(zoomLevels, id: \.self) { level in
                        Button {
                            zoom = level
                        } label: {
                            Text(level == floor(level) ? "\(Int(level))x" : String(format: "%.1fx", level))
                                .font(.subheadline.weight(.semibold))
                                .padding(.horizontal, 14)
                                .padding(.vertical, 8)
                                .background(zoom == level ? Color.red.opacity(0.18) : Color(.secondarySystemBackground))
                                .foregroundStyle(zoom == level ? .red : .primary)
                                .clipShape(Capsule())
                        }
                    }
                }

                PhotosPicker(selection: $selectedItem, matching: .images) {
                    Label(loadedImage == nil ? "Choose Screenshot / Photo" : "Change Image", systemImage: "photo")
                        .font(.subheadline.weight(.medium))
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(Color.accentColor)
                        .foregroundStyle(.white)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .padding(.horizontal)
            }
            .padding(.bottom, 12)
        }
    }
}
