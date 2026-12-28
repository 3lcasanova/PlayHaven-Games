// CasaPlay · Designed by 𝐂𝓪sΔηⓞשα

import XCTest
@testable import CasaPlayKit

final class MediaSourceModelsTests: XCTestCase {
    func testValidatorAcceptsValidHTTPSURLs() throws {
        let url = try MediaLinkValidator.validate("  https://media.example.com/catalog  ")
        XCTAssertEqual(url.absoluteString, "https://media.example.com/catalog")
    }

    func testValidatorRejectsHTTPAndMalformedAddresses() {
        for bad in ["", "   ", "http://example.com/stream", "ftp://example.com/a", "https://localhost/a", "not-a-url"] {
            XCTAssertThrowsError(try MediaLinkValidator.validate(bad), bad) { error in
                XCTAssertEqual(error as? MediaLinkValidationError, .invalidHTTPSAddress)
            }
        }
    }

    func testDemoStreamsArePopulated() {
        XCTAssertEqual(DemoStreams.all.count, 4)
        for stream in DemoStreams.all {
            XCTAssertEqual(stream.url.scheme, "https")
        }
    }

    func testDisclaimerIsPresent() {
        XCTAssertTrue(MediaDisclaimer.text.contains("personal media player only"))
    }
}
