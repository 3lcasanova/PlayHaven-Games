// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Media Sources: Personal Media Servers (Plex, Jellyfin), Add Catalog URL, and Add Stream URL.

import SwiftUI
import CasaPlayKit

struct MediaSourcesView: View {
    @Environment(ServerCenter.self) private var serverCenter
    @Environment(MediaSourcesCenter.self) private var mediaSources

    @State private var showAddServer = false
    @State private var catalogInput = ""
    @State private var catalogMessage: String?
    @State private var catalogIsError = false
    @State private var streamInput = ""
    @State private var streamMessage: String?
    @State private var streamIsError = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: Metrics.s(22)) {
                    Text("Your own servers, catalogs and streams")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)

                    MediaDisclaimerBanner()

                    // MARK: Personal Media Servers
                    VStack(alignment: .leading, spacing: Metrics.s(10)) {
                        sectionHeader("Personal Media Servers")

                        ForEach(serverCenter.servers) { server in
                            ServerRow(server: server)
                        }

                        Button {
                            showAddServer = true
                        } label: {
                            HStack(spacing: Metrics.s(12)) {
                                Image(systemName: "plus.circle.fill")
                                    .font(.casa(20))
                                    .foregroundStyle(Theme.accent)
                                    .frame(width: Metrics.s(36), height: Metrics.s(36))
                                    .background(Theme.surfaceStrong, in: RoundedRectangle(cornerRadius: 8))
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Add Server")
                                        .font(.casa(14, weight: .semibold))
                                        .foregroundStyle(Theme.accent)
                                    Text("Connect your Plex or Jellyfin server")
                                        .font(.casa(12))
                                        .foregroundStyle(Theme.textSecondary)
                                }
                                Spacer(minLength: 0)
                            }
                            .padding(Metrics.s(14))
                            .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius))
                        }
                        .cardRowButtonStyle()
                    }

                    // MARK: Add Catalog URL
                    VStack(alignment: .leading, spacing: Metrics.s(10)) {
                        sectionHeader("Catalogs")

                        urlEntryCard(
                            label: "Add Catalog URL",
                            placeholder: "https://example.com/my-catalog",
                            text: $catalogInput,
                            message: catalogMessage,
                            isError: catalogIsError,
                            onAdd: addCatalog
                        )

                        ForEach(Array(mediaSources.catalogs.enumerated()), id: \.element.id) { index, link in
                            savedLinkRow(
                                symbol: "books.vertical",
                                title: "Catalog \(index + 1)",
                                detail: link.url.absoluteString
                            ) {
                                mediaSources.removeCatalog(link.id)
                            }
                        }
                    }

                    // MARK: Add Stream URL
                    VStack(alignment: .leading, spacing: Metrics.s(10)) {
                        sectionHeader("Streams")

                        urlEntryCard(
                            label: "Add Stream URL",
                            placeholder: "https://example.com/my-stream",
                            text: $streamInput,
                            message: streamMessage,
                            isError: streamIsError,
                            onAdd: addStream
                        )

                        if mediaSources.streams.isEmpty {
                            HStack(spacing: Metrics.s(12)) {
                                Image(systemName: "waveform")
                                    .font(.casa(18))
                                    .foregroundStyle(Theme.accent)
                                    .frame(width: Metrics.s(36), height: Metrics.s(36))
                                    .background(Theme.surfaceStrong, in: RoundedRectangle(cornerRadius: 8))
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Built-in demo streams are active")
                                        .font(.casa(14, weight: .semibold))
                                        .foregroundStyle(Theme.textPrimary)
                                    Text("Add your own https:// stream URL above to play it in Streams.")
                                        .font(.casa(12))
                                        .foregroundStyle(Theme.textSecondary)
                                }
                                Spacer(minLength: 0)
                            }
                            .padding(Metrics.s(14))
                            .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius))
                            .focusableOnTV()
                        } else {
                            ForEach(Array(mediaSources.streams.enumerated()), id: \.element.id) { index, link in
                                savedLinkRow(
                                    symbol: "waveform",
                                    title: "Your Stream \(index + 1)",
                                    detail: link.url.absoluteString
                                ) {
                                    mediaSources.removeStream(link.id)
                                }
                            }
                        }
                    }

                    Text("Only addresses you enter yourself are added. Nothing is pre-installed, and sources are playback-only.")
                        .font(.casa(12))
                        .foregroundStyle(Theme.textSecondary)
                        .focusableOnTV()
                }
                .padding(Metrics.screenPadding)
            }
            .screenBackground()
            .scrollingScreenTitle("Media Sources")
            #if !os(tvOS)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    Button { showAddServer = true } label: {
                        Image(systemName: "plus")
                    }
                    .accessibilityLabel("Add Server")
                }
            }
            #endif
        }
        .sheet(isPresented: $showAddServer) {
            AddServerSheet()
        }
    }

    private func sectionHeader(_ title: String) -> some View {
        Text(title.uppercased())
            .font(.casa(11, weight: .bold))
            .tracking(1.1)
            .foregroundStyle(Theme.textSecondary)
    }

    private func urlEntryCard(
        label: String,
        placeholder: String,
        text: Binding<String>,
        message: String?,
        isError: Bool,
        onAdd: @escaping () -> Void
    ) -> some View {
        VStack(alignment: .leading, spacing: Metrics.s(10)) {
            Text(label)
                .font(.casa(13, weight: .semibold))
                .foregroundStyle(Theme.textPrimary)

            HStack(spacing: Metrics.s(10)) {
                TextField(placeholder, text: text)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    #if !os(tvOS)
                    .keyboardType(.URL)
                    .padding(.horizontal, Metrics.s(12))
                    .padding(.vertical, Metrics.s(10))
                    .background(Color.black.opacity(0.4), in: RoundedRectangle(cornerRadius: 10))
                    .overlay(
                        RoundedRectangle(cornerRadius: 10)
                            .strokeBorder(Color.white.opacity(0.12), lineWidth: 1)
                    )
                    #endif

                Button(action: onAdd) {
                    Text("+ Add")
                        .font(.casa(13, weight: .bold))
                        .foregroundStyle(Theme.onAccent)
                        .padding(.horizontal, Metrics.s(16))
                        .padding(.vertical, Metrics.s(10))
                        .background(Theme.accent, in: RoundedRectangle(cornerRadius: 10))
                }
                .buttonStyle(.plain)
            }

            if let message {
                Text(message)
                    .font(.casa(12))
                    .foregroundStyle(isError ? .red : .green)
            }
        }
        .padding(Metrics.s(14))
        .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius))
    }

    private func savedLinkRow(
        symbol: String,
        title: String,
        detail: String,
        onDelete: @escaping () -> Void
    ) -> some View {
        HStack(spacing: Metrics.s(12)) {
            Image(systemName: symbol)
                .font(.casa(18))
                .foregroundStyle(Theme.accent)
                .frame(width: Metrics.s(36), height: Metrics.s(36))
                .background(Theme.surfaceStrong, in: RoundedRectangle(cornerRadius: 8))

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.casa(14, weight: .semibold))
                    .foregroundStyle(Theme.textPrimary)
                Text(detail)
                    .font(.casa(12))
                    .foregroundStyle(Theme.textSecondary)
                    .lineLimit(1)
            }

            Spacer(minLength: 0)

            Button(role: .destructive, action: onDelete) {
                Image(systemName: "trash")
                    .font(.casa(14))
                    .foregroundStyle(.red.opacity(0.85))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Remove \(title)")
        }
        .padding(Metrics.s(14))
        .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius))
    }

    private func addCatalog() {
        do {
            try mediaSources.addCatalog(urlString: catalogInput)
            catalogInput = ""
            catalogIsError = false
            catalogMessage = "Catalog URL added."
        } catch {
            catalogIsError = true
            catalogMessage = error.localizedDescription
        }
    }

    private func addStream() {
        do {
            try mediaSources.addStream(urlString: streamInput)
            streamInput = ""
            streamIsError = false
            streamMessage = "Stream URL added. Open Streams to play it."
        } catch {
            streamIsError = true
            streamMessage = error.localizedDescription
        }
    }
}
