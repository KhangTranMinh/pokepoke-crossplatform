package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.Cart
import com.khangtm.pokepoke.rewards.Refusal
import com.khangtm.pokepoke.rewards.RefusalReason
import com.khangtm.pokepoke.rewards.Reward
import com.khangtm.pokepoke.rewards.RewardStatus
import com.khangtm.pokepoke.rewards.RewardsState
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.AmountLine
import com.khangtm.pokepoke.rewards.component.BarScaffold
import com.khangtm.pokepoke.rewards.component.Banner
import com.khangtm.pokepoke.rewards.component.BottomBar
import com.khangtm.pokepoke.rewards.component.ButtonKind
import com.khangtm.pokepoke.rewards.component.GlyphButton
import com.khangtm.pokepoke.rewards.component.ItemList
import com.khangtm.pokepoke.rewards.component.NavBar
import com.khangtm.pokepoke.rewards.component.PokeButton
import com.khangtm.pokepoke.rewards.component.PokeText
import com.khangtm.pokepoke.rewards.component.Refreshable
import com.khangtm.pokepoke.rewards.component.RewardRow
import com.khangtm.pokepoke.rewards.component.StateMessage
import com.khangtm.pokepoke.rewards.component.TonalPill
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.redeemable
import com.khangtm.pokepoke.rewards.status
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

@Composable
internal fun ColumnScope.CartScreen(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    list: LazyListState,
    bottomInset: Dp,
) {
    NavBar(strings.cartTitle, closes = false, strings.back, actions.back, Modifier.pageWidth())
    ScreenBanners(state, state.cart, strings, actions)
    // Lý do bị từ chối nằm đầu danh sách: cuộn về đó.
    LaunchedEffect(state.refusal) {
        if (state.refusal != null) list.scrollToItem(0)
    }
    val cart = state.cart.data
    val bar: (@Composable (Boolean) -> Unit)? = cart?.let {
        { inline -> CartBar(it, state, strings, actions, inline, bottomInset) }
    }
    BarScaffold(bar, Modifier.fillMaxWidth().weight(1f)) { inlineBar ->
        Refreshable(state.refreshing, strings.loading, actions.refresh, Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.pageWidth().fillMaxSize(),
                list,
                contentPadding = PaddingValues(
                    start = Space.l,
                    end = Space.l,
                    top = Space.xs,
                    bottom = if (bar == null || inlineBar != null) bottomInset + Space.l else Space.l,
                ),
                verticalArrangement = Arrangement.spacedBy(Space.m),
            ) {
                state.refusal?.let { item(key = "refusal") { RefusalBanner(it, strings, actions) } }
                if (cart == null) {
                    loadState(state.cart, strings, actions)
                    return@LazyColumn
                }
                if (cart.items.isEmpty()) {
                    item { StateMessage(strings.emptyCart, Modifier.fillParentMaxSize()) }
                } else {
                    item { CartItems(cart.items, state, strings, actions) }
                    item { CartNotes(cart, strings) }
                }
                if (inlineBar != null) item { inlineBar() }
            }
        }
    }
}

@Composable
private fun CartItems(items: List<Reward>, state: RewardsState, strings: RewardsStrings, actions: RewardsActions) {
    ItemList(items) { reward ->
        val marked = state.refusal?.takeIf { reward.id in it.rewardIds }?.reason
        val status = listOfNotNull(
            when (reward.status) {
                RewardStatus.OWNED -> strings.owned
                RewardStatus.UNAVAILABLE -> strings.unavailable
                RewardStatus.SOLD_OUT -> strings.soldOut
                RewardStatus.AVAILABLE, RewardStatus.IN_CART -> null
            },
            marked?.let(strings::marked),
        )
        val pending = reward.id in state.pending
        RewardRow(
            reward,
            strings,
            original = reward.price,
            status = status,
            dimmed = !reward.redeemable,
            marked = marked != null,
        ) {
            GlyphButton(
                Glyph.BIN,
                if (pending) strings.updating else strings.removeSpoken(reward.name),
                { actions.remove(reward.id) },
                enabled = !pending,
            )
        }
    }
}

@Composable
private fun CartNotes(cart: Cart, strings: RewardsStrings) {
    val notes = listOfNotNull(
        strings.discount(cart.discountPercent).takeIf { cart.discountPercent > 0 },
        strings.notReserved,
        strings.excluded.takeIf { cart.items.any { !it.redeemable } },
    )
    PokeText(
        notes.joinToString("\n"),
        Modifier.padding(horizontal = Space.xs),
        Type.caption,
        colors.muted,
    )
}

/** Số dư và nạp credit luôn ở đây (host-api.md: nút nạp có ở cả hai màn); tổng và nút đổi khi giỏ có món. */
@Composable
private fun CartBar(
    cart: Cart,
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    inline: Boolean,
    bottomInset: Dp,
) {
    BottomBar(inline, bottomInset) {
        val balance = state.balance
        if (balance != null) {
            AmountLine(strings.balanceLabel, balance, strings.balance(balance)) {
                TonalPill(strings.topUp, actions.openTopup)
            }
        }
        if (cart.items.isEmpty()) return@BottomBar
        AmountLine(
            strings.total,
            cart.totalFinalPrice,
            strings.totalSpoken(cart.totalFinalPrice, cart.totalPrice),
            strong = true,
            original = cart.totalPrice,
        )
        PokeButton(
            strings.checkout,
            actions.checkout,
            Modifier.fillMaxWidth().padding(top = Space.s),
            ButtonKind.PRIMARY,
            enabled = state.canCheckout,
        )
    }
}

@Composable
private fun RefusalBanner(refusal: Refusal, strings: RewardsStrings, actions: RewardsActions) {
    val topUp = refusal.reason == RefusalReason.INSUFFICIENT_CREDIT
    Banner(
        strings.refusal(refusal),
        if (topUp) strings.topUp else strings.dismiss,
        if (topUp) actions.openTopup else actions.dismissRefusal,
    )
}
