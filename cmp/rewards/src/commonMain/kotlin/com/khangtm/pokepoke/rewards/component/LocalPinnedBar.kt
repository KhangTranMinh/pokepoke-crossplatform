package com.khangtm.pokepoke.rewards.component

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.staticCompositionLocalOf

/** Chiều cao (px) của thanh dưới đang dán đáy, 0 khi không có: nhãn công nghệ né lên trên. */
internal val LocalPinnedBar = staticCompositionLocalOf<MutableIntState?> { null }
