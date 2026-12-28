package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.Checkout
import com.khangtm.pokepoke.rewards.RewardsState
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.Screen
import com.khangtm.pokepoke.rewards.theme.colors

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
    Column(
        modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(insets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val bottom = insets.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding()
        when (val checkout = state.checkout) {
            is Checkout.Confirm -> ConfirmScreen(checkout, state.balance, strings, actions, bottom)
            is Checkout.Sending -> SendingScreen(checkout, state.balance, strings, actions, bottom)
            is Checkout.Unknown -> UnknownScreen(checkout, strings, actions, bottom)
            is Checkout.Done -> DoneScreen(checkout, state.balance, strings, actions, bottom)
            null -> when (state.screen) {
                Screen.SHOP -> ShopScreen(state, strings, actions, shopList, bottom)
                Screen.CART -> CartScreen(state, strings, actions, cartList, bottom)
            }
        }
    }
}
