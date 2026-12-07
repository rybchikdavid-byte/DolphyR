package com.dolphy.reborn.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    val config = LocalModConfig.current
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF07120E),
                        Color(0xFF060A12),
                        Color(0xFF120A16)
                    )
                )
            )
    ) {
        Blob(Color(0xFF1DE9B6), 380.dp, (-90).dp, (-140).dp, config.blur)
        Blob(Color(0xFF7C4DFF), 320.dp, 150.dp, 120.dp, config.blur)
        Blob(Color(0xFFFF4081), 300.dp, 30.dp, 560.dp, config.blur)
        Blob(Color(0xFF00B0FF), 260.dp, (-120).dp, 820.dp, config.blur)
    }
}

@Composable
private fun BoxScope.Blob(color: Color, size: Dp, x: Dp, y: Dp, blurRadius: Float) {
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.dp.toPx() }
    val base = Modifier
        .offset(x = x, y = y)
        .size(size)
        .background(color.copy(alpha = 0.28f), CircleShape)

    val decorated = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0f) {
        base.graphicsLayer {
            renderEffect = RenderEffect
                .createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        base
    }

    Box(decorated)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val config = LocalModConfig.current
    val shape = RoundedCornerShape(config.cornerRadius.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.04f + config.opacity * 0.10f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalModConfig.current
    val shape = RoundedCornerShape(config.cornerRadius.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.05f + config.opacity * 0.08f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}
