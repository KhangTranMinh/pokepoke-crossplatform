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
