package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.Loadable
import com.khangtm.pokepoke.rewards.RewardsState
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.Banner
import com.khangtm.pokepoke.rewards.theme.Space

/** Báo lỗi ngay dưới thanh trên của kho và giỏ: lỗi thêm / bỏ món, lỗi tải lại khi đã có dữ liệu. */
@Composable
internal fun <T> ScreenBanners(
    state: RewardsState,
    slot: Loadable<T>,
    strings: RewardsStrings,
    actions: RewardsActions,
) {
    val banner = Modifier.pageWidth().padding(horizontal = Space.l, vertical = Space.xs)
    state.notice?.let { Banner(strings.notice(it), strings.dismiss, actions.dismissNotice, banner) }
    val error = slot.error
    if (slot.data != null && error != null) Banner(strings.loadError(error), strings.retry, actions.retry, banner)
}
