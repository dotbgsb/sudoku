package com.bgsb.sudoku.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bgsb.sudoku.audio.Sfx
import com.bgsb.sudoku.ui.theme.Bgsb
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

val LocalFeedback = staticCompositionLocalOf<(Sfx) -> Unit> { {} }

@Composable
fun Txt(
    text: String,
    style: TextStyle = Type.body,
    color: Color = LocalColors.current.fg,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(text = text, style = style, color = color, modifier = modifier, textAlign = align, maxLines = maxLines)
}

enum class KeyStyle { KEY, PAD, ACCENT, GHOST, SIGNAL }

@Composable
fun Key(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.KEY,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    sfx: Sfx? = Sfx.TAP,
    led: Boolean? = null,
    content: @Composable BoxScope.(ink: Color) -> Unit,
) {
    val c = LocalColors.current
    val feedback = LocalFeedback.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val (face, ledge, ink) = when (style) {
        KeyStyle.KEY -> Triple(c.key, c.keyShadow, c.keyInk)
        KeyStyle.PAD -> Triple(c.pad, c.padShadow, c.padInk)
        KeyStyle.ACCENT -> Triple(c.accent, c.accentDeep.copy(alpha = 1f).darken(), c.onAccent)
        KeyStyle.GHOST -> Triple(Color.Transparent, Color.Transparent, c.fg)
        KeyStyle.SIGNAL -> Triple(c.error, c.error.darken(), Bgsb.white)
    }
    val drop by animateDpAsState(if (pressed && enabled) Bgsb.press - 1.dp else 0.dp, tween(70), label = "press")
    val alpha by animateFloatAsState(if (enabled) 1f else 0.35f, label = "enabled")
    val shape = RoundedCornerShape(Bgsb.keyRadius)
    Box(
        modifier
            .heightIn(min = height)
            .clickable(source, null, enabled = enabled, role = Role.Button) {
                sfx?.let(feedback)
                onClick()
            }
            .drawBehind {
                if (style != KeyStyle.GHOST) {
                    drawRoundRect(
                        ledge.copy(alpha = alpha),
                        topLeft = Offset(0f, Bgsb.press.toPx()),
                        size = Size(size.width, size.height - Bgsb.press.toPx()),
                        cornerRadius = CornerRadius(Bgsb.keyRadius.toPx()),
                    )
                }
            }
            .padding(bottom = Bgsb.press),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = drop)
                .clip(shape)
                .background(face.copy(alpha = if (face.alpha == 0f) 0f else alpha))
                .then(if (style == KeyStyle.GHOST) Modifier.border(Bgsb.frame, c.line.copy(alpha = alpha), shape) else Modifier)
        )
        Box(
            Modifier
                .heightIn(min = height - Bgsb.press)
                .offset(y = drop)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            content(ink.copy(alpha = alpha))
        }
        if (led != null) {
            Led(led, Modifier.align(Alignment.TopStart).offset(x = 7.dp, y = 7.dp + drop))
        }
    }
}

@Composable
fun TextKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.KEY,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    led: Boolean? = null,
    sfx: Sfx? = Sfx.TAP,
) {
    Key(onClick, modifier, style, enabled, height, sfx, led) { ink ->
        BasicText(
            label.uppercase(),
            style = Type.key.copy(color = ink),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = Type.key.fontSize, stepSize = 0.5.sp),
        )
    }
}

fun Color.darken(f: Float = 0.55f) = Color(red * f, green * f, blue * f, alpha)

@Composable
fun Led(on: Boolean, modifier: Modifier = Modifier, color: Color = LocalColors.current.accent) {
    Box(
        modifier
            .size(7.dp)
            .drawBehind {
                if (on) drawCircle(color.copy(alpha = 0.35f), radius = size.minDimension)
            }
            .clip(CircleShape)
            .background(if (on) color else color.copy(alpha = 0.18f))
    )
}

@Composable
fun Frame(
    modifier: Modifier = Modifier,
    head: String? = null,
    headAccent: String? = null,
    frameColor: Color = LocalColors.current.frame,
    shadowColor: Color = LocalColors.current.shadow,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalColors.current
    Box(
        modifier
            .padding(end = Bgsb.drop, bottom = Bgsb.drop)
            .drawBehind {
                val d = Bgsb.drop.toPx()
                drawRect(shadowColor, topLeft = Offset(d, d), size = size)
            }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(c.surface)
                .border(Bgsb.frame, frameColor, RectangleShape)
                .padding(Bgsb.frame)
        ) {
            if (head != null || headAccent != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Bgsb.black)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    head?.let { Txt(it.uppercase(), Type.kicker.copy(fontWeight = null), Color(0xFF8A8985)) }
                    headAccent?.let { Txt("// ${it.uppercase()}", Type.kicker, c.lcd) }
                }
            }
            Column(Modifier.padding(padding), content = content)
        }
    }
}

@Composable
fun SectionTitle(num: String, title: String, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Txt(num, Type.kicker, c.accent)
        Spacer(Modifier.width(8.dp))
        Txt(title.uppercase(), Type.kicker, c.fg)
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .weight(1f)
                .height(Bgsb.frame)
                .background(c.fg)
        )
    }
}

