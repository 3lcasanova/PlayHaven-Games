// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Trailers on YouTube. TMDB (see TMDBClient) names a trailer by its YouTube video ID. This file holds the
// checked form of such an ID and reads one out of a YouTube web address.
//
// Nothing is downloaded or run from these answers. A video ID is only accepted when it looks like one
// (11 letters, digits, "-" or "_"), because it ends up inside a web address.

import Foundation
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif

public struct Trailer: Hashable, Identifiable, Sendable {
    public var id: String { youTubeID }
    public let youTubeID: String
    public let name: String

    public init?(youTubeID: String, name: String = "Trailer") {
        guard YouTubeLink.isValidID(youTubeID) else { return nil }
        self.youTubeID = youTubeID
        self.name = name
    }
}

// MARK: - YouTube IDs and links

public enum YouTubeLink {
    public static func isValidID(_ text: String) -> Bool {
        text.count == 11 && text.unicodeScalars.allSatisfy { scalar in
            (scalar.value < 128 && CharacterSet.alphanumerics.contains(scalar)) || scalar == "-" || scalar == "_"
        }
    }

    /// The video ID in a YouTube web address (watch?v=…, youtu.be/…, /embed/…, /shorts/…), or nil for anything else.
    public static func videoID(from url: URL) -> String? {
        guard let scheme = url.scheme?.lowercased(), scheme == "https" || scheme == "http",
              var host = url.host?.lowercased() else { return nil }
        for prefix in ["www.", "m.", "music."] where host.hasPrefix(prefix) {
            host.removeFirst(prefix.count)
        }
        let parts = url.path.split(separator: "/").map(String.init)
        var candidate: String?
        switch host {
        case "youtu.be":
            candidate = parts.first
        case "youtube.com", "youtube-nocookie.com":
            if parts.first == "watch" {
                candidate = URLComponents(url: url, resolvingAgainstBaseURL: false)?
                    .queryItems?.first { $0.name == "v" }?.value
            } else if parts.count >= 2, ["embed", "shorts", "v", "live"].contains(parts[0]) {
                candidate = parts[1]
            }
        default:
            return nil
        }
        guard let id = candidate, isValidID(id) else { return nil }
        return id
    }
}
