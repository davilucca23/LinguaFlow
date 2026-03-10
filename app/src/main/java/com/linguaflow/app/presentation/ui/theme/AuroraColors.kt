package com.linguaflow.app.presentation.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Aurora Glass Design System - Color Palette
 * A modern glassmorphism dark blue theme for the LinguaFlow app.
 */
object AuroraColors {
    
    // ═══════════════════════════════════════════════════════════════
    // PRIMARY COLORS - Deep Blue Spectrum
    // ═══════════════════════════════════════════════════════════════
    val DeepSpaceBlue = Color(0xFF0A0E27)      // Haupthintergrund
    val MidnightBlue = Color(0xFF121638)       // Sekundärer Hintergrund
    val CosmicBlue = Color(0xFF1A1F4E)         // Erhöhte Flächen
    val RoyalBlue = Color(0xFF2D3A8C)          // Akzentflächen
    
    // ═══════════════════════════════════════════════════════════════
    // GLASS COLORS (mit Transparenz)
    // ═══════════════════════════════════════════════════════════════
    val GlassWhite = Color(0x1AFFFFFF)         // 10% Weiß - subtiles Glas
    val GlassFrost = Color(0x33FFFFFF)         // 20% Weiß - Frost-Effekt
    val GlassHighlight = Color(0x4DFFFFFF)     // 30% Weiß - Hover/Pressed
    val GlassBorder = Color(0x26FFFFFF)        // 15% Weiß - Ränder
    val GlassBorderLight = Color(0x40FFFFFF)   // 25% Weiß - Helle Ränder
    val GlassBorderSubtle = Color(0x1AFFFFFF)  // 10% Weiß - Subtile Ränder
    
    // ═══════════════════════════════════════════════════════════════
    // ACCENT COLORS - Leuchtende Akzente
    // ═══════════════════════════════════════════════════════════════
    val NeonCyan = Color(0xFF00D4FF)           // Primärer Akzent
    val NeonCyanDark = Color(0xFF00B4D8)       // Dunkleres Cyan
    val ElectricPurple = Color(0xFF8B5CF6)     // Sekundärer Akzent
    val ElectricPurpleLight = Color(0xFFA78BFA) // Helleres Purple
    val AuroraGreen = Color(0xFF10B981)        // Erfolg
    val CoralPink = Color(0xFFFF6B9D)          // Fehler/Warnung
    val SunriseOrange = Color(0xFFFF9F43)      // XP/Streak
    val SunriseRed = Color(0xFFFF6B6B)         // Streak Gradient End
    
    // ═══════════════════════════════════════════════════════════════
    // TEXT COLORS
    // ═══════════════════════════════════════════════════════════════
    val PureWhite = Color(0xFFFFFFFF)          // Primärer Text
    val SoftWhite = Color(0xE6FFFFFF)          // 90% - Sekundärer Text
    val MutedWhite = Color(0x99FFFFFF)         // 60% - Tertiärer Text
    val SubtleWhite = Color(0x4DFFFFFF)        // 30% - Deaktiviert
    
    // ═══════════════════════════════════════════════════════════════
    // GLOW COLORS (für Ambient Effects)
    // ═══════════════════════════════════════════════════════════════
    val PurpleGlow = Color(0x33667EEA)         // Sanftes Lila-Blau Glow
    val CyanGlow = Color(0x1A00D4FF)           // Sanftes Cyan Glow
    val GreenGlow = Color(0x1A10B981)          // Sanftes Grün Glow
    
    // ═══════════════════════════════════════════════════════════════
    // SEMANTIC ALIASES (für einfache Nutzung)
    // ═══════════════════════════════════════════════════════════════
    val TextPrimary = PureWhite
    val TextSecondary = MutedWhite
    val TextTertiary = SubtleWhite
    val SuccessGreen = AuroraGreen
    val ErrorRed = CoralPink
    val WarningOrange = SunriseOrange
    val CardBackground = CosmicBlue
    val SurfaceBackground = MidnightBlue
}

// Extension für Alpha-Anpassung
fun Color.withAlpha(alpha: Float): Color = this.copy(alpha = alpha)
