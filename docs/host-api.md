# HostApi

> Hợp đồng giữa app chính (Android, iOS) và trang nhúng (CMP, Flutter). Đổi ở đây trước, rồi mới sửa code hai bên. API backend: [api.md](../../pokepoke-backend/docs/api.md) §18; các số § bên dưới là của file đó.

## Hợp đồng `HostApi`

```kotlin
interface HostApi {
    /** path không có "/" đầu, vd. "v1/rewards". Ném HostNetworkException khi không có mạng; mã HTTP lỗi vẫn trả về bình thường. */
    suspend fun send(method: String, path: String, body: String?): HostResponse
}
data class HostResponse(val status: Int, val body: String?)
class HostNetworkException : Exception()

data class HostConfig(val language: String /* "en" | "vi" */, val colors: RewardsPageColors /* mục "Màu" */, val startPath: String /* "rewards" | "rewards/cart" */, val showBadge: Boolean = false)

interface HostCallbacks {
    fun onClose()
    fun onOpenTopup()
    fun onCreditChanged(balance: Int)
    fun onScreenViewed(screen: String)      // "rewards" | "cart": app chính ghi screen_viewed
}
```

- App chính lo token, refresh, header, `426`, `403 feature_disabled`, mất phiên (đóng trang, mở đăng nhập). Trang không giữ token, không tự gọi API; ảnh thì tự tải theo URL.
- App chính chỉ cho `send` gọi đúng các đường dẫn §18, `v1/me/credit` và `v1/features`; khác → `send` ném lỗi: Android ném `IllegalArgumentException`; iOS gọi `failure(...)`, phía Kotlin thành `IllegalStateException`. Trang coi mọi lỗi khác `HostNetworkException` là lỗi chung.
- Đóng trang thì hủy request đang chạy.

## Màu (CMP từ 0.6.0, Flutter từ 0.4.0)

App chính đưa màu vào, trang không có bảng màu theo theme. Hai thư viện cùng 12 vai, cùng tên; mỗi vai là màu đặc `0xRRGGBB` (byte cao hơn bị bỏ qua), kiểu `Int` ở Kotlin, `Int32` ở Swift. Kiểu: `RewardsPageColors` (CMP, Kotlin; Swift thấy cùng tên), `CollectionColors` (lớp bọc Kotlin và Swift). Mọi vai đều bắt buộc.

| Vai | CMP (mua quà) dùng cho | Flutter (bộ sưu tập) dùng cho |
|---|---|---|
| `background` | nền trang | nền trang, nền màn xem thẻ, nền trước khung hình đầu |
| `surface` | ô, dòng, thanh dưới, banner, nhãn độ hiếm thường, vòng tải, nhãn công nghệ | ô, banner, nhãn độ hiếm thường, vòng tải, nhãn công nghệ |
| `inset` | nền sau ảnh thẻ, nút tắt | nền sau ảnh thẻ |
| `text` | chữ, hình nút, chữ nhãn công nghệ | như CMP |
| `muted` | chữ phụ, nút tắt | chữ phụ |
| `outline` | viền, kẻ | viền |
| `accent` | nút chính, chữ nút phẳng, vòng tải, huy hiệu số, nhãn siêu hiếm | nút chính, vòng tải, nhãn siêu hiếm, chữ nút ở banner, hình vẽ mặt sau thẻ |
| `onAccent` | chữ trên `accent` | chữ trên `accent` |
| `container` / `onContainer` | nút tonal (nạp credit) và chữ trên nó | chưa dùng |
| `gold` | số credit | chưa dùng |
| `error` | hết hàng, lỗi, viền dòng lỗi | viền và chữ banner lỗi |

Màu suy ra, tính từ 12 vai: nhãn công nghệ `surface` / `text` 50%; nút tắt trên thanh `muted` 40%; nhấn thì cả nút mờ 60%; ảnh thẻ không đổi được mờ 35%. Màu cố định, không thuộc theme: nền tối của mặt sau thẻ và vệt sáng thẻ hiếm (trang Flutter).

