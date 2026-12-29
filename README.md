# PokePoke cross-platform

Các trang dùng chung cho app Android và iOS, nhúng vào app native.

| Thư mục | Nội dung |
|---|---|
| `cmp/rewards/` | Kho quà, Compose Multiplatform (C01) |
| `flutter/collection/` | Bộ sưu tập thẻ, Flutter (F01) |
| `docs/` | [HostApi](docs/host-api.md) · [Giao diện](docs/design.md) · [Task](docs/tasks.md) · [Quyết định](docs/decisions.md) |

## CMP (`cmp/`)

`rewards` là thư viện (kho quà, giỏ và đổi quà, api.md §18.1–§18.3), `sample` là app Android mẫu chạy với `HostApi` giả: chọn ngôn ngữ, sáng / tối, bộ màu (mặc định / Fire), mức giảm giá, mở thẳng giỏ, và kiểu trả lời của backend (bình thường, trống, mất mạng, lỗi, giỏ đầy, món đã gỡ, đã sở hữu; khi đổi quà: hết hàng, không còn đổi được, đã sở hữu, đổi giá, thiếu credit, mất response).

Giao diện theo [docs/design.md](docs/design.md). Trong `rewards/src/commonMain/.../rewards/`: `theme/` (màu, chữ, hình), `icon/`, `component/`, `screen/` (một file một màn), `platform/`.

| | Version |
|---|---|
| Kotlin | 2.4.21 |
| Compose Multiplatform | 1.13.0 (= Jetpack Compose 1.13.0, material3 1.5.0, đúng Compose BOM 2026.11.01) |
| AGP / Gradle | 9.5.2 / 9.6.0 |
| JDK | 21 |
| compileSdk / minSdk | 37.1 / 30 |
| Coil / Ktor (ảnh trên iOS) | 3.6.3 / 3.6.3 |

```sh
cd cmp
export JAVA_HOME=$(/usr/libexec/java_home -v 21) ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew :sample:assembleDebug                                    # app mẫu
./gradlew :rewards:testAndroidHostTest :rewards:iosSimulatorArm64Test   # -PiosTestDevice="iPhone 17" để chọn simulator
./gradlew :rewards:publishAllPublicationsToDirRepository           # Android: build/maven
./gradlew :rewards:assemblePokePokeRewardsReleaseXCFramework       # iOS: rewards/build/XCFrameworks/release
./gradlew -PfromRepo :sample:assembleDebug                         # app mẫu lấy thư viện từ build/maven (publish trước)
```

### App Android lấy thư viện

Repo Maven dạng file, commit trong repo app (CI / CD của app build được, không cần `mavenLocal`):

1. Publish như trên, chép `cmp/build/maven/` vào `pokepoke-android/libs-repo/`.
2. `settings.gradle.kts`: `maven { url = uri("libs-repo"); content { includeGroup("com.khangtm.pokepoke") } }`.
3. `implementation("com.khangtm.pokepoke:rewards:0.6.0")`.
4. Nhúng: `RewardsPage(hostApi, config, callbacks)`. App tự ẩn trang khi `onClose()`; back ở kho do app xử lý, ở giỏ trang tự về kho. Đổi quà: xem [host-api.md](docs/host-api.md).

Thư viện kéo theo `coil-network-okhttp` (OkHttp của app, bản mới hơn, được Gradle chọn).

### App iOS lấy thư viện

1. Build XCFramework như trên, chép `PokePokeRewards.xcframework` vào repo app (framework động, binary khoảng 34 MB), đặt **Embed & Sign**.
2. `Info.plist`: `CADisableMinimumFrameDurationOnPhone` = `true` (Compose bắt buộc).
3. Cài đặt `IosHostApi` và `HostCallbacks` ([host-api.md](docs/host-api.md)), mở `RewardsViewControllerKt.RewardsViewController(hostApi:config:callbacks:)` (bọc `UIViewControllerRepresentable`) bằng cách đẩy vào stack điều hướng và ẩn thanh của hệ thống (`.toolbar(.hidden, for: .navigationBar)`), không dùng `fullScreenCover`: trang tự vẽ nút quay lại, và màn khác (nạp credit) đè lên được.

