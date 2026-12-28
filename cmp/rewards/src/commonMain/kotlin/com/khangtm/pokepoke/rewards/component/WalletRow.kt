package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.icon.GlyphIcon
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Số dư, mức giảm của gói và nút nạp credit. */
@Composable
internal fun WalletRow(
    balance: Int?,
    discountPercent: Int,
    strings: RewardsStrings,
    onTopup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.padding(end = Space.s), verticalAlignment = Alignment.CenterVertically) {
            if (balance != null) GlyphIcon(Glyph.BALL, colors.gold, Modifier.padding(end = Space.s))
            Column {
                if (balance != null) {
                    PokeText(
                        "$balance",
                        Modifier.clearAndSetSemantics { contentDescription = strings.balance(balance) },
                        Type.balance,
                    )
                }
                if (discountPercent > 0) {
                    PokeText(strings.discount(discountPercent), style = Type.caption, color = colors.muted)
                }
            }
        }
        TonalPill(strings.topUp, onTopup)
    }
}
