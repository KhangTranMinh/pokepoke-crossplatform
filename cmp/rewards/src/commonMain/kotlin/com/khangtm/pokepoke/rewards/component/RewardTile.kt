package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.Reward
import com.khangtm.pokepoke.rewards.RewardStatus
import com.khangtm.pokepoke.rewards.RewardsStrings
import com.khangtm.pokepoke.rewards.status
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Một ô của kho: ảnh và độ hiếm, tên, giá, tình trạng, nút nằm ở đáy. */
@Composable
internal fun RewardTile(
    reward: Reward,
    pending: Boolean,
    strings: RewardsStrings,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    /** Một cột: khung ảnh dẹt lại để ô không cao quá màn, và ô cao theo nội dung. */
    wide: Boolean = false,
) {
    Column(modifier.testTag("reward-${reward.id}").cardSurface().padding(1.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(if (wide) 1.5f else 1f)) {
            CardImage(reward.imageUrl, Space.s, Modifier.matchParentSize())
            RarityChip(reward.rarity, strings, Modifier.align(Alignment.TopStart).padding(Space.s))
        }
        // Nhiều cột: phần chữ lấp đầy ô để nút nằm đáy. Một cột: chiều cao không giới hạn, không dùng weight.
        val fill = if (wide) Modifier else Modifier.weight(1f)
        Column(
            fill.fillMaxWidth().padding(start = Space.m, end = Space.m, top = 10.dp, bottom = Space.s),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            val named = "${reward.name}, ${strings.rarity(reward.rarity)}"
            PokeText(reward.name, Modifier.semantics { contentDescription = named }, Type.heading)
            CreditAmount(reward.finalPrice, strings.priceSpoken(reward.finalPrice, reward.price), original = reward.price)
            when (reward.status) {
                RewardStatus.SOLD_OUT -> PokeText(strings.soldOut, style = Type.caption, color = colors.error)
                RewardStatus.UNAVAILABLE -> PokeText(strings.unavailable, style = Type.caption, color = colors.error)
                // Nút "Đã sở hữu" đã nói; chỉ ghi khi nút là "Bỏ ra".
                RewardStatus.OWNED ->
                    if (reward.inCart) PokeText(strings.owned, style = Type.caption, color = colors.muted)
                RewardStatus.AVAILABLE, RewardStatus.IN_CART ->
                    PokeText(strings.left(reward.stock), style = Type.caption, color = colors.muted)
            }
            if (!wide) Spacer(Modifier.weight(1f))
            val button = Modifier.fillMaxWidth().padding(top = Space.xs)
            when {
                reward.inCart -> PokeButton(
                    text = if (pending) strings.updating else strings.remove,
                    onClick = onRemove,
                    modifier = button,
                    enabled = !pending,
                    spoken = strings.removeSpoken(reward.name).takeUnless { pending },
                )
                reward.owned -> PokeButton(strings.owned, {}, button, enabled = false)
                reward.available -> PokeButton(
                    text = if (pending) strings.updating else strings.add,
                    onClick = onAdd,
                    modifier = button,
                    kind = ButtonKind.PRIMARY,
                    enabled = !pending,
                    spoken = strings.addSpoken(reward.name).takeUnless { pending },
                )
            }
        }
    }
}
