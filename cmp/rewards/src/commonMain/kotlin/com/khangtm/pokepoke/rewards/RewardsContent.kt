package com.khangtm.pokepoke.rewards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

internal class RewardsActions(
    val back: () -> Unit,
    val openCart: () -> Unit,
    val openTopup: () -> Unit,
    val add: (Int) -> Unit,
    val remove: (Int) -> Unit,
    val retry: () -> Unit,
    val refresh: () -> Unit,
    val dismissNotice: () -> Unit,
    val dismissRefusal: () -> Unit,
    val checkout: () -> Unit,
    val confirm: () -> Unit,
    val retryCheckout: () -> Unit,
    val finishCheckout: () -> Unit,
)

/** Giao diện không giữ state: vẽ đúng [state]. */
@Composable
internal fun RewardsContent(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    modifier: Modifier = Modifier,
) {
    val insets = WindowInsets.safeDrawing
    // Giữ ở đây để từ giỏ về kho vẫn đúng chỗ đang cuộn.
    val shopList = rememberLazyListState()
    val cartList = rememberLazyListState()
    Box(modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        ) {
            val bottom = insets.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
            val padding = PaddingValues(start = Space.l, end = Space.l, top = Space.s, bottom = bottom + Space.l)
            val checkout = state.checkout
            if (checkout != null) {
                CheckoutContent(checkout, state.balance, strings, actions, padding)
                return@Column
            }
            Header(state, strings, actions)
            state.notice?.let { Banner(strings.notice(it), strings.dismiss, actions.dismissNotice) }
            val slot = if (state.screen == Screen.SHOP) state.shop else state.cart
            val error = slot.error
            if (slot.data != null && error != null) Banner(strings.loadError(error), strings.retry, actions.retry)
            Refreshable(state.refreshing, strings, actions.refresh, Modifier.weight(1f)) {
                when (state.screen) {
                    Screen.SHOP -> ShopList(state, strings, actions, shopList, padding)
                    Screen.CART -> CartList(state, strings, actions, cartList, padding)
                }
            }
        }
    }
}

@Composable
private fun Header(state: RewardsState, strings: RewardsStrings, actions: RewardsActions) {
    val shop = state.screen == Screen.SHOP
    Column(Modifier.padding(horizontal = Space.l, vertical = Space.xs)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PokeButton(
                text = if (shop) "✕" else "‹ ${strings.back}",
                onClick = actions.back,
                kind = ButtonKind.PLAIN,
                spoken = if (shop) strings.close else strings.back,
            )
            if (shop) {
                PokeButton(
                    text = strings.cart(state.cartCount),
                    onClick = actions.openCart,
                    spoken = strings.openCart(state.cartCount),
                )
            }
        }
        PokeText(
            if (shop) strings.shopTitle else strings.cartTitle,
            Modifier.semantics { heading() },
            Type.title,
        )
    }
}

@Composable
private fun Banner(
    text: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier.padding(horizontal = Space.l, vertical = Space.xs),
) {
    Box(modifier) {
        PokeCard(Modifier.border(1.dp, colors.warning, Shapes.card).semantics { liveRegion = LiveRegionMode.Polite }) {
            PokeText(text, color = colors.warning)
            PokeButton(action, onAction, Modifier.align(Alignment.End), ButtonKind.PLAIN)
        }
    }
}

