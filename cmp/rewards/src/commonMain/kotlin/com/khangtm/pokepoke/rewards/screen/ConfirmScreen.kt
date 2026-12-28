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
import com.khangtm.pokepoke.rewards.component.PokeText
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

@Composable
internal fun ColumnScope.ConfirmScreen(
    checkout: Checkout.Confirm,
    balance: Int?,
    strings: RewardsStrings,
    actions: RewardsActions,
    bottomInset: Dp,
) {
    val total = checkout.items.sumOf { it.finalPrice }
    OrderScreen(strings.confirmTitle, checkout.items, strings, actions, bottomInset) {
        AmountLine(strings.total, total, strings.totalSpoken(total, total), strong = true)
        val left = balance?.minus(total)
        if (left != null && left >= 0) AmountLine(strings.leftAfter, left, strings.leftAfterSpoken(left))
        PokeText(strings.confirmNote, Modifier.padding(top = Space.xs), Type.caption, colors.muted)
        PokeButton(
            strings.redeemFor(total),
            actions.confirm,
            Modifier.fillMaxWidth().padding(top = Space.s),
            ButtonKind.PRIMARY,
        )
    }
}
