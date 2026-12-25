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

data class HostConfig(val language: String /* "en" | "vi" */, val darkTheme: Boolean, val themeId: String? /* api.md §20 */, val startPath: String /* "rewards" | "rewards/cart" */)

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

## Trang làm gì (từ 0.3.0)

- `startPath`: `rewards` (kho) hoặc `rewards/cart` (giỏ); giá trị khác mở kho.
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
