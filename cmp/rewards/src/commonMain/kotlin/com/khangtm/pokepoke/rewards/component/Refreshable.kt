package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.colors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Refreshable(
    refreshing: Boolean,
    label: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val pull = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = pull,
        contentAlignment = Alignment.TopCenter,
        indicator = {
            if (refreshing || pull.distanceFraction > 0f) {
                Box(
                    Modifier.align(Alignment.TopCenter).padding(top = Space.xs)
                        .graphicsLayer { alpha = if (refreshing) 1f else pull.distanceFraction.coerceAtMost(1f) }
                        // Nền tròn để vòng quay không lẫn vào chữ bên dưới.
                        .background(colors.surface, CircleShape).border(1.dp, colors.outline, CircleShape)
                        .padding(Space.s),
                ) {
                    Spinner(label)
                }
            }
        },
    ) { content() }
}