Mới có slice `arm64` cho simulator, chưa chạy được trên máy thật.

## Flutter (`flutter/collection/`)

Bộ sưu tập thẻ (api.md §18.4), một Flutter module để nhúng. Hợp đồng và kênh: [host-api.md](docs/host-api.md), mục "Trang Flutter".

| Đường dẫn | Nội dung |
|---|---|
| `lib/`, `test/` | Trang (Dart), giao diện theo [docs/design.md](docs/design.md): `lib/src/` chia `theme/`, `icon/`, `component/`, `screen/` như bản CMP |
| `host/` | Lớp bọc Kotlin (`CollectionPage`), là một Flutter plugin chỉ có Android |
| `native/ios/` | Lớp bọc Swift, `Package.swift` của thứ app iOS nhận, `build.sh`, test |

Flutter **3.50.4** stable, JDK 21. Không có package ngoài SDK (chỉ `flutter_lints` cho phân tích); `pubspec.lock` được commit. `.android/`, `.ios/`, `build/` là file sinh ra, không commit.

```sh
cd flutter/collection
export JAVA_HOME=$(/usr/libexec/java_home -v 21) ANDROID_HOME=$HOME/Library/Android/sdk
flutter pub get                       # sinh .android/, .ios/
flutter analyze
flutter test
(cd native/ios/tests && swift test)   # kênh phía Swift, chạy trên Mac
(cd .android && ./gradlew :collection_host:testDebugUnitTest)   # kênh phía Kotlin
flutter build aar --no-debug --no-profile --build-number 0.4.0   # Android: build/host/outputs/repo
native/ios/build.sh                   # iOS: build/ios-package/PokePokeCollection (FLUTTER=<đường dẫn> nếu flutter không ở PATH)
```

Đổi version: `pubspec.yaml`, `host/pubspec.yaml`, `host/android/build.gradle.kts`, `--build-number` ở trên. Tag `flutter-vX.Y.Z` do user tạo.

### App Android lấy thư viện

1. Build AAR như trên. Từ `build/host/outputs/repo/com/khangtm/pokepoke/` chép `.aar`, `.module`, `.pom` của `collection/flutter_release/0.4.0/` và `collection_host/collection_host_release/0.4.0/` vào đúng đường dẫn đó dưới `pokepoke-android/libs-repo/` (commit, như thư viện CMP).
2. `settings.gradle.kts`: bộ lọc của `libs-repo` thành `includeGroupByRegex("com\\.khangtm\\.pokepoke(\\..+)?")`; thêm repo engine của Flutter:
   `maven { url = uri("https://storage.googleapis.com/download.flutter.io"); content { includeGroup("io.flutter") } }`.
3. `implementation("com.khangtm.pokepoke.collection:flutter_release:0.4.0")` (dùng cho cả build debug của app).
4. AAR có ba ABI; APK universal phình theo cả ba. Giới hạn `ndk.abiFilters` hoặc chia APK theo ABI.
5. Nhúng:

```kotlin
// import androidx.compose.runtime.retain.{retain, RetainObserver}
// retain: giữ qua xoay máy, hủy khi rời hẳn màn.
class Holder(val page: CollectionPage) : RetainObserver {
    override fun onRetired() = page.close()
    override fun onUnused() = page.close()
    override fun onRetained() = Unit
    override fun onEnteredComposition() = Unit
    override fun onExitedComposition() = Unit
}

val context = LocalContext.current.applicationContext
val page = retain { Holder(CollectionPage(context, hostApi, config, callbacks)) }.page
SideEffect { page.config = config; page.callbacks = callbacks }
val canGoBack by page.canGoBack.collectAsState()
BackHandler(enabled = canGoBack) { page.back() }
AndroidView(factory = page::createView, modifier = Modifier.fillMaxSize())
```

