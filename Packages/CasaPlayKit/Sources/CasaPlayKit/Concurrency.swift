// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα
//
// Small concurrency helper shared by the stream source lookup and the stream checks.

import Foundation

/// Runs `body`, failing with `SourceError.timedOut` after `seconds`. Cancels the body when it times out.
public func withTimeout<T: Sendable>(_ seconds: TimeInterval, _ body: @escaping @Sendable () async throws -> T) async throws -> T {
    try await withThrowingTaskGroup(of: T.self) { group in
        group.addTask { try await body() }
        group.addTask {
            try await Task.sleep(nanoseconds: UInt64(max(seconds, 0.001) * 1_000_000_000))
            throw SourceError.timedOut
        }
        defer { group.cancelAll() }
        guard let first = try await group.next() else { throw SourceError.timedOut }
        return first
    }
}
