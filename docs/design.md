# Giao diện chung của hai trang

Áp dụng cho `cmp/rewards` và `flutter/collection`. Hai trang trông như một sản phẩm, cùng màu với app chính. Không thành phần Material / Cupertino, không ripple, không font icon.

## Màu

Đúng bảng màu của app chính (`pokepoke-android/ui/designsystem/.../theme`), tính sẵn cho từng `themeId` (`fire`, `water`, `grass`, `electric`, `psychic`, `dragon`; `null` hoặc lạ → mặc định). Giá trị đầy đủ ở `theme/` của mỗi trang; test hai bên ghim cùng một bảng, đổi thì đổi cả hai.

| Vai | Dùng cho | Mặc định sáng | Mặc định tối |
|---|---|---|---|
| `background` | nền trang | `#FFF8F6` | `#1A110F` |
| `surface` | ô, dòng, thanh dưới, banner | `#FFFFFF` | `#271D1B` |
| `inset` | nền sau ảnh, nút tắt | `#FCEAE5` | `#322825` |
| `text` | chữ, hình nút | `#231917` | `#F1DFDA` |
| `muted` | chữ phụ | `#53433F` | `#D8C2BC` |
| `outline` | viền, kẻ (`outlineVariant`) | `#D8C2BC` | `#53433F` |
| `accent` / `onAccent` | nút chính, huy hiệu, nhãn siêu hiếm | `#B8401F` / `#FFFFFF` | `#FFB5A0` / `#5F1500` |
| `container` / `onContainer` | nút tonal (nạp credit) | `#FFDBD1` / `#3B0900` | `#8F2A0B` / `#FFDBD1` |
| `gold` | chỉ cho credit, không đổi theo theme | `#A87200` | `#FFC72C` |
| `error` | hết hàng, lỗi | `#BA1A1A` | `#FFB4AB` |

Chữ tương phản ≥ 4,5:1; hình và vàng ≥ 3:1; test cho mọi theme, sáng và tối.

## Chữ và khoảng cách

- Tiêu đề thanh trên 20 semibold (Android) / 17 semibold (iOS); số dư 20 bold; tên thẻ 16 semibold; chữ thường 15; giá và nút 15 semibold; chú thích 13; nhãn độ hiếm 11 semibold. Font của hệ thống.
- Khoảng cách 4 / 8 / 12 / 16 / 24. Lề ngang 16, giữa các ô 12. Nội dung rộng tối đa 640.
- Bo góc: ô và danh sách 16, nút và banner 12, ảnh nhỏ 8, nhãn 10, nút tonal 20.

## Thanh trên

Cao 56, nút hình 48 × 48 ở đầu, tiêu đề cùng hàng, có thể thêm một nút ở cuối. Tiêu đề là heading, một dòng (cắt bằng …), chữ phóng tối đa 1,4 lần.

| | Android | iOS |
|---|---|---|
| Nút đầu (mọi màn) | mũi tên | chevron |
| Tiêu đề | căn đầu | ở giữa |

Không dùng ✕ trên iOS: app đẩy cả hai trang vào stack điều hướng (ẩn thanh của hệ thống), không mở bằng `fullScreenCover`, nên nút đầu luôn là quay lại như các màn khác của app. Lời đọc là "Back" / "Quay lại"; riêng bước chưa rõ kết quả vẫn là "Close" / "Đóng" vì nút rời trang chứ không về giỏ. Đang gửi đơn: nút tắt và mờ đi.

## Ô thẻ

Nền `surface`, viền 1, bo 16. Vùng ảnh nền `inset`, vuông (một cột thì 3:2), ảnh co vừa, không cắt (ảnh thẻ 600 × 825 hay ảnh giữ chỗ vuông). Đang tải / lỗi: chỉ còn nền. Nhãn độ hiếm ở góc trên đầu của ảnh: siêu hiếm nền `accent`, hiếm nền `surface`, thường không có nhãn nhưng trình đọc màn hình vẫn đọc. Dưới ảnh: tên, rồi chi tiết; nút (nếu có) nằm đáy.

Lưới: ô rộng tối thiểu 140 × cỡ chữ (1–2), điện thoại 2 cột, màn rộng nhiều hơn, rất hẹp hoặc chữ to 1 cột (ô rộng tối đa 360). Các ô cùng hàng cao bằng nhau.

## Credit

Poké Ball vàng + số; giá gốc gạch ngang. Trình đọc màn hình đọc cả chữ "credit".

## Dòng và thanh dưới

- Danh sách gộp: một khung, kẻ ngăn; ảnh nhỏ 52 × 70, tên, giá, nhãn tình trạng, nút thùng rác (đọc kèm tên món).
- Thanh dưới: nền `surface`, kẻ trên, chừa inset đáy; tổng và nút chính. Cao quá 40% chỗ còn lại (chữ to, xoay ngang) thì thành mục cuối của nội dung cuộn.

## Nút và hình

- Chính: nền `accent`. Phụ: viền `outline`, chữ `text`. Tắt: nền `inset`, chữ `muted`. Bo 12, cao tối thiểu 48. Nhấn thì mờ đi.
- Hình vẽ tay trên lưới 24, nét 2,1, đầu tròn: mũi tên, chevron, giỏ, thùng rác, Poké Ball.

## Trạng thái

- Đang tải: vòng xoay `accent` ở giữa. Kéo làm mới: vòng xoay trên nền tròn `surface` viền `outline`.
- Trống / lỗi chưa có dữ liệu: ở giữa, tiêu đề 16 semibold, một câu `muted`, nút chính "Thử lại" nếu là lỗi.
- Banner (đã có dữ liệu): nền `surface`, viền `error`, bo 12, chữ và một hành động màu `accent`.

## Xem thẻ (bộ sưu tập)

Nền theo theme, thanh trên có tên thẻ, thẻ lớn tỉ lệ 600 × 825 (nền `inset`, bo 20), nhãn độ hiếm, ngày đổi, nút phụ "Lật thẻ" ở đáy (chữ to thì cuộn). Lật, vệt sáng và giảm chuyển động như F01. Trên lưới: số thẻ ở trên, kéo để làm mới; chỉ khi trình đọc màn hình bật mới có nút tải lại ở cuối thanh trên.

## Nhãn công nghệ

Chỉ khi app chính bật `showBadge` (không bao giờ ở prod). Giống hệt ở hai trang: viên thuốc cao 16, lề ngang 6, chữ 10 semibold không theo cỡ chữ của máy, màu `text` 50% trên `surface` 50%, không dịch: `CMP <version>` / `Flutter <version>`. Không bấm được, trình đọc màn hình không thấy, không đổi bố cục, vẽ một lần ở gốc trang trên mọi màn.

| Đáy màn hình | Chỗ nằm (phía đầu dòng) |
|---|---|
| Dải inset trống (vạch Home, thanh cử chỉ), cao từ 16 | giữa dải theo chiều dọc, cách mép 32 |
| Thanh nút Android, hoặc không có inset | ngay trên vùng hệ thống, cách mép 4; trang CMP có thanh dưới dán đáy thì ngay trên thanh đó |
