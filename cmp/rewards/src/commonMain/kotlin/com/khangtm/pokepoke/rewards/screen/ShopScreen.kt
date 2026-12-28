package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.RewardsState
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.GlyphButton
import com.khangtm.pokepoke.rewards.component.NavBar
import com.khangtm.pokepoke.rewards.component.Refreshable
import com.khangtm.pokepoke.rewards.component.RewardTile
import com.khangtm.pokepoke.rewards.component.StateMessage
import com.khangtm.pokepoke.rewards.component.TileRow
import com.khangtm.pokepoke.rewards.component.WalletRow
import com.khangtm.pokepoke.rewards.component.tileColumns
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.theme.Space

@Composable
internal fun ColumnScope.ShopScreen(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    list: LazyListState,
    bottomInset: Dp,
) {
    NavBar(strings.shopTitle, closes = true, strings.close, actions.back, Modifier.pageWidth()) {
        GlyphButton(Glyph.CART, strings.openCart(state.cartCount), actions.openCart, badge = state.cartCount)
    }
    ScreenBanners(state, state.shop, strings, actions)
    Refreshable(state.refreshing, strings.loading, actions.refresh, Modifier.pageWidth().weight(1f)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = tileColumns(maxWidth - Space.l * 2, LocalDensity.current.fontScale)
            val shop = state.shop.data
            LazyColumn(
                Modifier.fillMaxSize(),
                list,
                contentPadding = PaddingValues(
                    start = Space.l,
                    end = Space.l,
                    top = Space.xs,
                    bottom = bottomInset + Space.l,
                ),
                verticalArrangement = Arrangement.spacedBy(Space.m),
            ) {
                if (shop == null) {
                    loadState(state.shop, strings, actions)
                    return@LazyColumn
                }
                item { WalletRow(state.balance, shop.discountPercent, strings, actions.openTopup) }
                if (shop.items.isEmpty()) {
                    item { StateMessage(strings.emptyShopTitle, body = strings.emptyShopBody) }
                }
                items(shop.items.chunked(columns), key = { it.first().id }) { row ->
                    TileRow(row, columns) { reward, cell ->
                        RewardTile(
                            reward = reward,
                            pending = reward.id in state.pending,
                            strings = strings,
                            onAdd = { actions.add(reward.id) },
                            onRemove = { actions.remove(reward.id) },
                            modifier = cell,
                            wide = columns == 1,
                        )
                    }
                }
            }
        }
    }
}
