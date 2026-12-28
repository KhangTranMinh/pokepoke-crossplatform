package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.Checkout
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.AmountLine
import com.khangtm.pokepoke.rewards.component.PokeText
import com.khangtm.pokepoke.rewards.component.Spinner
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Đang gửi: không lùi được, không đóng được. */
@Composable
internal fun ColumnScope.SendingScreen(
    checkout: Checkout.Sending,
    balance: Int?,
    strings: RewardsStrings,
    actions: RewardsActions,
    bottomInset: Dp,
) {
    val items = checkout.order.items
    val total = items.sumOf { it.finalPrice }
    OrderScreen(strings.sendingTitle, items, strings, actions, bottomInset, backEnabled = false) {
        AmountLine(strings.total, total, strings.totalSpoken(total, total), strong = true)
        if (balance != null) AmountLine(strings.balanceLabel, balance, strings.balance(balance))
        Column(Modifier.fillMaxWidth().padding(top = Space.m), horizontalAlignment = Alignment.CenterHorizontally) {
            Spinner(strings.sendingTitle)
            PokeText(
                strings.sendingNote,
                Modifier.padding(top = Space.s),
                Type.body.copy(textAlign = TextAlign.Center),
                colors.muted,
            )
        }
    }
}
