// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Playback-only Streams tab with openly licensed demo streams and user-added stream URLs.

import SwiftUI
import CasaPlayKit

struct StreamsView: View {
    @Environment(AppState.self) private var app
    @Environment(MediaSourcesCenter.self) private var mediaSources

    private var columns: [GridItem] {
        #if os(tvOS)
        [GridItem(.adaptive(minimum: 420), spacing: Metrics.s(24))]
        #else
        [GridItem(.adaptive(minimum: 280), spacing: Metrics.s(14))]
        #endif
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: Metrics.s(18)) {
                    Text("Safe demo streams · Playback-only")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)

                    MediaDisclaimerBanner()

                    LazyVGrid(columns: columns, spacing: Metrics.s(16)) {
                        ForEach(DemoStreams.all) { demo in
                            StreamCard(
                                name: demo.name,
                                title: demo.title,
                                badge: demo.badge,
                                detail: demo.detail,
                                hueA: demo.hueA,
                                hueB: demo.hueB
                            ) {
                                play(title: demo.title, url: demo.url, hue: demo.hueA)
                            }
                        }

                        ForEach(Array(mediaSources.streams.enumerated()), id: \.element.id) { index, link in
                            StreamCard(
                                name: "Your Stream \(index + 1)",
                                title: link.displayHost,
                                badge: "Added",
                                detail: "Added in Media Sources · Playback-only",
                                hueA: 215,
                                hueB: 245
                            ) {
                                play(title: link.displayHost, url: link.url, hue: 215)
                            }
                        }
                    }

                    Button {
                        app.selectedSection = .mediaSources
                    } label: {
                        Label("Manage in Media Sources", systemImage: "server.rack")
                            .font(.casa(14, weight: .semibold))
                            .foregroundStyle(Theme.textPrimary)
                            .padding(.horizontal, Metrics.s(18))
                            .padding(.vertical, Metrics.s(11))
                            .background(Theme.surfaceStrong, in: Capsule())
                    }
                    .cardRowButtonStyle()
                }
                .padding(Metrics.screenPadding)
            }
            .screenBackground()
            .scrollingScreenTitle("Streams")
        }
    }

    private func play(title: String, url: URL, hue: Double) {
        let ext = url.pathExtension.lowercased()
        let container = MediaContainer(fileExtension: ext)
        let file = MediaFileInfo(container: container, videoCodec: .hevc)
        let item = MediaItem(
            id: UUID(),
            title: title,
            runtimeSeconds: 0,
            file: file,
            sourceName: "Streams",
            artHue: hue,
            streamURL: url
        )
        app.play(item)
    }
}

private struct StreamCard: View {
    let name: String
    let title: String
    let badge: String
    let detail: String
    let hueA: Double
    let hueB: Double
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 0) {
                ZStack(alignment: .bottomLeading) {
                    LinearGradient(
                        colors: [
                            Color(hue: hueA / 360, saturation: 0.55, brightness: 0.38),
                            Color(hue: hueB / 360, saturation: 0.55, brightness: 0.14)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                    .aspectRatio(16 / 9, contentMode: .fill)

                    VStack {
                        HStack {
                            Spacer()
                            Image(systemName: "play.fill")
                                .font(.casa(14, weight: .bold))
                                .foregroundStyle(Theme.onLight)
                                .frame(width: Metrics.s(36), height: Metrics.s(36))
                                .background(Color.white.opacity(0.92), in: Circle())
                        }
                        Spacer()
                    }
                    .padding(Metrics.s(12))

                    Text(name)
                        .font(.casa(16, weight: .bold))
                        .foregroundStyle(.white)
                        .shadow(color: .black.opacity(0.75), radius: 6, y: 2)
                        .padding(Metrics.s(12))
                }
                .clipped()

                VStack(alignment: .leading, spacing: Metrics.s(4)) {
                    HStack(spacing: Metrics.s(8)) {
                        Text(title)
                            .font(.casa(14, weight: .semibold))
                            .foregroundStyle(Theme.textPrimary)
                            .lineLimit(1)
                        Text(badge)
                            .font(.casa(10, weight: .bold))
                            .foregroundStyle(.green)
                            .padding(.horizontal, Metrics.s(6))
                            .padding(.vertical, 2)
                            .background(Color.green.opacity(0.16), in: RoundedRectangle(cornerRadius: 6))
                    }
                    Text(detail)
                        .font(.casa(12))
                        .foregroundStyle(Theme.textSecondary)
                        .lineLimit(1)
                }
                .padding(Metrics.s(12))
            }
            .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
            .clipShape(RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
        }
        .posterButtonStyle()
    }
}

struct MediaDisclaimerBanner: View {
    var body: some View {
        Text(MediaDisclaimer.text)
            .font(.casa(12))
            .foregroundStyle(Theme.textPrimary)
            .padding(Metrics.s(12))
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Theme.accent.opacity(0.12), in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous)
                    .strokeBorder(Theme.accent.opacity(0.35), lineWidth: 1)
            )
            .focusableOnTV()
    }
}
