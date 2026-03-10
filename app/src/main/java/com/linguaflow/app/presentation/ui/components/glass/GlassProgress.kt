package com.linguaflow.app.presentation.ui.components.glass

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients

/**
 * Circular progress ring with animated fill.
 */
@Composable
fun GlassProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = AuroraColors.GlassWhite,
    progressBrush: Brush = AuroraGradients.CyanGradient
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1000, easing = EaseOutCubic),
        label = "progressAnimation"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val sweepAngle = 360f * animatedProgress
            val strokePx = strokeWidth.toPx()
            
            // Background track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            
            // Progress arc
            drawArc(
                brush = progressBrush,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        
        Text(
            text = "${(animatedProgress * 100).toInt()}%",
            color = AuroraColors.NeonCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

/**
 * Linear progress bar with gradient.
 */
@Composable
fun GlassProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    trackColor: Color = AuroraColors.GlassWhite,
    progressBrush: Brush = AuroraGradients.CyanGradient
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = EaseOutCubic),
        label = "progressAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(progressBrush)
        )
    }
}

/**
 * Streak badge with fire effect.
 */
@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val animatedStreak by animateIntAsState(
        targetValue = streakDays,
        animationSpec = tween(500),
        label = "streakAnimation"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isActive) AuroraColors.SunriseOrange.copy(alpha = 0.15f)
                else AuroraColors.MutedWhite.copy(alpha = 0.1f)
            )
            .border(
                width = 1.dp,
                color = if (isActive) AuroraColors.SunriseOrange.copy(alpha = 0.4f)
                       else AuroraColors.MutedWhite.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "🔥",
            fontSize = 16.sp
        )
        Text(
            text = "$animatedStreak",
            color = if (isActive) AuroraColors.SunriseOrange else AuroraColors.MutedWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

/**
 * XP badge with star icon.
 */
@Composable
fun XpBadge(
    xp: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val animatedXp by animateIntAsState(
        targetValue = xp,
        animationSpec = tween(500),
        label = "xpAnimation"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AuroraColors.AuroraGreen.copy(alpha = 0.15f))
            .border(
                width = 1.dp,
                color = AuroraColors.AuroraGreen.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "XP",
            tint = AuroraColors.AuroraGreen,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (showLabel) "$animatedXp XP" else "$animatedXp",
            color = AuroraColors.AuroraGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

/**
 * Generic stat badge with customizable color.
 */
@Composable
fun StatBadge(
    icon: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = AuroraColors.NeonCyan
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.3f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = icon, fontSize = 18.sp)
        Text(
            text = value,
            color = accentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            color = AuroraColors.MutedWhite,
            fontSize = 12.sp
        )
    }
}