Chỉ trang Flutter còn `darkTheme` (`CollectionConfig`); trang CMP không có trường này (từ 0.6.0). Nó không đổi màu nào, chỉ còn: (1) màu icon thanh trạng thái của `CollectionViewController` (iOS); (2) chọn bộ dự phòng khi kênh nhận màu hỏng. Trang CMP (Android, iOS) và trang Flutter trên Android không đụng tới thanh trạng thái: app chính lo.

Màu nhận khi tạo trang. CMP Android: `RewardsPage` vẽ lại theo `config` mới (đổi sáng / tối khi đang mở vẫn đúng nếu app truyền `config` mới). CMP iOS: `RewardsViewController` nhận `config` một lần; đổi màu thì tạo lại. Flutter: gán `page.config` (Kotlin) hoặc `update(config:)` (Swift), trang đổi ngay.

**Tương phản do app chính chịu trách nhiệm.** Cần ≥ 4,5:1: `text`, `muted` trên `background`, `surface`, `inset`; `accent` trên `background` và `surface` (chữ); `onAccent` trên `accent`; `onContainer` trên `container`; `error` trên `background` và `surface`. Cần ≥ 3:1: `gold` trên `background` và `surface` (số lớn, đậm).

Kênh Flutter thiếu hoặc sai kiểu dù chỉ một vai là lỗi của app chính: trang không crash, dùng cả bộ xám trung tính theo `darkTheme` (`lib/src/theme/fallback_colors.dart`). API Kotlin / Swift không thể thiếu vai.

## Nhãn công nghệ (CMP từ 0.5.0, Flutter từ 0.3.0)

- `showBadge` (`HostConfig`, `CollectionConfig`): trang vẽ nhãn nhỏ cho người test biết trang viết bằng gì: `CMP <version thư viện>` hoặc `Flutter <version thư viện>`. Mặc định `false`; trang **không** tự đoán môi trường, app chính quyết (dev / qa / stg bật, **prod tắt**).
- Nhãn không bấm được, trình đọc màn hình không thấy, không đổi bố cục; chỗ vẽ: [design.md](design.md).
- App iOS dùng CMP: Kotlin không xuất giá trị mặc định sang Swift, nên `HostConfig(...)` phải truyền `showBadge`.

## Trang làm gì (từ 0.3.0)

- `startPath`: `rewards` (kho) hoặc `rewards/cart` (giỏ); giá trị khác mở kho.
- Thanh trên theo nền tảng ([design.md](design.md)): Android là mũi tên; iOS là chevron ở mọi màn (từ 0.4.1; bộ sưu tập từ 0.2.1). Hợp đồng không đổi.
- Back: ở giỏ, nút back của trang và back hệ thống (Android, trang tự bắt) đều về kho. Ở kho, nút đóng của trang gọi `onClose()`, còn back hệ thống do app chính xử lý.
- Android tạo lại màn hình (xoay máy, đổi ngôn ngữ) thì trang giữ state và request đang chạy, app chính không phải làm gì. Trang bị gỡ khỏi composition thì request bị hủy.
- Request chạy lần lượt, không song song.
- `401`, `426`, `403 feature_disabled`: trang không hiện lỗi, chờ app chính đóng.
- `onCreditChanged`: số dư của response thành công, chỉ khi khác lần báo trước (lần đầu luôn báo).
- `onScreenViewed`: một lần mỗi khi màn được hiện; tạo lại màn hình không báo lại.
- `onOpenTopup()`: nút nạp credit ở cả hai màn, và khi đổi quà thiếu credit.

## Đổi quà (từ 0.3.0)

