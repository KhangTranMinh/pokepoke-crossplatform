package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Ảnh trên nền inset, co vừa khung và không cắt: cả ảnh thẻ 600 × 825 lẫn ảnh giữ chỗ vuông của server.
 * Đang tải, lỗi, không có URL: chỉ còn nền. Tên thẻ luôn ở ngay cạnh nên ảnh không cần chữ.
 */
@Composable
internal fun CardImage(url: String?, inner: Dp, modifier: Modifier = Modifier, dimmed: Boolean = false) {
    Box(modifier.background(colors.inset)) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().padding(inner).alpha(if (dimmed) 0.35f else 1f),
        )
    }
}
