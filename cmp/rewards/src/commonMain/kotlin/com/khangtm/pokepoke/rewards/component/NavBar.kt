package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.platform.LocalPagePlatform
import com.khangtm.pokepoke.rewards.platform.PagePlatform
import com.khangtm.pokepoke.rewards.theme.Sizes
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Thanh trên. Android: mũi tên, tiêu đề căn đầu. iOS: chevron ([backGlyph]), tiêu đề ở giữa. App chủ đẩy
 * trang vào stack điều hướng nên không có nút ✕.
 */
@Composable
internal fun NavBar(
    title: String,
    backSpoken: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
    announce: Boolean = false,
    trailing: @Composable () -> Unit = {},
) {
    val ios = LocalPagePlatform.current == PagePlatform.IOS
    val glyph = backGlyph(LocalPagePlatform.current)
    val bar = modifier.heightIn(min = Sizes.navBar).padding(horizontal = Space.xs)
    val back = @Composable { GlyphButton(glyph, backSpoken, onBack, enabled = backEnabled) }
    if (ios) {
        Box(bar, contentAlignment = Alignment.Center) {
            // Chừa đều hai bên để tiêu đề nằm đúng giữa, không đè lên nút.
            NavTitle(
                title,
                Type.navTitleCentred.copy(textAlign = TextAlign.Center),
                announce,
                Modifier.padding(horizontal = Sizes.touch + Space.s),
            )
            Box(Modifier.align(Alignment.CenterStart)) { back() }
            Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
        }
    } else {
        Row(bar, verticalAlignment = Alignment.CenterVertically) {
            back()
            NavTitle(title, Type.navTitle, announce, Modifier.weight(1f).padding(horizontal = Space.xs))
            trailing()
        }
    }
}

/** Nút đầu thanh trên, giống nhau ở mọi màn. */
internal fun backGlyph(platform: PagePlatform): Glyph =
    if (platform == PagePlatform.IOS) Glyph.CHEVRON else Glyph.ARROW

@Composable
private fun NavTitle(text: String, style: TextStyle, announce: Boolean, modifier: Modifier) {
    ClampedText(maxScale = 1.4f) {
        BasicText(
            text,
            modifier.semantics {
                heading()
                if (announce) liveRegion = LiveRegionMode.Polite
            },
            style.copy(color = colors.text),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
