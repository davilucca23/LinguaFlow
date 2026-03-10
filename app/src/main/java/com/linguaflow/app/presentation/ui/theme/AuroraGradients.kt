package com.linguaflow.app.presentation.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Aurora Glass Design System - Gradients
 * Predefined gradients for consistent glassmorphism effects.
 */
object AuroraGradients {
    
    // ═══════════════════════════════════════════════════════════════
    // BACKGROUND GRADIENTS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * Main background gradient for all screens.
     */
    val AuroraBackground = Brush.verticalGradient(
        colors = listOf(
            AuroraColors.DeepSpaceBlue,
            AuroraColors.MidnightBlue,
            Color(0xFF0F1535)
        )
    )
    
    /**
     * Radial glow effect for ambient lighting.
     */
    val CosmicGlow = Brush.radialGradient(
        colors = listOf(
            AuroraColors.PurpleGlow,
            Color.Transparent
        )
    )
    
    /**
     * Purple glow for top-left ambient effect.
     */
    val PurpleAmbient = Brush.radialGradient(
        colors = listOf(
            AuroraColors.ElectricPurple.copy(alpha = 0.15f),
            Color.Transparent
        )
    )
    
    /**
     * Cyan glow for bottom-right ambient effect.
     */
    val CyanAmbient = Brush.radialGradient(
        colors = listOf(
            AuroraColors.NeonCyan.copy(alpha = 0.1f),
            Color.Transparent
        )
    )
    
    // ═══════════════════════════════════════════════════════════════
    // GLASS GRADIENTS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * Standard glass surface gradient (top to bottom fade).
     */
    val GlassGradient = Brush.linearGradient(
        colors = listOf(
            Color(0x33FFFFFF),
            Color(0x0DFFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(0f, Float.POSITIVE_INFINITY)
    )
    
    /**
     * Glass border gradient (brighter at top).
     */
    val GlassBorderGradient = Brush.linearGradient(
        colors = listOf(
            Color(0x40FFFFFF),
            Color(0x1AFFFFFF)
        ),
        start = Offset(0f, 0f),
        end = Offset(0f, Float.POSITIVE_INFINITY)
    )
    
    /**
     * Subtle glass for input fields and secondary elements.
     */
    val SubtleGlassGradient = Brush.linearGradient(
        colors = listOf(
            Color(0x1AFFFFFF),
            Color(0x0DFFFFFF)
        )
    )
    
    // ═══════════════════════════════════════════════════════════════
    // ACCENT GRADIENTS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * Primary cyan gradient for main action buttons.
     */
    val CyanGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.NeonCyan,
            AuroraColors.NeonCyanDark
        )
    )
    
    /**
     * Purple gradient for secondary accents.
     */
    val PurpleGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.ElectricPurple,
            AuroraColors.ElectricPurpleLight
        )
    )
    
    /**
     * Cyan to Purple gradient for avatar backgrounds and special highlights.
     */
    val CyanPurpleGradient = Brush.linearGradient(
        colors = listOf(
            AuroraColors.NeonCyan,
            AuroraColors.ElectricPurple
        )
    )
    
    /**
     * Green gradient for success states.
     */
    val GreenGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.AuroraGreen,
            Color(0xFF34D399)
        )
    )
    
    /**
     * Fire gradient for streaks and XP.
     */
    val FireGradient = Brush.verticalGradient(
        colors = listOf(
            AuroraColors.SunriseOrange,
            AuroraColors.SunriseRed
        )
    )
    
    /**
     * Error/warning gradient.
     */
    val CoralGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.CoralPink,
            Color(0xFFFF8FAB)
        )
    )
    
    // ═══════════════════════════════════════════════════════════════
    // PROGRESS GRADIENTS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * Progress bar gradient.
     */
    val ProgressGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.NeonCyan,
            AuroraColors.ElectricPurple
        )
    )
    
    /**
     * XP progress gradient.
     */
    val XpGradient = Brush.horizontalGradient(
        colors = listOf(
            AuroraColors.AuroraGreen,
            AuroraColors.NeonCyan
        )
    )
}
