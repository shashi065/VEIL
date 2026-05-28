package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPink

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    glowColor: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "border_glow")
    val glowAnimationAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val finalBorderColor = if (glowColor != null) glowColor.copy(alpha = glowAnimationAlpha) else borderColor

    Box(
        modifier = modifier
            .shadowGlow(glowColor, cornerRadius, glowAnimationAlpha)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.05f),
                        Color.White.copy(alpha = 0.01f)
                    )
                )
            )
            .border(
                width = borderWidth,
                color = finalBorderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(14.dp)
    ) {
        Column {
            content()
        }
    }
}

fun Modifier.shadowGlow(
    color: Color?,
    borderRadius: Dp,
    alpha: Float
): Modifier = this.then(
    if (color != null) {
        this.drawBehind {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha * 0.25f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.width * 0.85f
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(borderRadius.toPx(), borderRadius.toPx())
            )
        }
    } else Modifier
)
