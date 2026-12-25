// swift-tools-version: 6.0
import PackageDescription

let package = Package(
    name: "CollectionProtocol",
    platforms: [.macOS(.v14)],
    targets: [
        .target(name: "CollectionProtocol"),
        .testTarget(name: "CollectionProtocolTests", dependencies: ["CollectionProtocol"]),
    ]
)
