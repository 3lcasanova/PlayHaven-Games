// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Shared types for stream sources: the user's own media servers (Plex, Jellyfin).

import Foundation

/// Primary providers are always waited for; backups never hold up primary results.
public enum ProviderRole: String, Codable, CaseIterable, Sendable {
    case primary, backup

    public var label: String { self == .primary ? "Primary" : "Backup" }
}

/// Where server addresses and tokens are kept. Keychain in the app.
public protocol SecretStore: Sendable {
    func set(_ value: String, for key: String) throws
    func get(_ key: String) -> String?
    func remove(_ key: String)
}

public final class MemorySecretStore: SecretStore, @unchecked Sendable {
    private let lock = NSLock()
    private var values: [String: String] = [:]
    public init() {}
    public func set(_ value: String, for key: String) throws { lock.withLock { values[key] = value } }
    public func get(_ key: String) -> String? { lock.withLock { values[key] } }
    public func remove(_ key: String) { lock.withLock { _ = values.removeValue(forKey: key) } }
}

public enum SourceError: Error, Equatable, LocalizedError {
    case invalidURL
    case insecureURL
    case tooLarge
    case requestFailed(Int)
    case notFound
    case timedOut

    public var errorDescription: String? {
        switch self {
        case .invalidURL: return "That address isn't a valid URL."
        case .insecureURL: return "Use an HTTPS address. Plain HTTP is only allowed for devices on your home network."
        case .tooLarge: return "The response was too large."
        case .requestFailed(let code): return "The server answered with error \(code)."
        case .notFound: return "Nothing found."
        case .timedOut: return "No answer in time."
        }
    }
}
