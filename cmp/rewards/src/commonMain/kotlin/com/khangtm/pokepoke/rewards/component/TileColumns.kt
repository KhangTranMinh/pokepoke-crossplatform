package com.khangtm.pokepoke.rewards.component

import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space

/** Số cột của lưới theo bề rộng và cỡ chữ: điện thoại 2, rộng hơn thì nhiều hơn, rất hẹp hoặc chữ to thì 1. */
internal fun tileColumns(width: Dp, fontScale: Float): Int {
    val minTile = Sizes.minTile * fontScale.coerceIn(1f, 2f)
    return ((width + Space.m) / (minTile + Space.m)).toInt().coerceAtLeast(1)
}
