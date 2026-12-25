package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * Điểm vào cho app iOS. App chính đóng view controller khi nhận [HostCallbacks.onClose].
 * Info.plist của app phải có `CADisableMinimumFrameDurationOnPhone = true`.
 */
fun RewardsViewController(
    hostApi: IosHostApi,
    config: HostConfig,
    callbacks: HostCallbacks,
): UIViewController = ComposeUIViewController {
    val api = remember { hostApi.asHostApi() }
    RewardsPage(api, config, callbacks)
}
