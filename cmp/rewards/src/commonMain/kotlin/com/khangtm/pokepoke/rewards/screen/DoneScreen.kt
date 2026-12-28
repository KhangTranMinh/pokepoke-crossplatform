package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.Checkout
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.component.AmountLine
import com.khangtm.pokepoke.rewards.component.ButtonKind
import com.khangtm.pokepoke.rewards.component.PokeButton
import com.khangtm.pokepoke.rewards.theme.Space

@Composable
internal fun ColumnScope.DoneScreen(
    checkout: Checkout.Done,
    balance: Int?,
    strings: RewardsStrings,
    actions: RewardsActions,
    bottomInset: Dp,
) {
    val total = checkout.totalFinalPrice
    OrderScreen(strings.doneTitle, checkout.cards, strings, actions, bottomInset) {
        AmountLine(strings.spentLabel, total, strings.spent(total), strong = true)
        if (balance != null) AmountLine(strings.balanceLabel, balance, strings.balance(balance))
        PokeButton(
            strings.done,
            actions.finishCheckout,
            Modifier.fillMaxWidth().padding(top = Space.s),
            ButtonKind.PRIMARY,
        )
    }
}
