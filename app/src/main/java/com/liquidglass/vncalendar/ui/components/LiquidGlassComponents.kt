package com.liquidglass.vncalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LiquidAmbientBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val baseGradient = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF050814), Color(0xFF0B1633), Color(0xFF081024)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE2F0FF), Color(0xFFEEEAFF), Color(0xFFE0F7FA)))
    }

    Box(modifier = modifier.fillMaxSize().background(baseGradient)) {
        Box(
            modifier = Modifier
                .size(310.dp)
                .offset(x = (-75).dp, y = (-45).dp)
                .blur(100.dp)
                .background(if (isDark) Color(0xFF2563EB).copy(alpha = 0.50f) else Color(0xFF38BDF8).copy(alpha = 0.45f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(290.dp)
                .align(Alignment.CenterEnd)
                .offset(x = 95.dp, y = (-40).dp)
                .blur(105.dp)
                .background(if (isDark) Color(0xFF7C3AED).copy(alpha = 0.42f) else Color(0xFFA78BFA).copy(alpha = 0.38f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-40).dp, y = 95.dp)
                .blur(110.dp)
                .background(if (isDark) Color(0xFF06B6D4).copy(alpha = 0.36f) else Color(0xFF2DD4BF).copy(alpha = 0.36f), CircleShape)
        )
        content()
    }
}

@Composable
fun LiquidGlassCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 30.dp,
    contentPadding: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceBrush = if (isDark) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f)),
            start = Offset.Zero, end = Offset(900f, 900f)
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.40f)),
            start = Offset.Zero, end = Offset(900f, 900f)
        )
    }
    val specularBorder = if (isDark) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.25f)),
            start = Offset.Zero, end = Offset(800f, 800f)
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.80f)),
            start = Offset.Zero, end = Offset(800f, 800f)
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isDark) 18.dp else 10.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.12f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.12f)
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(width = 1.dp, brush = specularBorder, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(50)
    val bg = when {
        accentColor != null -> accentColor.copy(alpha = if (isDark) 0.28f else 0.20f)
        isDark -> Color.White.copy(alpha = 0.13f)
        else -> Color.White.copy(alpha = 0.70f)
    }
    val borderColor = when {
        accentColor != null -> accentColor.copy(alpha = 0.58f)
        isDark -> Color.White.copy(alpha = 0.28f)
        else -> Color.White.copy(alpha = 0.88f)
    }

    val clickableModifier = if (onClick != null) {
        modifier.clip(shape).clickable(onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Box(
        modifier = clickableModifier
            .background(bg)
            .border(width = 0.8.dp, color = borderColor, shape = shape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}
