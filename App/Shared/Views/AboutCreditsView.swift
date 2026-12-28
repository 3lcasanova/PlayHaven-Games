// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// About & Credits with TMDB and TheTVDB attribution.

import SwiftUI
import CasaPlayKit

struct AboutCreditsView: View {
    private var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "2.0.0"
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: Metrics.s(16)) {
                Text("PlayHaven · Version \(appVersion) · Designed by 𝐂𝓪sΔηⓞשα")
                    .font(.casa(13))
                    .foregroundStyle(Theme.textSecondary)
                    .focusableOnTV()

                MediaDisclaimerBanner()

                // MARK: TMDB Attribution
                VStack(alignment: .leading, spacing: Metrics.s(10)) {
                    HStack(spacing: Metrics.s(10)) {
                        RoundedRectangle(cornerRadius: 5, style: .continuous)
                            .fill(
                                LinearGradient(
                                    colors: [
                                        Color(red: 0.565, green: 0.808, blue: 0.631),
                                        Color(red: 0.004, green: 0.706, blue: 0.894)
                                    ],
                                    startPoint: .leading,
                                    endPoint: .trailing
                                )
                            )
                            .frame(width: Metrics.s(64), height: Metrics.s(18))

                        Text("TMDB")
                            .font(.casa(18, weight: .heavy))
                            .foregroundStyle(Theme.textPrimary)
                    }

                    Text("This product uses the TMDB API but is not endorsed or certified by TMDB.")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)
                }
                .padding(Metrics.s(16))
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
                .focusableOnTV()

                // MARK: TheTVDB Attribution
                VStack(alignment: .leading, spacing: Metrics.s(10)) {
                    Text("TheTVDB")
                        .font(.casa(16, weight: .heavy))
                        .foregroundStyle(.white)
                        .padding(.horizontal, Metrics.s(10))
                        .padding(.vertical, Metrics.s(4))
                        .background(Color(red: 0.102, green: 0.435, blue: 0.710), in: RoundedRectangle(cornerRadius: 6))

                    Text("Metadata provided by TheTVDB. Please consider adding missing information or subscribing.")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)

                    #if os(tvOS)
                    Text("https://thetvdb.com")
                        .font(.casa(13, weight: .semibold))
                        .foregroundStyle(Theme.accent)
                    #else
                    if let tvdbURL = URL(string: "https://thetvdb.com") {
                        Link("thetvdb.com", destination: tvdbURL)
                            .font(.casa(13, weight: .semibold))
                            .foregroundStyle(Theme.accent)
                    }
                    #endif
                }
                .padding(Metrics.s(16))
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
                .focusableOnTV()

                // MARK: OMDb
                VStack(alignment: .leading, spacing: Metrics.s(6)) {
                    Text("OMDb")
                        .font(.casa(15, weight: .bold))
                        .foregroundStyle(Theme.textPrimary)
                    Text("IMDb ratings are provided through the OMDb API.")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)
                }
                .padding(Metrics.s(16))
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
                .focusableOnTV()

                // MARK: Demo Content
                VStack(alignment: .leading, spacing: Metrics.s(6)) {
                    Text("Demo Content")
                        .font(.casa(15, weight: .bold))
                        .foregroundStyle(Theme.textPrimary)
                    Text("Built-in demo streams use openly licensed sample media for playback verification.")
                        .font(.casa(13))
                        .foregroundStyle(Theme.textSecondary)
                }
                .padding(Metrics.s(16))
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: Metrics.cornerRadius, style: .continuous))
                .focusableOnTV()
            }
            .padding(Metrics.screenPadding)
        }
        .screenBackground()
        .scrollingScreenTitle("About & Credits")
    }
}
