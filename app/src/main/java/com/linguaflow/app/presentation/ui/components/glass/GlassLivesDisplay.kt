package com.linguaflow.app.presentation.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.domain.model.LivesState
import com.linguaflow.app.presentation.ui.theme.AuroraColors

/**
 * Glass-styled lives/hearts display component.
 * Shows current lives with animated hearts and regeneration timer.
 */
@Composable
fun GlassLivesDisplay(
    livesState: LivesState,
    modifier: Modifier = Modifier,
    showTimer: Boolean = true,
    compact: Boolean = false
) {
    val heartColor = AuroraColors.ErrorRed
    val emptyHeartColor = AuroraColors.TextSecondary.copy(alpha = 0.4f)
    
    // Pulse animation for low lives
    val infiniteTransition = rememberInfiniteTransition(label = "lives_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (livesState.currentLives <= 1 && !livesState.hasUnlimitedLives) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.03f)
                    )
                )
            )
            .padding(
                horizontal = if (compact) 8.dp else 12.dp,
                vertical = if (compact) 4.dp else 8.dp
            )
    ) {
        if (livesState.hasUnlimitedLives) {
            // Unlimited lives display
            UnlimitedLivesDisplay(compact = compact)
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Hearts row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.scale(pulseScale)
                ) {
                    repeat(livesState.maxLives) { index ->
                        val isFilled = index < livesState.currentLives
                        HeartIcon(
                            filled = isFilled,
                            heartColor = heartColor,
                            emptyColor = emptyHeartColor,
                            size = if (compact) 16 else 20
                        )
                    }
                }
                
                // Timer for next life
                if (showTimer && !livesState.isFull && livesState.timeUntilNextLife != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    TimerDisplay(
                        timeMs = livesState.timeUntilNextLife,
                        compact = compact
                    )
                }
            }
        }
    }
}

@Composable
private fun HeartIcon(
    filled: Boolean,
    heartColor: Color,
    emptyColor: Color,
    size: Int
) {
    val animatedColor by animateColorAsState(
        targetValue = if (filled) heartColor else emptyColor,
        animationSpec = tween(300),
        label = "heart_color"
    )
    
    val animatedScale by animateFloatAsState(
        targetValue = if (filled) 1f else 0.85f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "heart_scale"
    )
    
    Icon(
        imageVector = if (filled) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
        contentDescription = if (filled) "Leben vorhanden" else "Leben verloren",
        tint = animatedColor,
        modifier = Modifier
            .size(size.dp)
            .scale(animatedScale)
    )
}

@Composable
private fun UnlimitedLivesDisplay(compact: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = "Unbegrenzte Leben",
            tint = AuroraColors.NeonCyan,
            modifier = Modifier.size(if (compact) 16.dp else 20.dp)
        )
        Icon(
            imageVector = Icons.Default.AllInclusive,
            contentDescription = "Unbegrenzt",
            tint = AuroraColors.NeonCyan,
            modifier = Modifier.size(if (compact) 14.dp else 16.dp)
        )
    }
}

@Composable
private fun TimerDisplay(
    timeMs: Long,
    compact: Boolean
) {
    val minutes = (timeMs / 1000 / 60).toInt()
    val seconds = ((timeMs / 1000) % 60).toInt()
    val formattedTime = String.format("%02d:%02d", minutes, seconds)
    
    Text(
        text = formattedTime,
        color = AuroraColors.TextSecondary,
        fontSize = if (compact) 10.sp else 12.sp,
        fontWeight = FontWeight.Medium
    )
}

/**
 * Larger lives display for end-of-lesson or lives-empty screen.
 */
@Composable
fun GlassLivesCard(
    livesState: LivesState,
    onRefillClick: () -> Unit,
    onWatchAdClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            // Large hearts display
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(livesState.maxLives) { index ->
                    val isFilled = index < livesState.currentLives
                    HeartIcon(
                        filled = isFilled,
                        heartColor = AuroraColors.ErrorRed,
                        emptyColor = AuroraColors.TextSecondary.copy(alpha = 0.3f),
                        size = 32
                    )
                }
            }
            
            // Status text
            val statusText = when {
                livesState.hasUnlimitedLives -> "Unbegrenzte Leben aktiv!"
                livesState.currentLives == 0 -> "Keine Leben mehr!"
                livesState.isFull -> "Alle Leben voll"
                else -> "${livesState.currentLives} von ${livesState.maxLives} Leben"
            }
            
            Text(
                text = statusText,
                color = when {
                    livesState.currentLives == 0 -> AuroraColors.ErrorRed
                    livesState.currentLives <= 1 -> AuroraColors.WarningOrange
                    else -> AuroraColors.TextPrimary
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            // Timer if applicable
            if (!livesState.isFull && !livesState.hasUnlimitedLives && livesState.timeUntilNextLife != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Nächstes Leben in",
                        color = AuroraColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    
                    val minutes = (livesState.timeUntilNextLife / 1000 / 60).toInt()
                    val seconds = ((livesState.timeUntilNextLife / 1000) % 60).toInt()
                    
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        color = AuroraColors.NeonCyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Refill options
            if (livesState.currentLives < livesState.maxLives && !livesState.hasUnlimitedLives) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GlassOutlineButton(
                        text = "Werbung ansehen",
                        onClick = onWatchAdClick,
                        modifier = Modifier.weight(1f)
                    )
                    
                    GlassButton(
                        text = "Auffüllen",
                        onClick = onRefillClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
