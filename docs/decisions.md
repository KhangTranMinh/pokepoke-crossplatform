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