@Composable
private fun RefusalBanner(refusal: Refusal, strings: RewardsStrings, actions: RewardsActions) {
    val topUp = refusal.reason == RefusalReason.INSUFFICIENT_CREDIT
    Banner(
        strings.refusal(refusal),
        if (topUp) strings.topUp else strings.dismiss,
        if (topUp) actions.openTopup else actions.dismissRefusal,
        Modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Refreshable(
    refreshing: Boolean,
    strings: RewardsStrings,
    onRefresh: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val pull = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxWidth(),
        state = pull,
        indicator = {
            val visible = refreshing || pull.distanceFraction > 0f
            if (visible) {
                Spinner(
                    strings.loading,
                    Modifier.align(Alignment.TopCenter).padding(top = Space.xs)
                        .graphicsLayer { alpha = if (refreshing) 1f else pull.distanceFraction.coerceAtMost(1f) }
                        // Nền tròn để vòng quay không lẫn vào chữ bên dưới.
                        .background(colors.surface, CircleShape).border(1.dp, colors.outline, CircleShape)
                        .padding(Space.xs),
                )
            }
        },
    ) { content() }
}

/** Đang tải lần đầu hoặc lỗi khi chưa có gì để hiện. Vẫn cuộn được để kéo làm mới. */
private fun <T> LazyListScope.placeholder(slot: Loadable<T>, strings: RewardsStrings, actions: RewardsActions) {
    item {
        Column(
            Modifier.fillParentMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Space.m, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val error = slot.error
            if (error == null) {
                Spinner(strings.loading)
            } else {
                Message(strings.loadError(error))
                PokeButton(strings.retry, actions.retry, kind = ButtonKind.PRIMARY)
            }
        }
    }
}

@Composable
private fun Message(text: String) {
    PokeText(text, style = Type.body.copy(textAlign = TextAlign.Center), color = colors.muted)
}

@Composable
private fun ShopList(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    list: LazyListState,
    padding: PaddingValues,
) {
    val shop = state.shop.data
    LazyColumn(
        Modifier.fillMaxSize(),
        list,
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        if (shop == null) {
            placeholder(state.shop, strings, actions)
            return@LazyColumn
        }
        item { Wallet(state.balance, shop.discountPercent, strings, actions) }
        if (shop.items.isEmpty()) {
            item { Message(strings.emptyShop) }
        }
        items(shop.items, key = { it.id }) { reward ->
            RewardCard(reward, reward.id in state.pending, strings, actions)
        }
    }
}

@Composable
private fun CartList(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    list: LazyListState,
    padding: PaddingValues,
) {
    val cart = state.cart.data
    // Nút đổi quà nằm cuối danh sách: bị từ chối thì cuộn về đầu để thấy lý do.
    LaunchedEffect(state.refusal) {
        if (state.refusal != null) list.scrollToItem(0)
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        list,
        contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        // Nằm trong danh sách: chữ to hay tên dài thì vẫn cuộn được.
        state.refusal?.let { item(key = "refusal") { RefusalBanner(it, strings, actions) } }
        if (cart == null) {
            placeholder(state.cart, strings, actions)
            return@LazyColumn
        }
        item { Wallet(state.balance, cart.discountPercent, strings, actions) }
        if (cart.items.isEmpty()) {
            item { Message(strings.emptyCart) }
            return@LazyColumn
        }
        item { PokeText(strings.notReserved, style = Type.heading) }
        items(cart.items, key = { it.id }) { reward ->
            val marked = state.refusal?.takeIf { reward.id in it.rewardIds }?.reason
            RewardCard(reward, reward.id in state.pending, strings, actions, inCartScreen = true, marked = marked)
        }
        item { Totals(cart, state.canCheckout, strings, actions) }
    }
}

@Composable
private fun Wallet(balance: Int?, discountPercent: Int, strings: RewardsStrings, actions: RewardsActions) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.padding(end = Space.s)) {
            if (balance != null) PokeText(strings.balance(balance), style = Type.heading)
            if (discountPercent > 0) PokeText(strings.discount(discountPercent), color = colors.muted)
        }
        PokeButton(strings.topUp, actions.openTopup)
    }
}

