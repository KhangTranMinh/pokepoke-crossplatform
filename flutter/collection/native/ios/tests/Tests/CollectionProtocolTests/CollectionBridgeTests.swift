import Foundation
import Testing

@testable import CollectionProtocol

private let testColors = CollectionColors(
    background: 1, surface: 2, inset: 3, text: 4, muted: 5, outline: 6,
    accent: 7, onAccent: 8, container: 9, onContainer: 10, gold: 11, error: 12)

private struct FakeApi: CollectionHostApi {
    let answer: @Sendable (String, String, String?) async throws -> CollectionHostResponse

    func send(method: String, path: String, body: String?) async throws -> CollectionHostResponse {
        try await answer(method, path, body)
    }
}

@MainActor
private final class Harness {
    var events: [String] = []
    var replies: [CollectionReply] = []
    lazy var bridge = CollectionBridge(
        hostApi: api, config: CollectionConfig(language: "vi", darkTheme: true, colors: testColors),
        onClose: { self.events.append("close") }, onScreenViewed: { self.events.append("viewed:\($0)") })
    private let api: FakeApi

    init(_ answer: @escaping @Sendable (String, String, String?) async throws -> CollectionHostResponse = { _, _, _ in
        CollectionHostResponse(status: 200, body: "{}")
    }) {
        api = FakeApi(answer: answer)
    }

    func call(_ method: String, _ arguments: Any? = nil) {
        bridge.handle(method: method, arguments: arguments) { self.replies.append($0) }
    }

    func send() { call("send", ["method": "GET", "path": "v1/me/rewards"]) }

    /// Đợi các Task của cầu nối chạy xong.
    func settle() async {
        for _ in 0..<20 { await Task.yield() }
    }
}

@MainActor
struct CollectionBridgeTests {
    @Test func readyAnswersWithTheConfig() {
        let harness = Harness()
        harness.call("ready")
        #expect(harness.replies == [.config(CollectionConfig(language: "vi", darkTheme: true, colors: testColors))])
    }

    @Test func everyColourRoleGoesToTheChannel() {
        let config = CollectionConfig(language: "vi", darkTheme: true, colors: testColors)
        #expect(
            config.flutterValue["colors"] as? [String: Int32] == [
                "background": 1, "surface": 2, "inset": 3, "text": 4, "muted": 5, "outline": 6,
                "accent": 7, "onAccent": 8, "container": 9, "onContainer": 10, "gold": 11, "error": 12,
            ])
    }

    @Test func sendPassesTheRequestAndReturnsTheResponse() async {
        let harness = Harness { method, path, body in
            CollectionHostResponse(status: 404, body: "\(method) \(path) \(body ?? "-")")
        }
        harness.send()
        await harness.settle()
        #expect(harness.replies == [.response(CollectionHostResponse(status: 404, body: "GET v1/me/rewards -"))])
    }

    @Test func networkErrorIsToldApartFromOtherErrors() async {
        let offline = Harness { _, _, _ in throw CollectionNetworkError() }
        offline.send()
        await offline.settle()
        #expect(offline.replies == [.failure(code: "network")])
        let broken = Harness { _, _, _ in throw CancellationError() }
        broken.send()
        await broken.settle()
        #expect(broken.replies == [.failure(code: "failure")])
    }

    @Test func closingCancelsTheRunningRequestWithoutAnswering() async {
        let (cancelled, continuation) = AsyncStream.makeStream(of: Bool.self)
        let harness = Harness { _, _, _ in
            do { try await Task.sleep(for: .seconds(60)) } catch {
                continuation.yield(true)
                throw error
            }
            return CollectionHostResponse(status: 200, body: nil)
        }
        harness.send()
        await harness.settle()
        harness.bridge.close()
        var iterator = cancelled.makeAsyncIterator()
        #expect(await iterator.next() == true)
        await harness.settle()
        harness.call("ready")
        #expect(harness.replies.isEmpty)
    }

    @Test func malformedCallsAreRefused() async {
        let harness = Harness()
        harness.call("send", ["path": 3])
        harness.call("send")
        harness.call("openTopup")
        harness.call("screenViewed", "nope")
        await harness.settle()
        #expect(harness.replies == [.failure(code: "failure"), .failure(code: "failure"), .notImplemented, .done])
        #expect(harness.events.isEmpty)
    }

    @Test func callbacksReachTheApp() {
        let harness = Harness()
        harness.call("screenViewed", ["screen": "collection"])
        harness.call("close")
        #expect(harness.events == ["viewed:collection", "close"])
    }
}