- Giỏ → xác nhận → `send("POST", "v1/me/checkout", body)` (§18.3) → thẻ nhận được. Chỉ gửi món đổi được, kèm giá user đang thấy. App chính phải chuyển nguyên `body` và response (kể cả field phụ trong `error`).
- `checkoutId` là UUID mới cho mỗi lần xác nhận. Kết quả chưa rõ (mất mạng, 408, 5xx, body không đọc được, `send` ném lỗi khác) → trang nói rõ và chỉ cho Thử lại với **đúng mã và món cũ**, hoặc đóng trang. App chính được phép tự gửi lại request này (vd. sau khi refresh token) vì cùng mã thì không trừ hai lần.
- Trong lúc đang gửi: nút đóng / quay lại tắt, back hệ thống bị bỏ qua, không thêm / bỏ món. Kết quả chưa rõ: back và nút đóng gọi `onClose()`.
- App chính vẫn gỡ trang giữa chừng (mất phiên, vuốt đóng sheet, mở màn khác thay hẳn) thì request bị hủy, server có thể đã nhận đơn hoặc chưa, và trang **không** gọi `onCreditChanged`: app chính nên tự tải lại số dư sau khi đóng trang. Mở lại trang thì giỏ và số dư lấy từ server; thẻ đã đổi không còn trong giỏ và không đổi lại được, nên không trừ hai lần cho một thẻ.
- Android hủy tiến trình (hoặc app chính đè màn khác lên rồi quay lại, có giữ saved state) khi đơn đang gửi / chưa rõ: mở lại hiện "chưa rõ kết quả", Thử lại gửi đúng mã cũ. iOS không giữ qua lúc app bị tắt.
- Server từ chối (chưa trừ gì) → về giỏ, đánh dấu món trong `rewardIds`, tải lại giỏ; lần xác nhận sau dùng mã mới. `price_changed`: user xem giá mới rồi xác nhận lại. `insufficient_credit`: nút `onOpenTopup()`.
- `onCreditChanged`: sau khi đổi thành công (số dư hiện tại do server trả), và sau lần tải lại nếu số dư khác.

## iOS

`suspend` của Kotlin xuất sang Swift không báo được việc hủy, nên app iOS không cài đặt `HostApi` mà cài đặt cầu nối sau; thư viện tự đổi thành `HostApi`. `HostConfig`, `HostCallbacks` giữ nguyên.

```kotlin
interface IosHostApi {
    fun send(method: String, path: String, body: String?, completion: HostCompletion): HostRequest
}
interface HostRequest { fun cancel() }   // trang gọi khi đóng: hủy Task / URLSessionTask
class HostCompletion {                   // gọi đúng một hàm khi xong, luồng nào cũng được
    fun success(status: Int, body: String?)
    fun networkError()                   // = HostNetworkException
    fun failure(message: String)         // lỗi khác, vd. đường dẫn không được phép
}

fun RewardsViewController(hostApi: IosHostApi, config: HostConfig, callbacks: HostCallbacks): UIViewController
```

Android: `@Composable fun RewardsPage(hostApi: HostApi, config: HostConfig, callbacks: HostCallbacks, modifier: Modifier)`.

## Trang Flutter: bộ sưu tập (từ 0.1.0)

`flutter/collection`, api.md §18.4. Cùng ý với `HostApi` ở trên: app chính lo token, header, `401`, `426`, `403 feature_disabled`; trang không giữ token, không gọi API, chỉ tải ảnh theo URL. Đường dẫn duy nhất trang gọi: `GET v1/me/rewards`.

### Khác trang CMP

- `HostConfig`: `language`, `darkTheme`, `colors` (`CollectionColors`, mục "Màu"), `startPath` (`collection`; giá trị khác cũng mở bộ sưu tập), `showBadge`.
- `HostCallbacks` chỉ có `onClose()` và `onScreenViewed("collection")` (một lần cho mỗi trang được mở). Không có nạp credit, không đổi credit.
- App chính không cài đặt kênh: thư viện có sẵn lớp bọc Kotlin / Swift (`flutter/collection/host`).

### Android

