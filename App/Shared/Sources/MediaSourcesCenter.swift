// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Persists user-entered Catalog URLs and Stream URLs on this device.

import Foundation
import Observation
import CasaPlayKit

@MainActor
@Observable
final class MediaSourcesCenter {
    static let shared = MediaSourcesCenter()

    private struct Snapshot: Codable {
        var catalogs: [UserMediaLink]
        var streams: [UserMediaLink]
    }

    private static let filename = "media-sources.json"

    private(set) var catalogs: [UserMediaLink] = []
    private(set) var streams: [UserMediaLink] = []

    private init() {
        load()
    }

    func addCatalog(urlString: String) throws {
        let url = try MediaLinkValidator.validate(urlString)
        guard !catalogs.contains(where: { $0.url.absoluteString.caseInsensitiveCompare(url.absoluteString) == .orderedSame }) else {
            throw MediaLinkValidationError.duplicate
        }
        catalogs.append(UserMediaLink(kind: .catalog, url: url))
        save()
    }

    func addStream(urlString: String) throws {
        let url = try MediaLinkValidator.validate(urlString)
        guard !streams.contains(where: { $0.url.absoluteString.caseInsensitiveCompare(url.absoluteString) == .orderedSame }) else {
            throw MediaLinkValidationError.duplicate
        }
        streams.append(UserMediaLink(kind: .stream, url: url))
        save()
    }

    func removeCatalog(_ id: UUID) {
        catalogs.removeAll { $0.id == id }
        save()
    }

    func removeStream(_ id: UUID) {
        streams.removeAll { $0.id == id }
        save()
    }

    private func load() {
        guard let snap = CasaPlayStorage.load(Snapshot.self, from: Self.filename) else { return }
        catalogs = snap.catalogs
        streams = snap.streams
    }

    private func save() {
        CasaPlayStorage.save(Snapshot(catalogs: catalogs, streams: streams), to: Self.filename)
    }
}