enum class TagStyle { INK, ACCENT, OUTLINE, SIGNAL, LIME }

@Composable
fun Tag(text: String, style: TagStyle = TagStyle.INK, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    val (bg, fg) = when (style) {
        TagStyle.INK -> c.fg to c.surface
        TagStyle.ACCENT -> c.accent to c.onAccent
        TagStyle.OUTLINE -> Color.Transparent to c.fg
        TagStyle.SIGNAL -> c.error to Bgsb.white
        TagStyle.LIME -> Bgsb.lime to Bgsb.black
    }
    Box(
        modifier
            .background(bg)
            .then(if (style == TagStyle.OUTLINE) Modifier.border(Bgsb.frame, c.fg) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Txt(text.uppercase(), Type.kicker.copy(letterSpacing = Type.kicker.letterSpacing * 0.5f), fg)
    }
}

@Composable
fun Dashed(modifier: Modifier = Modifier) {
    val c = LocalColors.current
    Canvas(
        modifier
            .fillMaxWidth()
            .height(Bgsb.frame)
    ) {
        val dash = 7.dp.toPx()
        val gap = 5.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawRect(c.line, Offset(x, 0f), Size(minOf(dash, size.width - x), size.height))
            x += dash + gap
        }
    }
}

@Composable
fun Meter(value: Int, total: Int, modifier: Modifier = Modifier, segments: Int = 10) {
    val c = LocalColors.current
    val lit = if (total <= 0) 0 else ((value.coerceAtMost(total).toFloat() / total) * segments).toInt()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(segments) {
            Box(
                Modifier
                    .size(width = 14.dp, height = 8.dp)
                    .background(if (it < lit) c.accent else c.surface3)
            )
        }
    }
}

@Composable
fun Toggle(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalColors.current
    val feedback = LocalFeedback.current
    val x by animateDpAsState(if (checked) 22.dp else 0.dp, tween(180), label = "toggle")
    Box(
        modifier
            .size(width = 46.dp, height = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) c.accent else c.surface3)
            .clickable(role = Role.Switch) {
                feedback(Sfx.TAP)
                onChange(!checked)
            }
            .padding(3.dp)
    ) {
        Box(
            Modifier
                .offset(x = x)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (checked) c.onAccent else c.fg)
        )
    }
}

@Composable
fun Lcd(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0D0E0F))
            .border(3.dp, Bgsb.black, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

private val segments = mapOf(
    'a' to floatArrayOf(9f, 2f, 57f, 2f, 46f, 13f, 20f, 13f),
    'b' to floatArrayOf(59f, 5f, 59f, 47f, 53f, 52f, 48f, 46f, 48f, 15f),
    'c' to floatArrayOf(53f, 52f, 59f, 56f, 59f, 95f, 48f, 85f, 48f, 58f),
    'd' to floatArrayOf(9f, 98f, 57f, 98f, 46f, 87f, 20f, 87f),
    'e' to floatArrayOf(13f, 52f, 7f, 56f, 7f, 95f, 18f, 85f, 18f, 58f),
    'f' to floatArrayOf(7f, 5f, 7f, 47f, 13f, 52f, 18f, 46f, 18f, 15f),
    'g' to floatArrayOf(14f, 50f, 20f, 44f, 46f, 44f, 52f, 50f, 46f, 56f, 20f, 56f),
)

private val digitSegments = mapOf(
    '0' to "abcdef", '1' to "bc", '2' to "abged", '3' to "abgcd", '4' to "fgbc",
    '5' to "afgcd", '6' to "afgedc", '7' to "abc", '8' to "abcdefg", '9' to "abcdfg", '-' to "g", ' ' to "",
)

@Composable
fun SevenSeg(text: String, height: Dp, modifier: Modifier = Modifier, on: Color = LocalColors.current.lcd, off: Color = LocalColors.current.lcdOff) {
    val glyphs = text.toList()
    val width = glyphs.sumOf { if (it == ':') 18 else 70 }.toFloat()
    Canvas(modifier.size(width = height * (width / 100f), height = height)) {
        val k = size.height / 100f
        var x = 0f
        for (ch in glyphs) {
            if (ch == ':') {
                drawCircle(on, 5f * k, Offset((x + 8f) * k, 32f * k))
                drawCircle(on, 5f * k, Offset((x + 8f) * k, 68f * k))
                x += 18f
                continue
            }
            val lit = digitSegments[ch] ?: ""
            for ((name, pts) in segments) {
                val p = Path()
                p.moveTo((x + pts[0]) * k, pts[1] * k)
                for (i in 2 until pts.size step 2) p.lineTo((x + pts[i]) * k, pts[i + 1] * k)
                p.close()
                drawPath(p, if (name in lit) on else off)
            }
            x += 70f
        }
    }
}

fun Modifier.hardShadow(color: Color, offset: Dp = Bgsb.drop): Modifier = this
    .padding(end = offset, bottom = offset)
    .drawBehind {
        val d = offset.toPx()
        drawRect(color, topLeft = Offset(d, d), size = size)
    }
