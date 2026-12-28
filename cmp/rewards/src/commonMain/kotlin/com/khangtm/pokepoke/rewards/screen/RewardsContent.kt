package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.khangtm.pokepoke.rewards.Checkout
import com.khangtm.pokepoke.rewards.LIBRARY_VERSION
import com.khangtm.pokepoke.rewards.RewardsState
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.Screen
import com.khangtm.pokepoke.rewards.component.LocalPinnedBar
import com.khangtm.pokepoke.rewards.component.PageBadge
import com.khangtm.pokepoke.rewards.platform.LocalPagePlatform
import com.khangtm.pokepoke.rewards.platform.PagePlatform
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Giao diện không giữ state: vẽ đúng [state]. Nhãn công nghệ vẽ một lần ở đây, trên mọi màn.
 * [insets], [tappable] là tham số để test giả lập được thanh hệ thống.
 */
@Composable
internal fun RewardsContent(
    state: RewardsState,
    strings: RewardsStrings,
    actions: RewardsActions,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false,
    insets: WindowInsets = WindowInsets.safeDrawing,
    tappable: WindowInsets = WindowInsets.tappableElement,
) {
    // Giữ ở đây để từ giỏ về kho vẫn đúng chỗ đang cuộn.
    val shopList = rememberLazyListState()
    val cartList = rememberLazyListState()
    val pinnedBar = remember { mutableIntStateOf(0) }
    // Android: thanh nút chiếm cả inset dưới; thanh cử chỉ và iOS thì không.
    val buttons = LocalPagePlatform.current == PagePlatform.ANDROID && tappable.getBottom(LocalDensity.current) > 0
    Box(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalPinnedBar provides pinnedBar) {
            Column(
                Modifier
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
        if (showBadge) PageBadge("CMP $LIBRARY_VERSION", insets, buttons) { pinnedBar.intValue }
    }
}
