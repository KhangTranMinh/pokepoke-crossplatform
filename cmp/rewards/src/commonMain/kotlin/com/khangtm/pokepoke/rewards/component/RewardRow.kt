package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.Reward
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.theme.Shapes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Một dòng của giỏ hoặc của đơn: ảnh nhỏ, tên, giá, nhãn tình trạng ([status]), nút ở cuối ([trailing]).
 * [marked]: món làm đơn bị từ chối, có viền (kèm chữ trong [status]).
 */
@Composable
internal fun RewardRow(
    reward: Reward,
    strings: RewardsStrings,
    modifier: Modifier = Modifier,
    original: Int? = null,
    status: List<String> = emptyList(),
    dimmed: Boolean = false,
    marked: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .then(if (marked) Modifier.border(2.dp, colors.error, Shapes.card) else Modifier)
            .padding(start = Space.m, end = if (trailing == null) Space.m else Space.xs, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(Space.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CardImage(reward.imageUrl, 3.dp, Modifier.size(width = 52.dp, height = 70.dp).clip(Shapes.thumbnail), dimmed)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val named = "${reward.name}, ${strings.rarity(reward.rarity)}"
            PokeText(reward.name, Modifier.semantics { contentDescription = named }, Type.heading)
            CreditAmount(
                reward.finalPrice,
                strings.priceSpoken(reward.finalPrice, original ?: reward.finalPrice),
                original = original,
            )
            for (label in status) PokeText(label, style = Type.caption, color = colors.error)
        }
        trailing?.invoke()
    }
}
