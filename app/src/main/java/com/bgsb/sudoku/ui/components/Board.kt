package com.bgsb.sudoku.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.bgsb.sudoku.engine.Sudoku
import com.bgsb.sudoku.ui.theme.Bgsb
import com.bgsb.sudoku.ui.theme.Colors
import com.bgsb.sudoku.ui.theme.LocalColors

enum class Mark { NONE, FOCUS, PEER, SAME, UNIT, TARGET }

val LocalBoardStyle = staticCompositionLocalOf { "classic" }

private data class Look(
    val bg: Color,
    val given: Color,
    val user: Color,
    val note: Color,
    val thin: Color?,
    val thick: Color,
    val ghost: Color? = null,
    val tiles: Boolean = false,
    val face: Color = Color.Transparent,
    val ledge: Color = Color.Transparent,
    val mark: Color? = null,
)

private fun look(style: String, c: Colors): Look {
    val heavy = if (c.dark) c.fg.copy(alpha = 0.7f) else c.fg
    return when (style) {
        "screen" -> Look(
            bg = Color(0xFF0D0E0F), given = c.lcd, user = Color(0xFFECEAE4), note = if (c.note == c.fgDim) Color(0xFF8A877F) else c.note,
            thin = c.lcd.copy(alpha = 0.12f), thick = c.lcd.copy(alpha = 0.5f), ghost = c.lcd.copy(alpha = 0.06f), mark = c.lcd,
        )
        "blueprint" -> Look(
            bg = Color(0xFF1F4E8C), given = Color.White, user = Color(0xFFFFD84D), note = if (c.note == c.fgDim) Color.White.copy(alpha = 0.65f) else c.note,
            thin = Color.White.copy(alpha = 0.22f), thick = Color.White.copy(alpha = 0.9f), mark = Color(0xFFFFD84D),
        )
        "tiles" -> Look(
            bg = if (c.dark) Color(0xFF050505) else c.surface3, given = c.fg, user = c.accent, note = c.note,
            thin = null, thick = heavy, tiles = true, face = if (c.dark) c.surface2 else c.surface, ledge = if (c.dark) Color.Black else c.line,
        )
        "minimal" -> Look(bg = c.surface, given = c.fg, user = c.accent, note = c.note, thin = null, thick = heavy.copy(alpha = 0.55f))
        else -> Look(bg = c.surface, given = c.fg, user = c.accent, note = c.note, thin = c.line, thick = heavy)
    }
}

data class Cell(
    val value: Int,
    val notes: Int = 0,
    val given: Boolean = true,
    val wrong: Boolean = false,
    val mark: Mark = Mark.NONE,
    val strike: Int = 0,
    val glow: Int = 0,
)

