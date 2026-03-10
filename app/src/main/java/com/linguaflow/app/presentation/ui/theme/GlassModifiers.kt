package com.linguaflow.app.presentation.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Aurora Glass Design System - Modifiers
 * Reusable modifiers for glassmorphism effects.
 */

/**
 * Base glass card modifier with customizable parameters.
 * Creates a frosted glass effect with gradient background and border.
 */
fun Modifier.glassCard(
    cornerRadius: Dp = 20.dp,
    borderWidth: Dp = 1.dp,
    backgroundAlpha: Float = 0.1f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = backgroundAlpha + 0.05f),
                Color.White.copy(alpha = backgroundAlpha * 0.5f)
            )
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.1f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Elevated glass modifier for cards and dialogs.
 * Adds shadow and stronger glass effect.
 */
fun Modifier.elevatedGlass(
    cornerRadius: Dp = 24.dp
): Modifier = this
    .shadow(
        elevation = 20.dp,
        spotColor = Color.Black.copy(alpha = 0.25f),
        shape = RoundedCornerShape(cornerRadius)
    )
    .glassCard(
        cornerRadius = cornerRadius,
        backgroundAlpha = 0.15f
    )

/**
 * Subtle glass modifier for bottom navigation, input fields.
 * Lighter glass effect with thinner border.
 */
fun Modifier.subtleGlass(
    cornerRadius: Dp = 16.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(Color.White.copy(alpha = 0.05f))
    .border(
        width = 0.5.dp,
        color = Color.White.copy(alpha = 0.15f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Glass input field modifier.
 * Optimized for text inputs with appropriate padding-friendly shape.
 */
fun Modifier.glassInput(
    cornerRadius: Dp = 12.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(Color.White.copy(alpha = 0.08f))
    .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Glass chip/badge modifier.
 * For small UI elements like tags, badges.
 */
fun Modifier.glassChip(
    cornerRadius: Dp = 20.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(Color.White.copy(alpha = 0.1f))
    .border(
        width = 1.dp,
        color = Color.White.copy(alpha = 0.2f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Accent glass modifier with colored tint.
 * For highlighted cards or selected states.
 */
fun Modifier.accentGlass(
    accentColor: Color,
    cornerRadius: Dp = 20.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(accentColor.copy(alpha = 0.15f))
    .border(
        width = 1.dp,
        color = accentColor.copy(alpha = 0.4f),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Success state glass modifier (green tint).
 */
fun Modifier.successGlass(
    cornerRadius: Dp = 16.dp
): Modifier = accentGlass(
    accentColor = AuroraColors.AuroraGreen,
    cornerRadius = cornerRadius
)

/**
 * Error state glass modifier (coral/red tint).
 */
fun Modifier.errorGlass(
    cornerRadius: Dp = 16.dp
): Modifier = accentGlass(
    accentColor = AuroraColors.CoralPink,
    cornerRadius = cornerRadius
)

/**
 * Warning/streak glass modifier (orange tint).
 */
fun Modifier.streakGlass(
    cornerRadius: Dp = 20.dp
): Modifier = accentGlass(
    accentColor = AuroraColors.SunriseOrange,
    cornerRadius = cornerRadius
)

/**
 * Primary accent glass modifier (cyan tint).
 */
fun Modifier.primaryGlass(
    cornerRadius: Dp = 20.dp
): Modifier = accentGlass(
    accentColor = AuroraColors.NeonCyan,
    cornerRadius = cornerRadius
)

/**
 * Secondary accent glass modifier (purple tint).
 */
fun Modifier.secondaryGlass(
    cornerRadius: Dp = 20.dp
): Modifier = accentGlass(
    accentColor = AuroraColors.ElectricPurple,
    cornerRadius = cornerRadius
)
