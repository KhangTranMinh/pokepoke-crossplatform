package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.Checkout
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.AmountLine
import com.khangtm.pokepoke.rewards.component.ButtonKind
import com.khangtm.pokepoke.rewards.component.PokeButton
import com.khangtm.pokepoke.rewards.component.PokeText
import com.khangtm.pokepoke.rewards.component.cardSurface
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Chưa rõ kết quả: chỉ còn gửi lại đúng đơn, hoặc đóng trang. */
@Composable
internal fun ColumnScope.UnknownScreen(
    checkout: Checkout.Unknown,
    strings: RewardsStrings,
    actions: RewardsActions,
    bottomInset: Dp,
) {
    val items = checkout.order.items
    val total = items.sumOf { it.finalPrice }
    OrderScreen(
        strings.unknownTitle,
        items,
        strings,
        actions,
        bottomInset,
        // Nút này rời trang chứ không về giỏ.
        backSpoken = strings.close,
        notice = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .cardSurface(Shapes.banner, colors.error)
                    .padding(Space.m)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                if (checkout.offline) PokeText(strings.offline, style = Type.heading)
                PokeText(strings.unknownMessage)
            }
        },
    ) {
        AmountLine(strings.total, total, strings.totalSpoken(total, total), strong = true)
        PokeButton(
            strings.retry,
            actions.retryCheckout,
            Modifier.fillMaxWidth().padding(top = Space.s),
            ButtonKind.PRIMARY,
        )
        PokeText(strings.unknownLeave, Modifier.padding(top = Space.s), Type.caption, colors.muted)
    }
}
