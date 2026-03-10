package com.linguaflow.app.presentation.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Aurora Glass Color Scheme - Dark Blue Glassmorphism Theme
 */
private val AuroraColorScheme = darkColorScheme(
    // Primary - Neon Cyan
    primary = AuroraColors.NeonCyan,
    onPrimary = AuroraColors.DeepSpaceBlue,
    primaryContainer = AuroraColors.NeonCyan.copy(alpha = 0.2f),
    onPrimaryContainer = AuroraColors.NeonCyan,
    
    // Secondary - Electric Purple
    secondary = AuroraColors.ElectricPurple,
    onSecondary = AuroraColors.PureWhite,
    secondaryContainer = AuroraColors.ElectricPurple.copy(alpha = 0.2f),
    onSecondaryContainer = AuroraColors.ElectricPurple,
    
    // Tertiary - Aurora Green
    tertiary = AuroraColors.AuroraGreen,
    onTertiary = AuroraColors.DeepSpaceBlue,
    tertiaryContainer = AuroraColors.AuroraGreen.copy(alpha = 0.2f),
    onTertiaryContainer = AuroraColors.AuroraGreen,
    
    // Error - Coral Pink
    error = AuroraColors.CoralPink,
    onError = AuroraColors.DeepSpaceBlue,
    errorContainer = AuroraColors.CoralPink.copy(alpha = 0.2f),
    onErrorContainer = AuroraColors.CoralPink,
    
    // Background & Surface - Deep Space
    background = AuroraColors.DeepSpaceBlue,
    onBackground = AuroraColors.PureWhite,
    surface = AuroraColors.MidnightBlue,
    onSurface = AuroraColors.PureWhite,
    surfaceVariant = AuroraColors.CosmicBlue,
    onSurfaceVariant = AuroraColors.SoftWhite,
    
    // Outlines
    outline = AuroraColors.GlassBorder,
    outlineVariant = AuroraColors.GlassBorderSubtle,
    scrim = Color.Black.copy(alpha = 0.5f),
    
    // Inverse
    inverseSurface = AuroraColors.PureWhite,
    inverseOnSurface = AuroraColors.DeepSpaceBlue,
    inversePrimary = AuroraColors.NeonCyanDark
)

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Green90,
    onPrimaryContainer = Green10,
    
    secondary = Orange40,
    onSecondary = Color.White,
    secondaryContainer = Orange90,
    onSecondaryContainer = Orange10,
    
    tertiary = Blue40,
    onTertiary = Color.White,
    tertiaryContainer = Blue90,
    onTertiaryContainer = Blue10,
    
    error = Red40,
    onError = Color.White,
    errorContainer = Red90,
    onErrorContainer = Red10,
    
    background = Neutral99,
    onBackground = Neutral10,
    surface = Neutral99,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,
    
    outline = NeutralVariant50,
    outlineVariant = NeutralVariant80,
    scrim = Color.Black,
    
    inverseSurface = Neutral20,
    inverseOnSurface = Neutral95,
    inversePrimary = Green80
)

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    
    secondary = Orange80,
    onSecondary = Orange20,
    secondaryContainer = Orange30,
    onSecondaryContainer = Orange90,
    
    tertiary = Blue80,
    onTertiary = Blue20,
    tertiaryContainer = Blue30,
    onTertiaryContainer = Blue90,
    
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    
    background = Neutral10,
    onBackground = Neutral90,
    surface = Neutral10,
    onSurface = Neutral90,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,
    
    outline = NeutralVariant60,
    outlineVariant = NeutralVariant30,
    scrim = Color.Black,
    
    inverseSurface = Neutral90,
    inverseOnSurface = Neutral20,
    inversePrimary = Green40
)

/**
 * Main theme composable for LinguaFlow.
 * Uses Aurora Glass theme by default for the dark blue glassmorphism look.
 */
@Composable
fun LinguaFlowTheme(
    darkTheme: Boolean = true, // Default to Aurora dark theme
    useAuroraGlass: Boolean = true, // Use the glassmorphism theme
    dynamicColor: Boolean = false, // Disable dynamic colors by default for consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Use Aurora Glass theme for the glassmorphism look
        useAuroraGlass -> AuroraColorScheme
        
        // Fallback to dynamic colors if enabled
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        
        // Fallback to standard dark/light themes
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // For Aurora Glass: transparent status bar for immersive glassmorphism
            if (useAuroraGlass) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = AuroraColors.DeepSpaceBlue.toArgb()
                WindowCompat.setDecorFitsSystemWindows(window, false)
            } else {
                window.statusBarColor = colorScheme.surface.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme && !useAuroraGlass
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LinguaFlowTypography,
        shapes = LinguaFlowShapes,
        content = content
    )
}

/**
 * Convenience wrapper for Aurora Glass themed content
 */
@Composable
fun AuroraGlassTheme(
    content: @Composable () -> Unit
) {
    LinguaFlowTheme(
        darkTheme = true,
        useAuroraGlass = true,
        dynamicColor = false,
        content = content
    )
}
