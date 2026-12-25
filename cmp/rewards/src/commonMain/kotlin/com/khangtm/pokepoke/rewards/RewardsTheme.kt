package com.khangtm.pokepoke.rewards

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Mọi màu, hình, chữ, khoảng cách, kiểu nút của trang nằm ở file này: lần làm lại giao diện (tasks.md, C10)
// chỉ cần sửa ở đây. Giao diện trung tính giữa hai nền tảng: không ripple, không thành phần Material.

internal data class RewardsColors(
    val background: Color,
    val surface: Color,
    val text: Color,
    val muted: Color,
    val outline: Color,
    val accent: Color,
    val onAccent: Color,
    val warning: Color,
)

/** Màu nhấn theo `themeId` (api.md §20): sáng / tối. `null` hoặc lạ → mặc định. */
internal fun rewardsColors(dark: Boolean, themeId: String?): RewardsColors {
    val (light, night) = when (themeId) {
        "fire" -> 0xFFB3421A to 0xFFFF9B73
        "water" -> 0xFF0B6B9E to 0xFF6CC7F5
        "grass" -> 0xFF2E7031 to 0xFF86D489
        "electric" -> 0xFF7A5900 to 0xFFF6C945
        "psychic" -> 0xFFA8326E to 0xFFF590C1
        "dragon" -> 0xFF4B46A8 to 0xFFB0ABFF
        else -> 0xFF24558A to 0xFF8FBDF0
    }
    return if (dark) {
        RewardsColors(
            background = Color(0xFF0F1114), surface = Color(0xFF1A1D22), text = Color(0xFFF1F2F4),
            muted = Color(0xFFA9AFB8), outline = Color(0xFF333842), accent = Color(night),
            onAccent = Color(0xFF101216), warning = Color(0xFFFFB4A8),
        )
    } else {
        RewardsColors(
            background = Color(0xFFF4F5F7), surface = Color(0xFFFFFFFF), text = Color(0xFF15171A),
            muted = Color(0xFF565D66), outline = Color(0xFFD6D9DE), accent = Color(light),
            onAccent = Color(0xFFFFFFFF), warning = Color(0xFFA3261A),
        )
    }
}

internal object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
}

internal object Shapes {
    val card = RoundedCornerShape(16.dp)
    val button = RoundedCornerShape(12.dp)
    val badge = RoundedCornerShape(6.dp)
}

internal object Type {
    val title = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold)
    val heading = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 15.sp)
    val caption = TextStyle(fontSize = 13.sp)
    val button = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
}

private val LocalColors = staticCompositionLocalOf { rewardsColors(dark = false, themeId = null) }

internal val colors: RewardsColors
    @Composable get() = LocalColors.current

@Composable
internal fun RewardsTheme(dark: Boolean, themeId: String?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColors provides rewardsColors(dark, themeId), content = content)
}

@Composable
internal fun PokeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Type.body,
    color: Color = colors.text,
) {
    BasicText(text, modifier, style.copy(color = color))
}

internal enum class ButtonKind { PRIMARY, SECONDARY, PLAIN }

/** Nhấn thì mờ đi, không ripple. Cao tối thiểu 48 dp, chữ dài thì xuống dòng. */
@Composable
internal fun PokeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.SECONDARY,
    enabled: Boolean = true,
    spoken: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val (background, content) = when {
        kind == ButtonKind.PLAIN -> Color.Transparent to if (enabled) colors.accent else colors.muted
        !enabled -> colors.outline to colors.muted
        kind == ButtonKind.PRIMARY -> colors.accent to colors.onAccent
        else -> Color.Transparent to colors.accent
    }
    val border = if (kind == ButtonKind.SECONDARY && enabled) BorderStroke(1.dp, colors.accent) else null
    Box(
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .alpha(if (pressed) 0.6f else 1f)
            .clip(Shapes.button)
            .background(background)
            .then(if (border != null) Modifier.border(border, Shapes.button) else Modifier)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier)
            .padding(horizontal = Space.m, vertical = Space.s),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = Type.button.copy(color = content, textAlign = TextAlign.Center))
    }
}

@Composable
internal fun PokeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Viền chỉ để dễ thấy; chỗ dùng phải kèm chữ.
    val border = if (highlighted) Modifier.border(2.dp, colors.warning, Shapes.card) else Modifier
    Column(
        modifier.fillMaxWidth().then(border).clip(Shapes.card).background(colors.surface).padding(Space.m),
        content = content,
    )
}

/** Nhãn trạng thái: luôn có chữ, không chỉ dựa vào màu. */
@Composable
internal fun Badge(text: String, color: Color = colors.muted) {
    BasicText(
        text,
        Modifier.border(1.dp, color, Shapes.badge).padding(horizontal = Space.s, vertical = 2.dp),
        Type.caption.copy(color = color, fontWeight = FontWeight.SemiBold),
    )
}

/** Giá phải trả; có giảm giá thì kèm giá gốc gạch ngang. Trình đọc màn hình đọc [spoken]. */
@Composable
internal fun PriceLabel(price: String, original: String?, spoken: String, modifier: Modifier = Modifier) {
    FlowRow(modifier.clearAndSetSemantics { contentDescription = spoken }) {
        PokeText(price, Modifier.padding(end = Space.s), Type.heading)
        if (original != null) {
            PokeText(
                original,
                style = Type.body.copy(textDecoration = TextDecoration.LineThrough),
                color = colors.muted,
            )
        }
    }
}

@Composable
internal fun Spinner(label: String, modifier: Modifier = Modifier) {
    val angle by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
    )
    val color = colors.accent
    Canvas(modifier.size(28.dp).semantics { contentDescription = label }) {
        val stroke = 3.dp.toPx()
        drawArc(
            color = color,
            startAngle = angle,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
