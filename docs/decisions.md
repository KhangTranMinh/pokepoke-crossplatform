# Quyết định

| Ngày | Task | Quyết định | Lý do |
|---|---|---|---|
| 2026-12-25 | – | Repo GitHub `KhangTranMinh/pokepoke-crossplatform`, public | User tạo |
| 2026-12-25 | – | App chính gọi API thay cho trang nhúng (`HostApi`) | Token không ra khỏi app chính |
| 2026-12-25 | C01 | Compose Multiplatform 1.13.0 với Kotlin 2.4.21; AGP 9.5.2, Gradle 9.6.0, Coil 3.6.3 như app Android | 1.13.0 ứng với Jetpack Compose 1.13.0 / material3 1.5.0 của Compose BOM 2026.11.01. Coil 3.7.0 đòi Kotlin stdlib 2.5.0 |
| 2026-12-25 | C01 | Gradle root ở `cmp/`, module `rewards` và `sample` | Flutter nằm riêng, repo gốc không cần Gradle |
| 2026-12-25 | C01 | iOS dùng cầu nối `IosHostApi` (callback + `cancel()`), thư viện đổi thành `HostApi` | `suspend` xuất sang Swift không hủy được, không đáp ứng "đóng trang thì hủy request" |
| 2026-12-25 | C01 | Android nhận repo Maven dạng file commit trong app; iOS nhận XCFramework chép vào app | Giữ được dependency bắc cầu, build được trên CI / CD, không cần registry hay token |
| 2026-12-25 | C01 | XCFramework là framework động, chỉ `iosSimulatorArm64` | Binary release khoảng 31 MB, commit được vào repo app. Máy thật làm sau |
| 2026-12-25 | C01 | Chữ để trong code (`TrialStrings`), chọn theo `HostConfig.language`; không dùng Compose resources | Ngôn ngữ do app chính quyết định, không theo máy; màn thử ít chữ |
| 2026-12-25 | C01 | Màn thử chưa dùng `themeId`; ảnh là sprite PokeAPI theo số dòng | `themeId` làm ở C02; cần 200 ảnh khác nhau để thử cuộn |
| 2026-12-25 | – | User chốt: giữ CMP, nhưng C01 trông kém so với SwiftUI. Làm lại giao diện trung tính giữa hai nền tảng ở task riêng (C10, sau F01); đợt này không trau chuốt | Ưu tiên chạy được luồng đổi quà |
| 2026-12-25 | C02 | Màu, hình, chữ, khoảng cách, nút gom ở `RewardsTheme.kt`, thành phần tự viết trên `foundation`: không ripple, không top bar Material. `material3` chỉ còn dùng `PullToRefreshBox` (indicator tự vẽ) | Đổi giao diện ở một chỗ; tự viết kéo-để-làm-mới thì không đáng |
| 2026-12-25 | C02 | State và request giữ bằng `retain` của Compose runtime (`runtime-retain` 1.13.0), không dùng ViewModel | Android giữ qua xoay máy / đổi ngôn ngữ và vẫn hủy khi trang bị gỡ hẳn, app chính không phải làm gì. ViewModel sẽ sống theo Activity ở app không dùng Navigation, đóng trang không hủy |
| 2026-12-25 | C02 | Màn đang xem lưu bằng `rememberSaveable`; app chính đè màn khác lên trang rồi quay lại thì dữ liệu tải lại | `retain` không giữ khi trang rời composition |
| 2026-12-25 | C02 | Mọi request xếp hàng chạy lần lượt (một `Mutex`), response trả về đúng thứ tự gửi | Response cũ không đè được response mới, không cần đánh số phiên bản. Đổi lại: request chậm làm request sau đợi |
| 2026-12-25 | C02 | Tải lại khi vào màn, khi app quay lại foreground, khi kéo; lỗi 404 / `reward_owned` cũng tải lại | idea-rewards.md |
| 2026-12-25 | C02 | Nút đổi quà hiện nhưng tắt, kèm dòng "sắp có" | C03 làm checkout; để user thấy tổng và vị trí nút |
| 2026-12-25 | C02 | Món trong kho đã ở trong giỏ có nút "Bỏ ra"; món hết hàng vẫn thêm được và có nhãn chữ "Hết hàng" | api.md §18.2 |
| 2026-12-25 | C02 | Đọc JSON bằng `JsonElement` của kotlinx-serialization-json 1.13.0 (như app Android), không plugin; món thiếu `id` / `price` bị bỏ | Dễ dãi với field lạ, độ hiếm lạ |
| 2026-12-25 | C02 | `lifecycle-runtime-compose` 2.11.1 (như app Android) cho sự kiện resume; `activity-compose` 1.13.0 (Android) để bắt back ở giỏ | Version app đã pin |
| 2026-12-25 | C02 | Số trên nút giỏ: số món của giỏ đã tải, chưa tải thì đếm `inCart` trong kho. Tiền và số dư chỉ lấy từ server | Món đã tắt chỉ có trong giỏ nên số có thể tăng sau khi mở giỏ |
| 2026-12-25 | C02 | Bỏ màn thử C01. Lối vào thử của hai app giờ mở thẳng kho quà, API public không đổi; thư viện 0.2.0 | Không còn gì cần màn thử |
| 2026-12-25 | C02 | Đo: AAR 35 830 → 155 897 byte; binary iOS 32,9 → 34,0 MB. Dependency mới: `runtime-retain`, `lifecycle-runtime-compose`, `kotlinx-serialization-json`, `activity-compose`. Test iOS nhận `-PiosTestDevice` | So với bản C01 đang commit trong hai app |
| 2026-12-25 | C03 | Bước xác nhận / đang gửi / chưa rõ / nhận thẻ thay chỗ giỏ trong cùng màn `cart`, không thêm route hay dialog; không báo `onScreenViewed` | Contract `HostCallbacks` chỉ có `rewards` / `cart` |
| 2026-12-25 | C03 | `checkoutId` bằng `kotlin.uuid.Uuid.random()`; đơn đang gửi / chưa rõ nằm trong store (`retain`) và được lưu thêm bằng `rememberSaveable` | Tiến trình Android bị hủy giữa chừng vẫn gửi lại đúng mã cũ |
| 2026-12-25 | C03 | Chỉ 4xx (trừ 408, và 429 khi gửi lại) là chắc chắn chưa trừ. Mọi thứ khác (mất mạng, 5xx, body không đọc được, `send` ném lỗi) là chưa rõ, chỉ được gửi lại đúng đơn hoặc đóng trang | Không bao giờ trừ hai lần; đơn đã tạo thì cùng mã luôn trả `200` |
| 2026-12-25 | C03 | Đang gửi: nút quay lại tắt, back hệ thống bị bỏ qua. Chưa rõ: back / ✕ đóng trang. App chính gỡ trang thì hủy request; không gọi `onCreditChanged`, giỏ lần mở sau lấy từ server | Đóng giữa chừng không làm trừ hai lần: thẻ đã đổi thì không đổi lại được |
| 2026-12-25 | C03 | Bị từ chối thì về giỏ, đánh dấu món, tắt nút đổi tới khi giỏ mới về; `price_changed` không tự mở lại bước xác nhận | User thấy giá mới trong giỏ rồi mới xác nhận, không lỡ tay bấm |
| 2026-12-25 | C03 | Giỏ tải lại làm món / giá đổi trong lúc đang hỏi xác nhận thì đóng bước xác nhận, báo giỏ đã đổi | Chỉ gửi giá user đang thấy |
| 2026-12-25 | C03 | Tổng ở bước xác nhận là tổng giá các món gửi đi. Thành công: bỏ giỏ đang hiện rồi tải lại, số dư lấy từ response | Đúng bằng số server sẽ trừ |
| 2026-12-25 | C03 | Thư viện 0.3.0, API public không đổi, không thêm dependency | Như C02 |
| 2026-12-25 | F01 | Flutter 3.50.4 stable. Trang là module `flutter/collection`, tên package `pokepoke_collection` (`collection` trùng package của Dart); không package ngoài SDK, không Material / Cupertino, hình nút tự vẽ | Ít dependency, giao diện trung tính; `package:flutter/cupertino.dart` đã deprecated |
| 2026-12-25 | F01 | Kênh viết tay `…/collection/v1` (`MethodChannel`), không Pigeon | Sáu method; Pigeon thêm code sinh và không giúp phần hủy request |
| 2026-12-25 | F01 | Android: lớp bọc `CollectionPage` nằm trong plugin `host/`. iOS: lớp bọc là Swift package thường (`native/ios`) kèm hai XCFramework, không qua plugin | `flutter build aar` đóng gói được plugin; phía iOS plugin đòi CocoaPods / `build swift-package` (lỗi khi không có CocoaPods) trong khi trang không cần đăng ký plugin |
| 2026-12-25 | F01 | XCFramework: slice máy thật lấy bản release, slice simulator lấy bản debug (JIT), chỉ `arm64`, bỏ dSYMs | Flutter không AOT được cho simulator; gọn như `PokePokeRewards` và commit được vào repo app. Tạo lại XCFramework nên mất chữ ký của Google trên `Flutter.xcframework` |
| 2026-12-25 | F01 | iOS `CollectionHostApi.send` là `async throws`; đóng trang thì hủy `Task` | Swift 6 hủy được sẵn, không cần cầu nối callback như CMP; không có bản Objective-C |
| 2026-12-25 | F01 | Mỗi lần mở trang một `FlutterEngine`, hủy khi đóng; không khởi động sẵn | Đóng trang là hết request và state; mở lạnh đã đủ nhanh, không tốn RAM khi không dùng |
| 2026-12-25 | F01 | Chỉ `onClose` và `onScreenViewed("collection")`; `startPath` luôn mở bộ sưu tập | Trang không tiêu credit |
| 2026-12-25 | F01 | Xem lớn là lớp phủ, không Navigator; back Android do app chính chặn theo `canGoBack` | App chính đang quản điều hướng |
| 2026-12-25 | F01 | Có thêm nút tải lại cạnh tiêu đề; kéo để làm mới tự viết, nảy như nhau trên hai nền tảng | Trình đọc màn hình không kéo được |
| 2026-12-25 | F01 | Chữ và ngày (`Jan 10, 2027` / `10 thg 1, 2027`) viết trong code, không `intl` | Ngôn ngữ do app chính quyết định, ít chữ |
| 2026-12-25 | F01 | Tiêu đề chỉ phóng chữ tới 1,4 lần | Vốn đã 28pt, phóng hết cỡ chiếm mất chỗ của thẻ |
| 2026-12-25 | F01 | Đo so với CMP (cách đo: README). APK arm64 +14,74 MB (CMP +0,80), tải về +6,85 (+0,41); iOS app +13,75 MB (CMP +34,02). Android mở lần đầu tới khung hình đầu 71 ms (CMP 48 ms) trên giả lập; iOS chỉ đo trên simulator, Flutter chạy debug nên không so được | Yêu cầu của F01 |
| 2026-12-28 | C10 | Giao diện theo bản mẫu user duyệt, ghi ở `docs/design.md`. Màu đúng bảng của app chính, kể cả theme theo hệ: tính sẵn thành hằng số, test ghim bảng. `outline` là `outlineVariant` của app (bản mẫu vẽ viền sáng nhạt hơn một chút) | Cùng một sản phẩm; bản Flutter không tính được màu trộn kiểu Compose (Oklab) |
| 2026-12-28 | C10 | Nút phụ viền `outline`, chữ `text` như bản mẫu | Chỉ nút chính mang màu nhấn |
| 2026-12-28 | C10 | Nút nạp credit của giỏ nằm cạnh "Số dư" ở thanh dưới; giỏ trống vẫn có thanh với số dư và nạp. Mức giảm của gói thành một dòng chú thích; dòng giỏ không ghi số còn lại | host-api.md hứa có nút nạp ở cả hai màn; thanh trên của iOS không đủ chỗ cho nút chữ |
| 2026-12-28 | C10 | Thanh dưới cao quá 40% chỗ còn lại thì thành mục cuối danh sách | Chữ to, xoay ngang không bị che |
| 2026-12-28 | C10 | Lưới: ô tối thiểu 140 dp × cỡ chữ (1–2), nội dung rộng tối đa 640; một cột thì ô ≤ 360 và ảnh 3:2 | 390 dp ra 2 cột, 320 dp ra 1, tablet 4 |
| 2026-12-28 | C10 | Lỗi / trống có tiêu đề và một câu như bản Flutter; độ hiếm cao nhất tiếng Việt là "Siêu hiếm" (trước là "Rất hiếm") | Hai trang dùng cùng chữ |
| 2026-12-28 | C10 | Nền tảng (hình nút, chỗ tiêu đề) là `LocalPagePlatform` nội bộ, mặc định theo nơi chạy | Test / ảnh chụp vẽ được cả hai, API không đổi |
| 2026-12-28 | C10 | Ảnh chụp bằng test tạm `ImageComposeScene` trên simulator, không commit | Không thêm dependency; ảnh Pokémon không vào repo public |
| 2026-12-28 | C10 | Thư viện 0.4.0, API public không đổi, không thêm dependency | Như C03 |
| 2026-12-28 | C10 | Lưới một cột: ô cao theo nội dung, không đo chiều cao trước, không `weight`. Test bố cục ô chạy trên simulator với `compose ui-test` (chỉ `iosTest`) | Đo trước ra thiếu làm mất giá và nút ở màn hẹp / chữ to; test host không vẽ được nếu không có Robolectric |
| 2026-12-28 | C10 | Mất mạng ghi "You're offline" / "Không có mạng" như bản Flutter | Cùng một trạng thái, cùng chữ |
| 2026-12-28 | F02 | Bảng màu Dart là hằng số giống hệt bản CMP, test hai bên ghim cùng bảng; `gold` chưa dùng nhưng vẫn giữ | Hai trang không lệch màu; `Color.lerp` của Flutter không ra đúng màu trộn Oklab của app |
| 2026-12-28 | F02 | Bỏ nút tải lại; khi `accessibleNavigation` bật thì có nút ở cuối thanh trên | Trình đọc màn hình không kéo được; một nút dễ tìm và dễ test hơn custom action |
| 2026-12-28 | F02 | Lưới đổi theo CMP: ô tối thiểu 140 × cỡ chữ, nên 320 dp còn 1 cột (trước 2); nội dung rộng tối đa 640 | Cùng cách chia cột |
| 2026-12-28 | F02 | Xem thẻ: nền theo theme thay nền đen, thẻ là khung 600 × 825 nền `inset`, tên lên thanh trên, nhãn độ hiếm; thẻ thường không nhãn nhưng đọc cùng tên | Theo bản mẫu |
| 2026-12-28 | F02 | Nền tảng lấy `defaultTargetPlatform`, `CollectionApp(platform:)` để test thay | Không đổi kênh hay hợp đồng |
| 2026-12-28 | F02 | Ảnh chụp bằng widget test tạm (ép font Roboto), không commit; ảnh iOS cũng dùng Roboto | Môi trường test không có San Francisco |
| 2026-12-28 | F02 | Thư viện 0.2.0 | Đổi giao diện |
| 2026-12-28 | C11 | iOS dùng chevron ở mọi màn, bỏ ✕; lời đọc "Back" / "Quay lại", riêng bước chưa rõ kết quả giữ "Close" / "Đóng"; hành vi nút không đổi | User quyết định: app iOS đẩy trang vào stack điều hướng, không mở bằng `fullScreenCover` |
| 2026-12-28 | C11 | Thư viện rewards 0.4.1, collection 0.2.1; app Android ở lại 0.4.0 / 0.2.0 | Android không đổi gì nhìn thấy (chỉ lời đọc nút ở màn đầu: "Back" thay "Close") |
| 2026-12-28 | C12 | `showBadge` mặc định `false`, thiếu / sai kiểu trong kênh cũng `false`; trang không đoán môi trường. Swift dùng CMP phải truyền tham số (Kotlin không xuất mặc định) | User duyệt nhãn cho người test, không bao giờ hiện ở prod |
| 2026-12-28 | C12 | Version trên nhãn: CMP sinh hằng số từ version Gradle; Dart dùng hằng số, test so với pubspec.yaml | Không lệch với bản build |
| 2026-12-28 | C12 | Dải trống là inset dưới ≥ 16 không phải thanh nút. CMP: thanh nút khi Android có `tappableElement` ở đáy. Flutter: Android và `systemGestureInsets.left == 0` là thanh nút | Flutter không có `tappableElement`; chế độ cử chỉ luôn chừa mép bên. Android < 10 coi là thanh nút |
| 2026-12-28 | C12 | Thanh dưới dán đáy của CMP báo chiều cao qua một `CompositionLocal` cho nhãn né lên; bản mẫu CMP bật nhãn | Đủ đơn giản, màn hình không phải biết |
| 2026-12-29 | C14 | App chính đưa 12 vai màu vào (`colors`), bỏ `themeId` và mọi bảng màu trong thư viện, không giữ API cũ | User duyệt: theme chỉ có một nơi là app chính, thêm / đổi theme không phải phát hành lại hai trang |
| 2026-12-29 | C14 | Màu là `Int` / `Int32` `0xRRGGBB`, bỏ byte cao | Swift viết hằng `0xBE1E37` tự nhiên, không lo tràn số như `0xFFxxxxxx` hay đổi kiểu `Int64` |
| 2026-12-29 | C14 | Kênh Flutter lên `collection/v2`; thiếu / sai dù một vai thì dùng cả bộ xám trung tính theo `darkTheme` | Đúng quy tắc đổi không tương thích; trộn màu nửa vời có thể không đọc được |
| 2026-12-29 | C14 | Nền tối mặt sau thẻ và vệt sáng thẻ hiếm (Flutter) giữ cố định | Là hình vẽ và hiệu ứng, không phải theme |
| 2026-12-29 | C14 | Bỏ `darkTheme` khỏi `HostConfig` của CMP; Flutter giữ (thanh trạng thái iOS, bộ dự phòng) | Trang CMP không còn dùng tới; không giữ trường chết |
