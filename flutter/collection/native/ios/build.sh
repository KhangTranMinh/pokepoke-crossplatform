#!/bin/sh
# Tạo package iOS: build/ios-package/PokePokeCollection (docs: README.md).
# Máy thật lấy bản release (AOT); simulator chỉ chạy được bản debug (JIT) của Flutter.
set -eu

cd "$(dirname "$0")/../.."
FLUTTER=${FLUTTER:-flutter}
FRAMEWORKS=build/ios-framework
OUT=build/ios-package/PokePokeCollection

"$FLUTTER" --suppress-analytics build ios-framework --no-profile --no-plugins --no-codesign --output="$FRAMEWORKS"

rm -rf "$OUT" build/ios-thin
mkdir -p "$OUT/Frameworks"
cp native/ios/Package.swift "$OUT/"
cp -R native/ios/Sources "$OUT/"

for name in App Flutter; do
    # Simulator: chỉ giữ arm64 cho nhẹ.
    mkdir -p "build/ios-thin/$name"
    cp -R "$FRAMEWORKS/Debug/$name.xcframework/ios-arm64_x86_64-simulator/$name.framework" "build/ios-thin/$name/"
    lipo "build/ios-thin/$name/$name.framework/$name" -thin arm64 -output "build/ios-thin/$name/$name.framework/$name"
    rm -rf "build/ios-thin/$name/$name.framework/_CodeSignature"
    codesign --force --sign - "build/ios-thin/$name/$name.framework"
    # Không chép dSYMs (rất nặng).
    xcodebuild -create-xcframework \
        -framework "$PWD/$FRAMEWORKS/Release/$name.xcframework/ios-arm64/$name.framework" \
        -framework "$PWD/build/ios-thin/$name/$name.framework" \
        -output "$OUT/Frameworks/$name.xcframework" >/dev/null
done

du -sh "$OUT/Frameworks/"*
echo "$OUT"