@Composable
private fun Totals(cart: Cart, canCheckout: Boolean, strings: RewardsStrings, actions: RewardsActions) {
    PokeCard {
        PokeText(strings.total, style = Type.caption, color = colors.muted)
        PriceLabel(
            price = strings.credits(cart.totalFinalPrice),
            original = strings.credits(cart.totalPrice).takeIf { cart.totalPrice != cart.totalFinalPrice },
            spoken = strings.priceSpoken(cart.totalFinalPrice, cart.totalPrice),
        )
        if (cart.items.any { !it.redeemable }) PokeText(strings.excluded, style = Type.caption, color = colors.muted)
        PokeButton(
            strings.checkout,
            actions.checkout,
            Modifier.fillMaxWidth().padding(top = Space.m),
            ButtonKind.PRIMARY,
            enabled = canCheckout,
        )
    }
}

@Composable
private fun RewardCard(
    reward: Reward,
    pending: Boolean,
    strings: RewardsStrings,
    actions: RewardsActions,
    inCartScreen: Boolean = false,
    marked: RefusalReason? = null,
) {
    // Trong giỏ, món không đổi được thì ảnh mờ đi (kèm nhãn chữ).
    val dimmed = inCartScreen && !reward.redeemable
    PokeCard(highlighted = marked != null) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Màn hẹp hoặc chữ to: ảnh nằm trên, chữ được cả bề ngang.
            val stacked = maxWidth / LocalDensity.current.fontScale < 240.dp
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.m)) {
                    CardImage(reward, dimmed, Modifier.width(120.dp).align(Alignment.CenterHorizontally))
                    CardText(reward, pending, strings, actions, inCartScreen, marked)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                    CardImage(reward, dimmed, Modifier.width(96.dp))
                    CardText(reward, pending, strings, actions, inCartScreen, marked)
                }
            }
        }
    }
}

/** Khung theo tỉ lệ thẻ 600:825; ảnh (kể cả placeholder vuông) co vừa khung. */
@Composable
internal fun CardImage(reward: Reward, dimmed: Boolean, modifier: Modifier) {
    AsyncImage(
        model = reward.imageUrl,
        // Tên thẻ đã ở ngay bên cạnh.
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .aspectRatio(600f / 825f)
            .clip(Shapes.badge)
            .background(colors.outline)
            .alpha(if (dimmed) 0.35f else 1f),
    )
}

@Composable
private fun CardText(
    reward: Reward,
    pending: Boolean,
    strings: RewardsStrings,
    actions: RewardsActions,
    inCartScreen: Boolean,
    marked: RefusalReason?,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        PokeText(reward.name, style = Type.heading)
        PokeText(strings.rarity(reward.rarity), style = Type.caption, color = colors.muted)
        PriceLabel(
            price = strings.credits(reward.finalPrice),
            original = strings.credits(reward.price).takeIf { reward.price != reward.finalPrice },
            spoken = strings.priceSpoken(reward.finalPrice, reward.price),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.s),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            when (reward.status) {
                RewardStatus.OWNED -> Badge(strings.owned)
                RewardStatus.UNAVAILABLE -> Badge(strings.unavailable, colors.warning)
                RewardStatus.SOLD_OUT -> Badge(strings.soldOut, colors.warning)
                RewardStatus.AVAILABLE, RewardStatus.IN_CART ->
                    PokeText(strings.left(reward.stock), style = Type.caption, color = colors.muted)
            }
            if (reward.inCart && !inCartScreen) Badge(strings.inCart, colors.accent)
            if (marked != null) Badge(strings.marked(marked), colors.warning)
        }
        val button = Modifier.fillMaxWidth()
        if (reward.inCart) {
            PokeButton(
                text = if (pending) strings.updating else strings.remove,
                onClick = { actions.remove(reward.id) },
                modifier = button,
                enabled = !pending,
                spoken = strings.removeSpoken(reward.name).takeUnless { pending },
            )
        } else if (reward.available && !reward.owned) {
            PokeButton(
                text = if (pending) strings.updating else strings.add,
                onClick = { actions.add(reward.id) },
                modifier = button,
                kind = ButtonKind.PRIMARY,
                enabled = !pending,
                spoken = strings.addSpoken(reward.name).takeUnless { pending },
            )
        }
    }
}
