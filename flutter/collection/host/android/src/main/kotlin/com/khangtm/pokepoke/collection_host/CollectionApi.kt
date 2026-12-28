package com.khangtm.pokepoke.collection_host

// Hợp đồng với app chính: docs/host-api.md, mục "Trang Flutter". Đổi ở đó trước.

/** App chính cài đặt: gọi API có token, header như mọi request của app. */
interface CollectionHostApi {
    /**
     * path không có "/" đầu. Ném [CollectionNetworkException] khi không có mạng; mã HTTP lỗi vẫn trả về bình thường.
     * Trang bị đóng thì coroutine bị hủy.
     */
    suspend fun send(method: String, path: String, body: String?): CollectionHostResponse
}

data class CollectionHostResponse(val status: Int, val body: String?)

class CollectionNetworkException : Exception()

data class CollectionConfig(
    /** "en" | "vi" */
    val language: String,
    val darkTheme: Boolean,
    /** api.md §20 */
    val themeId: String?,
    val startPath: String = "collection",
    /** Vẽ nhãn công nghệ cho người test; app chính tắt ở prod. */
    val showBadge: Boolean = false,
)

interface CollectionCallbacks {
    fun onClose()

    /** "collection": app chính ghi screen_viewed. */
    fun onScreenViewed(screen: String)
}
