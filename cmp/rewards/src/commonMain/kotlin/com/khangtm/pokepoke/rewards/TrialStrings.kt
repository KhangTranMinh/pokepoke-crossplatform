package com.khangtm.pokepoke.rewards

/** Ngôn ngữ theo [HostConfig.language] chứ không theo máy; ngôn ngữ lạ thì dùng tiếng Anh. */
internal class TrialStrings private constructor(private val vietnamese: Boolean) {
    private fun pick(en: String, vi: String) = if (vietnamese) vi else en

    val title = pick("Rewards (trial)", "Kho quà (thử)")
    val close = pick("Close", "Đóng")
    val language = pick("Language: English", "Ngôn ngữ: Tiếng Việt")
    val load = pick("Call v1/features", "Gọi v1/features")

    fun theme(dark: Boolean) = if (dark) pick("Theme: dark", "Giao diện: tối") else pick("Theme: light", "Giao diện: sáng")

    fun item(number: Int) = pick("Item $number", "Món $number")

    fun features(state: FeaturesState): String = when (state) {
        FeaturesState.Idle -> pick("Not called yet", "Chưa gọi")
        FeaturesState.Loading -> pick("Loading…", "Đang tải…")
        is FeaturesState.Status -> pick("Status: ${state.code}", "Mã trạng thái: ${state.code}")
        FeaturesState.Offline -> pick("No network", "Không có mạng")
        FeaturesState.Failed -> pick("Request failed", "Gọi không thành công")
    }

    companion object {
        fun of(language: String) = TrialStrings(vietnamese = language == "vi")
    }
}