`CollectionHostApi` chỉ cho `GET v1/me/rewards`; mất mạng ném `CollectionNetworkException`. `callbacks.onClose()` → đóng màn.

### App iOS lấy thư viện

1. `native/ios/build.sh`, chép cả thư mục `build/ios-package/PokePokeCollection/` vào `pokepoke-ios/Packages/` và commit (khoảng 90 MB, không file nào quá 50 MB).
2. `PokePokeKit/Package.swift`: `.package(path: "../PokePokeCollection")`, thêm target cầu nối phụ thuộc product `PokePokeCollection`.
3. Cài đặt `CollectionHostApi` trên `HTTPClient` (chỉ `GET v1/me/rewards`, mất mạng ném `CollectionNetworkError`), đẩy vào stack điều hướng và ẩn thanh của hệ thống (không dùng `fullScreenCover`, trang tự vẽ nút quay lại):

```swift
CollectionPage(hostApi: api, config: config, onClose: { dismiss() }, onScreenViewed: { log($0) })
    .ignoresSafeArea()   // trang tự chừa safe area
    .toolbar(.hidden, for: .navigationBar)
```

Simulator chạy bản **debug (JIT)** của Flutter (Flutter không AOT cho simulator), máy thật chạy bản release; mới có slice `arm64` cho simulator. Không cần CocoaPods, không cần sửa `Info.plist`.

### So với CMP (đo ở F01, 2026-12-25, Flutter 3.50.4, thư viện CMP 0.3.0)

Dung lượng tăng thêm so với app mẫu không có trang nào (MB = 10⁶ byte):

| | CMP | Flutter |
|---|---|---|
| Android APK release (R8), chỉ arm64 | +0,80 | +14,74 |
| Android tải về (`apkanalyzer apk download-size`) | +0,41 | +6,85 |
| Android APK đủ ba ABI | +0,80 | +42,13 |
| iOS app release cho máy thật (chưa ký) | +34,02 | +13,75 |
| iOS nén zip | +10,91 | +5,96 |

- Android: app nền đã có Compose, Coil + OkHttp, coroutines như app chính, nên CMP gần như chỉ thêm code của trang. Flutter thêm engine (`libflutter.so` 11,3 MB) và `libapp.so` 3,0 MB.
- iOS: app nền là SwiftUI trống. CMP kèm cả runtime Compose và Skia; lúc archive Xcode strip được, binary còn khoảng 26,8 MB thay vì 34,0 MB.

Thời gian mở lần đầu trong tiến trình mới, trung vị, tính từ lúc app mở trang:

| | CMP | Flutter |
|---|---|---|
| Android: trang gọi `send` | 18 ms | 61 ms (tạo engine 39 ms, trên main thread) |
| Android: khung hình đầu | 48 ms (35–57) | 71 ms (53–92) |
| Android: khung hình đầu, lần mở ngay sau khi cài | 41 ms | 151 ms |
| iOS **simulator**: trang gọi `send` | 54 ms (release) | 155 ms (**debug JIT**) |
| iOS simulator: khung hình đầu | không đo | 265 ms (debug JIT) |

Cách đo: app mẫu nhỏ (không commit) với `HostApi` giả trả 6 thẻ ngay. Android: giả lập Pixel 6a, API 37, arm64 trên Mac, build release, `compile -m speed-profile`, `force-stop` trước mỗi lần, 10 lần; khung hình đầu lấy từ `onFlutterUiDisplayed` (Flutter) và callback khung thứ hai của Compose (CMP), hai mốc không giống hệt nhau. iOS: simulator iPhone 17, 6 lần; hai số **không so được** vì Flutter chỉ chạy debug trên simulator. Chưa đo trên máy thật.

Công nối: Android dùng CMP là gọi thẳng một composable; Flutter cần kênh (124 dòng Dart) và lớp bọc (khoảng 240 dòng Kotlin, 270 dòng Swift), app chính viết khoảng 15 dòng. Ở iOS, `async` của Swift hủy được sẵn, không cần cầu nối callback như `IosHostApi`.

