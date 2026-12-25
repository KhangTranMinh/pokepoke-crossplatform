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

## Trang làm gì (từ 0.2.0)

- `startPath`: `rewards` (kho) hoặc `rewards/cart` (giỏ); giá trị khác mở kho.
- Back: ở giỏ, nút back của trang và back hệ thống (Android, trang tự bắt) đều về kho. Ở kho, nút đóng của trang gọi `onClose()`, còn back hệ thống do app chính xử lý.
- Android tạo lại màn hình (xoay máy, đổi ngôn ngữ) thì trang giữ state và request đang chạy, app chính không phải làm gì. Trang bị gỡ khỏi composition thì request bị hủy.
- Request chạy lần lượt, không song song.
- `401`, `426`, `403 feature_disabled`: trang không hiện lỗi, chờ app chính đóng.
- `onCreditChanged`: số dư của response thành công, chỉ khi khác lần báo trước (lần đầu luôn báo).
- `onScreenViewed`: một lần mỗi khi màn được hiện; tạo lại màn hình không báo lại.
- `onOpenTopup()`: nút nạp credit ở cả hai màn.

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
