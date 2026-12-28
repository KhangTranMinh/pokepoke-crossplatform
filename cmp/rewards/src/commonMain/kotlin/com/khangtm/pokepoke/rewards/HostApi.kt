package com.khangtm.pokepoke.rewards

// Hợp đồng với app chính: docs/host-api.md. Đổi ở đó trước, rồi mới sửa file này.

interface HostApi {
    /** path không có "/" đầu, vd. "v1/rewards". Ném HostNetworkException khi không có mạng; mã HTTP lỗi vẫn trả về bình thường. */
    suspend fun send(method: String, path: String, body: String?): HostResponse
}

data class HostResponse(val status: Int, val body: String?)

class HostNetworkException : Exception()

data class HostConfig(
    /** "en" | "vi" */
    val language: String,
    val darkTheme: Boolean,
    /** api.md §20 */
    val themeId: String?,
    /** "rewards" | "rewards/cart" */
    val startPath: String,
    /** Vẽ nhãn công nghệ cho người test; app chính tắt ở prod. */
    val showBadge: Boolean = false,
)

interface HostCallbacks {
    fun onClose()
    fun onOpenTopup()
    fun onCreditChanged(balance: Int)

    /** "rewards" | "cart": app chính ghi screen_viewed */
    fun onScreenViewed(screen: String)
}