@Composable
fun Board(
    rows: Int,
    cols: Int,
    cell: (Int) -> Cell,
    modifier: Modifier = Modifier,
    thickEvery: Int = 3,
    onTap: ((Int) -> Unit)? = null,
) {
    val c = LocalColors.current
    val style = LocalBoardStyle.current
    val lk = remember(c, style) { look(style, c) }
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val styles = remember(lk) {
        Styles(
            given = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, color = lk.given),
            user = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Normal, color = lk.user),
            note = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, color = lk.note),
        )
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(cols.toFloat() / rows)
            .then(
                if (onTap != null) Modifier.pointerInput(rows, cols) {
                    detectTapGestures { p ->
                        val cw = size.width / cols.toFloat()
                        val ch = size.height / rows.toFloat()
                        val col = (p.x / cw).toInt().coerceIn(0, cols - 1)
                        val row = (p.y / ch).toInt().coerceIn(0, rows - 1)
                        onTap(row * cols + col)
                    }
                } else Modifier
            )
    ) {
        val cw = size.width / cols
        val ch = size.height / rows
        drawRect(lk.bg)
        for (i in 0 until rows * cols) {
            val r = i / cols
            val col = i % cols
            val data = cell(i)
            val tl = Offset(col * cw, r * ch)
            val gap = 1.5.dp.toPx()
            val left = if (thickEvery > 0 && col % thickEvery == 0) gap * 2 else gap
            val top = if (thickEvery > 0 && r % thickEvery == 0) gap * 2 else gap
            val tileAt = Offset(tl.x + left, tl.y + top)
            val tileSize = Size(cw - left - gap, ch - top - gap - 2.dp.toPx())
            val radius = CornerRadius(4.dp.toPx())
            val paint: (Color) -> Unit = { color ->
                if (lk.tiles) drawRoundRect(color, tileAt, tileSize, radius) else drawRect(color, tl, Size(cw, ch))
            }
            if (lk.tiles) {
                drawRoundRect(lk.ledge, tileAt, Size(tileSize.width, tileSize.height + 2.dp.toPx()), radius)
                drawRoundRect(lk.face, tileAt, tileSize, radius)
            } else if (lk.ghost != null && data.value == 0 && data.notes == 0) {
                centered(measurer, "8", styles.given.copy(color = lk.ghost, fontSize = (ch * 0.56f).toSp()), tl, Size(cw, ch))
            }
            val hi = lk.mark ?: c.accent
            val fill = when (data.mark) {
                Mark.FOCUS -> hi.copy(alpha = 0.42f)
                Mark.SAME -> hi.copy(alpha = 0.22f)
                Mark.PEER -> (lk.mark ?: c.fg).copy(alpha = if (lk.mark != null || c.dark) 0.08f else 0.06f)
                Mark.UNIT -> hi.copy(alpha = 0.14f)
                Mark.TARGET -> hi.copy(alpha = 0.5f)
                Mark.NONE -> Color.Transparent
            }
            if (fill != Color.Transparent) paint(fill)
            if (data.wrong && data.value != 0) paint(c.error.copy(alpha = if (lk.mark != null) 0.3f else 0.16f))
            if (data.value != 0) {
                val style = when {
                    data.wrong -> styles.user.copy(color = c.error)
                    data.given -> styles.given
                    else -> styles.user
                }.copy(fontSize = (ch * 0.56f).toSp())
                centered(measurer, data.value.toString(), style, tl, Size(cw, ch))
            } else if (data.notes != 0) {
                val small = Size(cw / 3, ch / 3)
                for (d in 1..9) {
                    val b = Sudoku.bit(d)
                    if (data.notes and b == 0) continue
                    val o = Offset(tl.x + ((d - 1) % 3) * small.width, tl.y + ((d - 1) / 3) * small.height)
                    val color = when {
                        data.strike and b != 0 -> c.error
                        data.glow and b != 0 -> hi
                        else -> lk.note
                    }
                    centered(measurer, d.toString(), styles.note.copy(color = color, fontSize = (ch * 0.22f).toSp()), o, small)
                    if (data.strike and b != 0) {
                        drawLine(c.error, Offset(o.x + small.width * 0.2f, o.y + small.height * 0.8f), Offset(o.x + small.width * 0.8f, o.y + small.height * 0.2f), strokeWidth = 2f)
                    }
                }
            }
            if (data.mark == Mark.TARGET) {
                val w = 3.dp.toPx()
                drawRect(hi, Offset(tl.x + w / 2, tl.y + w / 2), Size(cw - w, ch - w), style = Stroke(w))
            }
        }
        if (!lk.tiles) grid(lk, rows, cols, cw, ch, thickEvery) else drawRect(lk.thick, style = Stroke(3f * density))
    }
}

private data class Styles(val given: TextStyle, val user: TextStyle, val note: TextStyle)

private fun DrawScope.centered(measurer: TextMeasurer, text: String, style: TextStyle, tl: Offset, box: Size) {
    val layout = measurer.measure(text, style)
    drawText(layout, topLeft = Offset(tl.x + (box.width - layout.size.width) / 2, tl.y + (box.height - layout.size.height) / 2))
}

private fun DrawScope.grid(lk: Look, rows: Int, cols: Int, cw: Float, ch: Float, thickEvery: Int) {
    val thin = 1f * density
    val thick = 2f * density
    for (k in 1 until cols) {
        val strong = thickEvery > 0 && k % thickEvery == 0
        val color = if (strong) lk.thick else lk.thin ?: continue
        drawLine(color, Offset(k * cw, 0f), Offset(k * cw, size.height), if (strong) thick else thin)
    }
    for (k in 1 until rows) {
        val strong = thickEvery > 0 && k % thickEvery == 0
        val color = if (strong) lk.thick else lk.thin ?: continue
        drawLine(color, Offset(0f, k * ch), Offset(size.width, k * ch), if (strong) thick else thin)
    }
    drawRect(lk.thick, style = Stroke(thick * 1.5f))
}
