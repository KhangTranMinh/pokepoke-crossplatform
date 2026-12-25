# PokePoke cross-platform

Các trang dùng chung cho app Android và iOS, nhúng vào app native.

| Thư mục | Nội dung |
|---|---|
| `cmp/rewards/` | Kho quà, Compose Multiplatform (C01) |
| `flutter/collection/` | Bộ sưu tập thẻ, Flutter (F01) |
| `docs/` | [HostApi](docs/host-api.md) · [Task](docs/tasks.md) · [Quyết định](docs/decisions.md) |

## CMP (`cmp/`)

`rewards` là thư viện, `sample` là app Android mẫu chạy với `HostApi` giả. C01 mới có màn thử.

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
./gradlew :rewards:testAndroidHostTest :rewards:iosSimulatorArm64Test
./gradlew :rewards:publishAllPublicationsToDirRepository           # Android: build/maven
./gradlew :rewards:assemblePokePokeRewardsReleaseXCFramework       # iOS: rewards/build/XCFrameworks/release
./gradlew -PfromRepo :sample:assembleDebug                         # app mẫu lấy thư viện từ build/maven (publish trước)
```

### App Android lấy thư viện

Repo Maven dạng file, commit trong repo app (CI / CD của app build được, không cần `mavenLocal`):

1. Publish như trên, chép `cmp/build/maven/` vào `pokepoke-android/libs-repo/`.
2. `settings.gradle.kts`: `maven { url = uri("libs-repo"); content { includeGroup("com.khangtm.pokepoke") } }`.
3. `implementation("com.khangtm.pokepoke:rewards:0.1.0")`.
4. Nhúng: `RewardsPage(hostApi, config, callbacks)`. App tự ẩn trang khi `onClose()` và tự xử lý nút back.

Thư viện kéo theo `coil-network-okhttp` (OkHttp của app, bản mới hơn, được Gradle chọn).

### App iOS lấy thư viện

1. Build XCFramework như trên, chép `PokePokeRewards.xcframework` vào repo app (framework động, binary khoảng 31 MB), đặt **Embed & Sign**.
2. `Info.plist`: `CADisableMinimumFrameDurationOnPhone` = `true` (Compose bắt buộc).
3. Cài đặt `IosHostApi` và `HostCallbacks` ([host-api.md](docs/host-api.md)), mở `RewardsViewControllerKt.RewardsViewController(hostApi:config:callbacks:)` bằng `fullScreenCover` (bọc `UIViewControllerRepresentable`).

Mới có slice `arm64` cho simulator, chưa chạy được trên máy thật.
