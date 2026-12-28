package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/** Trống hoặc lỗi khi chưa có gì để hiện: tiêu đề, một câu, nút thử lại. */
@Composable
internal fun StateMessage(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier.fillMaxWidth().padding(Space.xl).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(Space.s, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PokeText(title, style = Type.heading.copy(textAlign = TextAlign.Center))
        if (body != null) PokeText(body, style = Type.body.copy(textAlign = TextAlign.Center), color = colors.muted)
        if (action != null) {
            PokeButton(action, onAction, Modifier.padding(top = Space.s), ButtonKind.PRIMARY)
        }
    }
}
