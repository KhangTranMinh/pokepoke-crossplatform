package com.khangtm.pokepoke.rewards

import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.component.tileColumns
import kotlin.test.Test
import kotlin.test.assertEquals

class TileColumnsTest {
    @Test
    fun `two columns on a phone and more when wide and one when very narrow or at large font`() {
        // Bề rộng đã trừ lề 16 dp hai bên.
        assertEquals(1, tileColumns(288.dp, 1f))
        assertEquals(2, tileColumns(328.dp, 1f))
        assertEquals(2, tileColumns(398.dp, 1f))
        assertEquals(4, tileColumns(608.dp, 1f))
        assertEquals(1, tileColumns(328.dp, 2f))
    }
}
