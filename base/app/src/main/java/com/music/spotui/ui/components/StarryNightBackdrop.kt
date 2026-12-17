package com.music.spotui.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

private data class Star(val x: Float, val y: Float, val r: Float, val phase: Float, val speed: Float)

@Composable
fun StarryNightBackdrop(modifier: Modifier = Modifier) {
    val stars = remember {
        List(80) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                r = 0.8f + Random.nextFloat() * 1.6f,
                phase = Random.nextFloat() * 6.28f,
                speed = 0.4f + Random.nextFloat() * 0.8f,
            )
        }
    }
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { n -> t = (n / 1_000_000_000f) }
        }
    }
    Spacer(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val brush = Brush.verticalGradient(
                    listOf(Color(0xFF0A1422), Color(0xFF152238), Color(0xFF0B1020))
                )
                onDrawBehind {
                    drawRect(brush)
                    stars.forEach { s ->
                        val a = (0.35f + 0.55f * ((sin(t * s.speed + s.phase) + 1f) / 2f)).coerceIn(0.2f, 0.95f)
                        drawCircle(
                            color = Color(0xFFE6D9A8).copy(alpha = a),
                            radius = s.r,
                            center = Offset(s.x * size.width, s.y * size.height),
                        )
                    }
                }
            }
    )
}
