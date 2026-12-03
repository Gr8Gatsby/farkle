import SwiftUI
import PhotosUI

/// Lets a joiner attach a photo to their chosen player slot. Uses
/// SwiftUI's PhotosPicker so no permission prompt is required.
struct PlayerPhotoPickerSheet: View {
    @InterfaceLayout private var layout

    let player: PlayerSnapshot
    var currentPhotoData: Data?
    var onSave: (Data?) -> Void
    var onCancel: () -> Void

    @State private var selection: PhotosPickerItem?
    @State private var preview: Data?
    @State private var loading = false
    @State private var error: String?
    @State private var showContactPicker = false

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                ScrollView {
                    VStack(spacing: 24) {
                        VStack(spacing: 6) {
                            Text("YOUR PHOTO")
                                .font(.ui(layout.text(11), weight: .bold))
                                .tracking(2)
                                .foregroundStyle(Color.gold)
                            (
                                Text("Show up as ").font(.display(layout.text(28)))
                                    .foregroundStyle(Color.ink) +
                                Text("yourself").font(.display(layout.text(28), italic: true))
                                    .foregroundStyle(Color.walnut)
                            )
                            .multilineTextAlignment(.center)
                        }
                        .padding(.top, 8)

                        AvatarView(name: player.name,
                                   colorIndex: player.avatarIndex,
                                   size: 160,
                                   active: true,
                                   photoData: preview ?? currentPhotoData)
                            .padding(.top, 4)

                        Text(player.name)
                            .font(.display(layout.text(22), italic: true))
                            .foregroundStyle(Color.ink)

                        if let error {
                            Text(error)
                                .font(.ui(layout.text(12), weight: .semibold))
                                .foregroundStyle(Color.crimson)
                                .padding(.horizontal, 24)
                                .multilineTextAlignment(.center)
                        }

                        VStack(spacing: 10) {
                            Button {
                                showContactPicker = true
                            } label: {
                                HStack(spacing: 10) {
                                    Image(systemName: "person.crop.circle")
                                        .font(.system(size: layout.icon(15), weight: .semibold))
                                    Text("Pick from Contacts")
                                        .font(.ui(layout.text(14), weight: .semibold))
                                }
                                .foregroundStyle(Color.walnut)
                                .frame(maxWidth: .infinity)
                                .frame(height: layout.value(50, 56))
                                .background(Color.paperSurface)
                                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                                        .stroke(Color.walnut.opacity(0.25), lineWidth: 1)
                                )
                            }
                            .buttonStyle(.plain)

                            PhotosPicker(selection: $selection, matching: .images, photoLibrary: .shared()) {
                                HStack(spacing: 10) {
                                    Image(systemName: "photo.fill")
                                        .font(.system(size: layout.icon(14), weight: .semibold))
                                    Text(preview == nil && currentPhotoData == nil
                                         ? "Pick a photo"
                                         : "Choose a different photo")
                                        .font(.ui(layout.text(14), weight: .semibold))
                                }
                                .foregroundStyle(Color.walnutInk)
                                .frame(maxWidth: .infinity)
                                .frame(height: layout.value(50, 56))
                                .background(Color.walnut)
                                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                                .shadow(color: Color.walnutShadow, radius: 0, x: 0, y: 3)
                            }
                        }
                        .padding(.horizontal, 16)

                        if currentPhotoData != nil || preview != nil {
                            Button(role: .destructive) {
                                preview = nil
                                onSave(nil)
                            } label: {
                                Text("Remove photo")
                                    .font(.ui(layout.text(13), weight: .semibold))
                                    .foregroundStyle(Color.crimson)
                                    .frame(minHeight: 44)
                            }
                        }

                        if loading {
                            ProgressView().controlSize(.regular)
                        }
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 24)
                }
                .scrollIndicators(.hidden)

                HStack(spacing: 10) {
                    Button {
                        onSave(nil)
                    } label: {
                        Text("Skip")
                            .font(.ui(layout.text(14), weight: .semibold))
                            .foregroundStyle(Color.ink2)
                            .frame(maxWidth: .infinity)
                            .frame(height: layout.value(50, 56))
                            .contentShape(Rectangle())
                            .overlay(
                                RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .stroke(Color.walnut.opacity(0.25), lineWidth: 1.5)
                            )
                    }
                    .buttonStyle(.plain)

                    Button {
                        if let data = preview { onSave(data) } else { onSave(currentPhotoData) }
                    } label: { Text("Use this photo") }
                    .buttonStyle(WalnutButtonStyle(size: .regular, fullWidth: true))
                    .disabled(preview == nil && currentPhotoData == nil)
                    .opacity((preview == nil && currentPhotoData == nil) ? 0.4 : 1)
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 20)
            }
            .background(PaperBackground())
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Cancel") { onCancel() }
                        .font(.ui(layout.text(14), weight: .semibold))
                        .foregroundStyle(Color.ink2)
                }
                ToolbarItem(placement: .principal) {
                    Text("PHOTO")
                        .font(.ui(layout.text(11), weight: .semibold))
                        .tracking(1.4)
                        .foregroundStyle(Color.ink3)
                }
            }
            .toolbarBackground(.hidden, for: .navigationBar)
            .navigationBarTitleDisplayMode(.inline)
        }
        .onChange(of: selection) { _, newItem in
            guard let newItem else { return }
            Task { await load(item: newItem) }
        }
        .sheet(isPresented: $showContactPicker) {
            ContactPhotoPicker(
                onPick: { data in
                    showContactPicker = false
                    if let data {
                        preview = data
                        error = nil
                    } else {
                        error = "That contact has no photo. Pick from Photos instead."
                    }
                },
                onCancel: { showContactPicker = false }
            )
        }
    }

    @MainActor
    private func load(item: PhotosPickerItem) async {
        loading = true
        defer { loading = false }
        do {
            guard let raw = try await item.loadTransferable(type: Data.self),
                  let image = UIImage(data: raw) else {
                error = "Couldn't read that photo."
                return
            }
            guard let compressed = PhotoBytes.compressedAvatar(from: image) else {
                error = "Couldn't fit that photo. Try another."
                return
            }
            preview = compressed
            error = nil
        } catch {
            self.error = "Couldn't load that photo."
        }
    }
}
