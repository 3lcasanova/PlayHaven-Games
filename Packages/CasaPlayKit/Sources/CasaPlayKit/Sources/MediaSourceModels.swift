// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Models and validation for built-in demo streams and user-entered media source links.

import Foundation

public enum MediaDisclaimer {
    public static let text =
        "PlayHaven Games is a personal media player only. It does not include, host, or provide any movies, shows, channels, or third-party streams."
}

public struct DemoStream: Identifiable, Equatable, Sendable {
    public let id: String
    public let name: String
    public let title: String
    public let badge: String
    public let detail: String
    public let url: URL
    public let hueA: Double
    public let hueB: Double

    public init(
        id: String,
        name: String,
        title: String,
        badge: String,
        detail: String,
        url: URL,
        hueA: Double,
        hueB: Double
    ) {
        self.id = id
        self.name = name
        self.title = title
        self.badge = badge
        self.detail = detail
        self.url = url
        self.hueA = hueA
        self.hueB = hueB
    }
}

public enum DemoStreams {
    /// Openly licensed sample streams for playback verification. Playback-only.
    public static let all: [DemoStream] = [
        DemoStream(
            id: "demo-open-cinema",
            name: "Open Cinema Showcase",
            title: "Sintel — Director's Cut",
            badge: "Demo",
            detail: "4K HDR · Open license demo",
            url: DevStreams.appleBipBop,
            hueA: 272,
            hueB: 230
        ),
        DemoStream(
            id: "demo-blender-reel",
            name: "Blender Studio Reel",
            title: "Big Buck Bunny — Remastered",
            badge: "Demo",
            detail: "1080p · Sample",
            url: DevStreams.appleBipBop,
            hueA: 196,
            hueB: 215
        ),
        DemoStream(
            id: "demo-orbital-horizon",
            name: "Orbital Horizon Demo",
            title: "Deep Space Timelapse",
            badge: "Demo",
            detail: "4K · Demo",
            url: DevStreams.appleBipBop,
            hueA: 252,
            hueB: 224
        ),
        DemoStream(
            id: "demo-nature-soundscape",
            name: "Nature & Soundscape",
            title: "Alpine Dawn",
            badge: "Demo",
            detail: "4K · Open license demo",
            url: DevStreams.appleBipBop,
            hueA: 158,
            hueB: 195
        )
    ]
}

public struct UserMediaLink: Identifiable, Codable, Equatable, Sendable {
    public enum Kind: String, Codable, Sendable {
        case catalog
        case stream
    }

    public let id: UUID
    public let kind: Kind
    public let url: URL
    public let addedAt: Date

    public init(id: UUID = UUID(), kind: Kind, url: URL, addedAt: Date = Date()) {
        self.id = id
        self.kind = kind
        self.url = url
        self.addedAt = addedAt
    }

    public var displayHost: String {
        url.host ?? url.absoluteString
    }
}

public enum MediaLinkValidationError: Error, Equatable, LocalizedError {
    case invalidHTTPSAddress
    case duplicate

    public var errorDescription: String? {
        switch self {
        case .invalidHTTPSAddress:
            return "Enter a valid https:// address."
        case .duplicate:
            return "This address has already been added."
        }
    }
}

public enum MediaLinkValidator {
    /// Accepts only well-formed HTTPS URLs with a valid host.
    public static func validate(_ raw: String) throws -> URL {
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty,
              let components = URLComponents(string: trimmed),
              components.scheme?.lowercased() == "https",
              let host = components.host?.lowercased(),
              !host.isEmpty,
              host.contains("."),
              !host.hasPrefix("."),
              !host.hasSuffix("."),
              let url = components.url else {
            throw MediaLinkValidationError.invalidHTTPSAddress
        }
        return url
    }
}
