package com.bgsb.sudoku.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bgsb.sudoku.ui.theme.Bgsb
import com.bgsb.sudoku.ui.theme.LocalColors
import com.bgsb.sudoku.ui.theme.Type

@Composable
fun Timer(seconds: Long, style: String, progress: Float, height: Dp = 28.dp) {
    val text = clock(seconds)
    when (style) {
        "mono" -> MonoTimer(text, height)
        "flipclock" -> FlipTimer(text, height)
        "nixie" -> NixieTimer(text, height)
        "bar" -> BarTimer(progress, height)
        else -> Lcd { SevenSeg(text, height) }
    }
}

@Composable
private fun MonoTimer(text: String, height: Dp) {
    val c = LocalColors.current
    Txt(text, Type.key.copy(fontSize = (height.value * 0.85f).sp, letterSpacing = 0.08.sp, fontWeight = FontWeight.Bold), c.fg, Modifier.padding(horizontal = 6.dp))
}

@Composable
private fun FlipTimer(text: String, height: Dp) {
    val card = height + 14.dp
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        text.forEach { ch ->
            if (ch == ':') {
                Column(Modifier.padding(horizontal = 2.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(2) { Box(Modifier.size(4.dp).background(LocalColors.current.fg)) }
                }
            } else {
                Box(
                    Modifier
                        .size(width = card * 0.68f, height = card)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF1A1A1A)),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        ch,
                        transitionSpec = { slideInVertically(tween(220)) { -it / 2 } togetherWith slideOutVertically(tween(220)) { it / 2 } },
                        label = "flip",
                    ) { d ->
                        Txt(d.toString(), TextStyle(fontFamily = Bgsb.display, fontSize = (height.value * 0.95f).sp), Color(0xFFF3EFE4))
                    }
                    Box(Modifier.fillMaxWidth().height(1.5.dp).background(Color.Black))
                }
            }
        }
    }
}

@Composable
private fun NixieTimer(text: String, height: Dp) {
    val glow = Color(0xFFFF9A3C)
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF140A04))
            .border(3.dp, Bgsb.black, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(
            text,
            TextStyle(
                fontSize = (height.value * 1.15f).sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 2.sp,
                shadow = Shadow(Color(0xFFFF6A00), Offset.Zero, 22f),
            ),
            glow,
        )
    }
}

@Composable
private fun BarTimer(progress: Float, height: Dp) {
    val c = LocalColors.current
    Box(
        Modifier
            .width(120.dp)
            .height(height * 0.6f)
            .clip(RoundedCornerShape(4.dp))
            .background(c.surface3)
            .border(2.dp, c.frame, RoundedCornerShape(4.dp)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(c.accent)
        )
    }
}
