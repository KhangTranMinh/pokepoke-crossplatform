package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.Composable

/** Nút / cử chỉ back của hệ thống. iOS không có: trang có nút back riêng. */
@Composable
internal expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
