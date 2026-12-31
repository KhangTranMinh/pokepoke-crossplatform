# Danh sách task

> `Cxx` cho CMP, `Fxx` cho Flutter. Làm tuần tự, mỗi lần một task. Hợp đồng: [host-api.md](host-api.md), backend [api.md](../../pokepoke-backend/docs/api.md) §18.
>
> Các task làm liền nhau, không chờ merge: mỗi task một branch `task/Cxx-<slug>` (xếp chồng trên branch task trước nếu nó chưa merge), đúng 1 commit, review trước khi mở PR; user merge theo đúng thứ tự. Xem `CLAUDE.md`. Tag riêng: `cmp-v0.1.0`, `flutter-v0.1.0`.

## Đợt 0: thử tích hợp (xong trước đợt 3, không chặn đợt 1 và 2)

- [x] **C00 (user):** folder, git và repo GitHub đã có (2026-12-25). Còn lại: `configs/credentials/.env` như các repo khác.
- [x] **C01: Khung Compose Multiplatform.** `cmp/rewards`: thư viện Android `com.khangtm.pokepoke.rewards` + XCFramework `PokePokeRewards` cho iOS simulator. Màn thử: hiện ngôn ngữ, sáng / tối; nút gọi `send("GET", "v1/features", null)` rồi hiện mã trạng thái; nút đóng; danh sách 200 dòng có ảnh để thử cuộn. App mẫu chạy với `HostApi` giả.
  - Version Kotlin / Compose phải hợp với app Android (Kotlin 2.4.21, Compose BOM 2026.11.01 lúc viết). Cách app lấy thư viện: `mavenLocal` hoặc file trong repo, chọn cách đơn giản nhất và ghi vào README.
  - DoD: build được cả hai đầu ra; app mẫu Android chạy; test phần không phải giao diện.

Sau C01 + T39 (Android) + I25 (iOS): ổn trên cả hai app thì làm tiếp C02. iOS vướng nặng thì user chọn lại: Flutter hoặc native.

## Đợt 3: trang đổi quà

- [x] **C02: Danh sách và giỏ.** api.md §18.1, §18.2. Trạng thái tải / trống / lỗi / mất mạng; hết hàng, đã sở hữu; giá gốc và giá đã giảm; giỏ ghi rõ "chưa giữ chỗ"; kéo để làm mới; en / vi; sáng / tối; màu theo `themeId`.
- [x] **C03: Checkout.** api.md §18.3. `checkoutId` mới cho mỗi lần xác nhận, giữ nguyên khi gửi lại do lỗi mạng; đủ 5 lỗi; giá đổi thì hỏi lại; thành công thì hiện thẻ và gọi `onCreditChanged`.
  - DoD: kịch bản "hai người tranh món cuối" với `HostApi` giả.

## Đợt 3b: bộ sưu tập

- [x] **F01: Bộ sưu tập Flutter.** api.md §18.4. `flutter/collection`, cùng hợp đồng `HostApi` qua platform channel. Lưới thẻ, lật thẻ, hiệu ứng. Ghi lại dung lượng tăng thêm và thời gian mở lần đầu để so với CMP.

## Sau đợt 3b: làm lại giao diện

- [x] **C10: Làm lại giao diện trang CMP.** Thiết kế trung tính giữa Android và iOS, không giống Material, không thua bản SwiftUI. Theo bản mẫu user đã duyệt, ghi thành [design.md](design.md) (dùng chung với bộ sưu tập); chạy lại ảnh chụp en / vi, sáng / tối, chữ to, màn hẹp. Thư viện 0.4.0.
- [x] **F02: Làm lại giao diện bộ sưu tập Flutter.** Theo [design.md](design.md), cùng một sản phẩm với trang CMP và app chính: thanh trên theo nền tảng, ô thẻ, màn xem thẻ nền theo theme, kéo để làm mới. Kênh, store, lớp bọc không đổi. Thư viện 0.2.0.
- [x] **C11: iOS dùng chevron ở mọi màn của cả hai trang.** Bỏ ✕ vì app iOS đẩy trang vào stack điều hướng. Thư viện rewards 0.4.1, collection 0.2.1.
- [x] **C12: Nhãn công nghệ cho người test.** `showBadge` trong cấu hình của cả hai trang (mặc định tắt, app chính không bật ở prod), [host-api.md](host-api.md), [design.md](design.md). Thư viện rewards 0.5.0, collection 0.3.0.
- [x] **C14: App chính đưa màu vào.** Bỏ `themeId` và các bảng màu trong hai thư viện (CMP bỏ cả `darkTheme`); `colors` 12 vai trong cấu hình của cả hai trang ([host-api.md](host-api.md), mục "Màu"); kênh Flutter lên `v2`. Thư viện rewards 0.6.0, collection 0.4.0 (không tương thích bản cũ).

## Hợp đồng API

- [ ] **C15: Mẫu JSON lấy từ hợp đồng chung.** *(Kế hoạch 2026-12-31, chờ user nói làm; cần backend B58, B59.)* Đọc `../pokepoke-backend/docs/contract.md`. Test của `cmp/rewards` và `flutter/collection` giải mã mẫu của api.md §18 (kho quà, giỏ, checkout, bộ sưu tập, các lỗi) chép từ backend; script chép và `--check`. Chỉ đổi test nên không phát hành lại thư viện; test lộ chỗ lệch thì sửa và phát hành bản mới bằng task riêng.
