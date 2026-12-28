package com.khangtm.pokepoke.rewards.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.rewards.theme.Space
import com.khangtm.pokepoke.rewards.theme.Type
import com.khangtm.pokepoke.rewards.theme.colors

/**
 * Một dòng của thanh dưới: nhãn bên trái, credit bên phải. [strong] cho dòng tổng. [action] đứng cạnh
 * nhãn (nút nạp credit).
 */
@Composable
internal fun AmountLine(
    label: String,
    amount: Int,
    spoken: String,
    strong: Boolean = false,
    original: Int? = null,
    action: (@Composable () -> Unit)? = null,
) {
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PokeText(
                label,
                // Số bên phải đã đọc kèm nhãn.
                Modifier.padding(end = Space.m).clearAndSetSemantics {},
                if (strong) Type.heading else Type.body,
                if (strong) colors.text else colors.muted,
            )
            action?.invoke()
        }
        // Chiếm phần còn lại của hàng: xuống dòng thì số vẫn nằm bên phải.
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            CreditAmount(amount, spoken, original = original)
        }
    }
}
