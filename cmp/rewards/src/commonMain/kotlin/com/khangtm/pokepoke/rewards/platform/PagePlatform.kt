package com.khangtm.pokepoke.rewards.platform

import androidx.compose.runtime.staticCompositionLocalOf

/** Trang đang chạy trên đâu: chỉ đổi hình nút và chỗ đặt tiêu đề của thanh trên. */
internal enum class PagePlatform { ANDROID, IOS }

/** Test thay được để vẽ cả hai kiểu. */
internal val LocalPagePlatform = staticCompositionLocalOf { hostPlatform }