```kotlin
interface CollectionHostApi { suspend fun send(method: String, path: String, body: String?): CollectionHostResponse }   // mất mạng: ném CollectionNetworkException
data class CollectionHostResponse(val status: Int, val body: String?)
data class CollectionConfig(val language: String, val darkTheme: Boolean, val colors: CollectionColors, val startPath: String = "collection", val showBadge: Boolean = false)
interface CollectionCallbacks { fun onClose(); fun onScreenViewed(screen: String) }

class CollectionPage(context, hostApi, config, callbacks) {
    fun createView(context: Context): View       // context của Activity
    val canGoBack: StateFlow<Boolean>            // đang xem một thẻ
    fun back()                                   // đóng thẻ đang xem
    var config: CollectionConfig                 // đổi ngôn ngữ / màu khi đang mở
    var callbacks: CollectionCallbacks           // gán lại nếu callback giữ Activity
    fun close()                                  // hủy request, hủy engine; gọi đúng một lần khi bỏ trang
}
```

- Giữ `CollectionPage` qua xoay máy (`retain`), tạo và gọi trên main thread. View cho trọn màn hình, không thêm padding inset (trang tự chừa).
- Back hệ thống: chỉ chặn khi `canGoBack`; còn lại app chính đóng trang.

### iOS

```swift
public protocol CollectionHostApi: Sendable {
    func send(method: String, path: String, body: String?) async throws -> CollectionHostResponse   // mất mạng: ném CollectionNetworkError
}
CollectionConfig(language:darkTheme:colors:startPath:showBadge:)  // startPath, showBadge có mặc định
CollectionColors(background:surface:inset:text:muted:outline:accent:onAccent:container:onContainer:gold:error:)  // Int32
CollectionPage(hostApi:config:onClose:onScreenViewed:)          // SwiftUI
CollectionViewController(hostApi:config:onClose:onScreenViewed:) // UIKit: update(config:), close()
```

- Đóng trang thì thư viện hủy các `Task` đang chạy `send`; app chính phải để việc hủy lan tới request (`HTTPClient` / `URLSession` async đã làm vậy).

### Kênh (nội bộ thư viện, phiên bản 2)

`MethodChannel` tên `com.khangtm.pokepoke/collection/v2`, `StandardMethodCodec`. Đổi không tương thích thì đổi số phiên bản trong tên; lớp bọc và trang luôn phát hành cùng nhau.

| Chiều | Method | Tham số | Trả về |
|---|---|---|---|
| Trang → app | `ready` | – | `{language, darkTheme, colors, startPath, showBadge}`; `colors` là map 12 vai → int `0xRRGGBB` |
| Trang → app | `send` | `{method, path, body}` | `{status, body}`; lỗi `network` = mất mạng, `failure` = lỗi khác |
| Trang → app | `close` | – | – |
| Trang → app | `screenViewed` | `{screen}` | – |
| Trang → app | `canGoBack` | `{value}` | – |
| App → trang | `back` | – | – |
| App → trang | `config` | như kết quả của `ready` | – |

Thiếu hoặc sai kiểu: trang dùng mặc định cho cấu hình (`colors`: xem mục "Màu"), coi response của `send` là lỗi chung; lớp bọc trả `failure` cho `send` thiếu tham số.

### Trang làm gì

- Thanh trên, ô thẻ, theo [design.md](design.md), giống trang CMP; màu do app chính đưa vào (mục "Màu").
- Lưới thẻ đã đổi theo thứ tự server trả (mới nhất trước); số cột theo bề rộng và cỡ chữ. Quà đã tắt vẫn hiện. Chạm thẻ → xem lớn (tên, độ hiếm, ngày đổi), lật xem mặt sau; thẻ hiếm có một vệt sáng khi mở. Bật giảm chuyển động thì không lật xoay, không vệt sáng.
- Tải khi mở, khi app quay lại foreground, khi kéo xuống (từ 0.2.0 nút tải lại chỉ hiện khi trình đọc màn hình đang bật). Mất mạng / lỗi: chưa có gì thì cả màn hình kèm nút thử lại, đã có thì giữ danh sách và hiện một dòng báo.
- `401`, `426`, `403 feature_disabled`: không hiện lỗi, chờ app chính đóng trang.
- Field lạ bỏ qua, độ hiếm lạ coi là thường, món thiếu `reward.id` bị bỏ.
