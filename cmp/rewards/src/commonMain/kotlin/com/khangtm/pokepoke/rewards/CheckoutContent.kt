package com.khangtm.pokepoke.rewards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Các bước đổi quà, thay chỗ giỏ: xác nhận, đang gửi, chưa rõ kết quả, thẻ nhận được.
// Cả màn cuộn được, nút nằm cuối danh sách: chữ to không che mất nút.

@Composable
internal fun CheckoutContent(
    checkout: Checkout,
    balance: Int?,
    strings: RewardsStrings,
    actions: RewardsActions,
    padding: PaddingValues,
) {
    val items = when (checkout) {
        is Checkout.Confirm -> checkout.items
        is Checkout.Sending -> checkout.order.items
        is Checkout.Unknown -> checkout.order.items
        is Checkout.Done -> checkout.cards
    }
    val title = when (checkout) {
        is Checkout.Confirm -> strings.confirmTitle
        is Checkout.Sending -> strings.sendingTitle
        is Checkout.Unknown -> strings.unknownTitle
        is Checkout.Done -> strings.doneTitle
    }
    Column(Modifier.padding(horizontal = Space.l, vertical = Space.xs)) {
        val closes = checkout is Checkout.Unknown
        PokeButton(
            text = if (closes) "✕" else "‹ ${strings.back}",
            onClick = actions.back,
            kind = ButtonKind.PLAIN,
            enabled = checkout !is Checkout.Sending,
            spoken = if (closes) strings.close else strings.back,
        )
        PokeText(title, Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite }, Type.title)
    }
    val total = if (checkout is Checkout.Done) checkout.totalFinalPrice else items.sumOf { it.finalPrice }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        if (checkout is Checkout.Unknown) {
            item {
                PokeCard(highlighted = true, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    if (checkout.offline) PokeText(strings.offline, style = Type.heading)
                    PokeText(strings.unknownMessage)
                    MainButton(strings.retry, actions.retryCheckout)
                    PokeText(strings.unknownLeave, Modifier.padding(top = Space.s), Type.caption, colors.muted)
                }
            }
        }
        items(items, key = { it.id }) { OrderLine(it, strings, large = checkout is Checkout.Done) }
        item {
            PokeCard {
                if (checkout is Checkout.Done) {
                    PokeText(strings.spent(total), style = Type.heading)
                } else {
                    PokeText(strings.total, style = Type.caption, color = colors.muted)
                    PokeText(strings.credits(total), style = Type.heading)
                }
                if (balance != null && checkout !is Checkout.Unknown) PokeText(strings.balance(balance))
                when (checkout) {
                    is Checkout.Confirm -> {
                        PokeText(strings.confirmNote, Modifier.padding(top = Space.s), Type.caption, colors.muted)
                        MainButton(strings.redeemFor(total), actions.confirm)
                        PokeButton(strings.cancel, actions.finishCheckout, Modifier.fillMaxWidth().padding(top = Space.s))
                    }
                    is Checkout.Sending -> Column(
                        Modifier.fillMaxWidth().padding(top = Space.m),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spinner(strings.sendingTitle)
                        PokeText(strings.sendingNote, Modifier.padding(top = Space.s), color = colors.muted)
                    }
                    is Checkout.Done -> MainButton(strings.done, actions.finishCheckout)
                    is Checkout.Unknown -> Unit
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.MainButton(text: String, onClick: () -> Unit) {
    PokeButton(text, onClick, Modifier.fillMaxWidth().padding(top = Space.m), ButtonKind.PRIMARY)
}

@Composable
private fun OrderLine(reward: Reward, strings: RewardsStrings, large: Boolean) {
    PokeCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardImage(reward, dimmed = false, Modifier.width(if (large) 120.dp else 56.dp))
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                PokeText(reward.name, style = Type.heading)
                PokeText(strings.rarity(reward.rarity), style = Type.caption, color = colors.muted)
                if (!large) PokeText(strings.credits(reward.finalPrice))
            }
        }
    }
}
