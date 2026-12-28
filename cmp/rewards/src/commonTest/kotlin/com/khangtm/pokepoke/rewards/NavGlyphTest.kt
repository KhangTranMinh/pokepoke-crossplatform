package com.khangtm.pokepoke.rewards

import com.khangtm.pokepoke.rewards.component.backGlyph
import com.khangtm.pokepoke.rewards.icon.Glyph
import com.khangtm.pokepoke.rewards.platform.PagePlatform
import kotlin.test.Test
import kotlin.test.assertEquals

class NavGlyphTest {
    @Test
    fun `android shows an arrow and ios a chevron`() {
        assertEquals(Glyph.ARROW, backGlyph(PagePlatform.ANDROID))
        assertEquals(Glyph.CHEVRON, backGlyph(PagePlatform.IOS))
    }
}
