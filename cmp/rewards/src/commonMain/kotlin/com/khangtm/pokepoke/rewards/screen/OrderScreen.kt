package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.Reward
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.BarScaffold
import com.khangtm.pokepoke.rewards.component.BottomBar
import com.khangtm.pokepoke.rewards.component.ItemList
import com.khangtm.pokepoke.rewards.component.NavBar
import com.khangtm.pokepoke.rewards.component.RewardRow
import com.khangtm.pokepoke.rewards.theme.Space

/**
 * Khung chung của các bước đổi quà: thanh trên, các món của đơn, thanh dưới. [notice] nằm trên danh sách.
 * [closes]: nút trên đóng cả trang.
 */
@Composable
internal fun ColumnScope.OrderScreen(
    title: String,
    items: List<Reward>,
    strings: RewardsStrings,
    actions: RewardsActions,
    bottomInset: Dp,
    closes: Boolean = false,
    backEnabled: Boolean = true,
    notice: (@Composable () -> Unit)? = null,
    bar: @Composable ColumnScope.() -> Unit,
) {
    NavBar(
        title,
        closes = closes,
        backSpoken = if (closes) strings.close else strings.back,
        onBack = actions.back,
        modifier = Modifier.pageWidth(),
        backEnabled = backEnabled,
        announce = true,
    )
    BarScaffold({ inline -> BottomBar(inline, bottomInset, bar) }, Modifier.fillMaxWidth().weight(1f)) { inlineBar ->
        LazyColumn(
            Modifier.pageWidth().fillMaxSize(),
            contentPadding = PaddingValues(
                start = Space.l,
                end = Space.l,
                top = Space.xs,
                bottom = if (inlineBar != null) bottomInset + Space.l else Space.l,
            ),
            verticalArrangement = Arrangement.spacedBy(Space.m),
        ) {
            if (notice != null) item { notice() }
            item { ItemList(items) { RewardRow(it, strings) } }
            if (inlineBar != null) item { inlineBar() }
        }
    }
}
