package com.bgsb.sudoku.ui.components

import androidx.compose.foundation.Canvas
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
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val styles = remember(c) {
        Styles(
            given = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, color = c.fg),
            user = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Normal, color = c.accent),
            note = TextStyle(fontFamily = Bgsb.mono, fontWeight = FontWeight.Bold, color = c.note),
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
        drawRect(c.surface)
        for (i in 0 until rows * cols) {
            val r = i / cols
            val col = i % cols
            val data = cell(i)
            val tl = Offset(col * cw, r * ch)
            val fill = when (data.mark) {
                Mark.FOCUS -> c.accent.copy(alpha = 0.42f)
                Mark.SAME -> c.accent.copy(alpha = 0.22f)
                Mark.PEER -> c.fg.copy(alpha = if (c.dark) 0.07f else 0.06f)
                Mark.UNIT -> c.accent.copy(alpha = 0.14f)
                Mark.TARGET -> c.accent.copy(alpha = 0.5f)
                Mark.NONE -> Color.Transparent
            }
            if (fill != Color.Transparent) drawRect(fill, tl, Size(cw, ch))
            if (data.wrong && data.value != 0) drawRect(c.error.copy(alpha = 0.16f), tl, Size(cw, ch))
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
                        data.glow and b != 0 -> c.accent
                        else -> c.note
                    }
                    centered(measurer, d.toString(), styles.note.copy(color = color, fontSize = (ch * 0.22f).toSp()), o, small)
                    if (data.strike and b != 0) {
                        drawLine(c.error, Offset(o.x + small.width * 0.2f, o.y + small.height * 0.8f), Offset(o.x + small.width * 0.8f, o.y + small.height * 0.2f), strokeWidth = 2f)
                    }
                }
            }
            if (data.mark == Mark.TARGET) {
                val w = 3.dp.toPx()
                drawRect(c.accent, Offset(tl.x + w / 2, tl.y + w / 2), Size(cw - w, ch - w), style = Stroke(w))
            }
        }
        grid(c, rows, cols, cw, ch, thickEvery)
    }
}

private data class Styles(val given: TextStyle, val user: TextStyle, val note: TextStyle)

private fun DrawScope.centered(measurer: TextMeasurer, text: String, style: TextStyle, tl: Offset, box: Size) {
    val layout = measurer.measure(text, style)
    drawText(layout, topLeft = Offset(tl.x + (box.width - layout.size.width) / 2, tl.y + (box.height - layout.size.height) / 2))
}

private fun DrawScope.grid(c: Colors, rows: Int, cols: Int, cw: Float, ch: Float, thickEvery: Int) {
    val thin = 1f * density
    val thick = 2f * density
    val heavy = if (c.dark) c.fg.copy(alpha = 0.7f) else c.fg
    for (k in 1 until cols) {
        val strong = thickEvery > 0 && k % thickEvery == 0
        drawLine(if (strong) heavy else c.line, Offset(k * cw, 0f), Offset(k * cw, size.height), if (strong) thick else thin)
    }
    for (k in 1 until rows) {
        val strong = thickEvery > 0 && k % thickEvery == 0
        drawLine(if (strong) heavy else c.line, Offset(0f, k * ch), Offset(size.width, k * ch), if (strong) thick else thin)
    }
    drawRect(heavy, style = Stroke(thick * 1.5f))
}
