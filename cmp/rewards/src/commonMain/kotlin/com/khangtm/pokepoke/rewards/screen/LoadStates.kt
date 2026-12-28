package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.LoadError
import com.khangtm.pokepoke.rewards.Loadable
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.Spinner
import com.khangtm.pokepoke.rewards.component.StateMessage

/** Đang tải lần đầu hoặc lỗi khi chưa có gì để hiện. Vẫn cuộn được để kéo làm mới. */
internal fun <T> LazyListScope.loadState(slot: Loadable<T>, strings: RewardsStrings, actions: RewardsActions) {
    item {
        Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
            when (slot.error) {
                null -> Spinner(strings.loading)
                LoadError.OFFLINE -> StateMessage(
                    strings.offline,
                    body = strings.offlineBody,
                    action = strings.retry,
                    onAction = actions.retry,
                )
                LoadError.FAILED -> StateMessage(
                    strings.failedTitle,
                    body = strings.failedBody,
                    action = strings.retry,
                    onAction = actions.retry,
                )
            }
        }
    }
}
