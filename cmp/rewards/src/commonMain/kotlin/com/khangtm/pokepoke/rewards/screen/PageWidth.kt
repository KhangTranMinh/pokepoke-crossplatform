package com.khangtm.pokepoke.rewards.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.theme.Sizes

/** Trên màn rộng nội dung không giãn quá [Sizes.content]; nơi đặt phải căn giữa. */
internal fun Modifier.pageWidth(): Modifier = widthIn(max = Sizes.content).fillMaxWidth()
