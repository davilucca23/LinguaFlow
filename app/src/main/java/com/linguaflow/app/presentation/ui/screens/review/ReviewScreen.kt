package com.linguaflow.app.presentation.ui.screens.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import com.linguaflow.app.presentation.ui.components.glass.GlassButton
import com.linguaflow.app.presentation.ui.theme.glassCard
import com.linguaflow.app.presentation.ui.theme.primaryGlass

/**
 * Review screen with Aurora Glass design for spaced repetition vocabulary review.
 */
@Composable
fun ReviewScreen(
    onStartReview: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Demo review data
    val reviewSets = listOf(
        ReviewSet("1", "Grundlagen - Begrüßungen", 25, 8, 0.68f),
        ReviewSet("2", "Familie & Freunde", 18, 5, 0.72f),
        ReviewSet("3", "Zahlen 1-20", 20, 12, 0.40f),
        ReviewSet("4", "Essen & Trinken", 30, 0, 1f),
        ReviewSet("5", "Farben", 15, 15, 0f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = AuroraGradients.AuroraBackground)
    ) {
        // Ambient glows
        ReviewAmbientGlows()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Text(
                    text = "Wiederholen",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = AuroraColors.PureWhite,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Summary Card
            item {
                GlassSummaryCard(
                    totalWords = reviewSets.sumOf { it.wordsToReview },
                    onStartAllReview = { onStartReview("all") }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Themen-Wiederholung",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AuroraColors.PureWhite
                )
            }

            items(reviewSets) { reviewSet ->
                GlassReviewSetCard(
                    reviewSet = reviewSet,
                    onClick = { onStartReview(reviewSet.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tip Card with glass effect
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassCard()
                ) {
                    // Purple accent overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        AuroraColors.ElectricPurple.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )
                    
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "💡 Tipp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AuroraColors.NeonCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Regelmäßiges Wiederholen stärkt dein Langzeitgedächtnis. " +
                                    "Versuche jeden Tag mindestens 10 Minuten zu üben!",
                            style = MaterialTheme.typography.bodySmall,
                            color = AuroraColors.SoftWhite
                        )
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun ReviewAmbientGlows() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Purple glow top-right
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopEnd)
                .blur(130.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
        
        // Cyan glow bottom-left
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomStart)
                .blur(120.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.NeonCyan.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun GlassSummaryCard(
    totalWords: Int,
    onStartAllReview: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .primaryGlass()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            brush = AuroraGradients.CyanGradient,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = AuroraColors.DeepSpaceBlue,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "$totalWords Wörter",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.PureWhite
                    )
                    Text(
                        text = "bereit zur Wiederholung",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AuroraColors.SoftWhite
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            GlassButton(
                onClick = onStartAllReview,
                text = "▶ Alle wiederholen",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GlassReviewSetCard(
    reviewSet: ReviewSet,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reviewSet.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = AuroraColors.PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${reviewSet.wordsToReview} von ${reviewSet.totalWords} Wörtern",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraColors.SoftWhite
                    )
                }
                
                // Mastery percentage badge
                val masteryColor = when {
                    reviewSet.masteryPercentage >= 0.8f -> AuroraColors.AuroraGreen
                    reviewSet.masteryPercentage >= 0.5f -> AuroraColors.SunriseOrange
                    else -> AuroraColors.CoralPink
                }
                
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    masteryColor,
                                    masteryColor.copy(alpha = 0.7f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(reviewSet.masteryPercentage * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.DeepSpaceBlue
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Progress bar with Aurora styling
            val progressColor = when {
                reviewSet.masteryPercentage >= 0.8f -> AuroraColors.AuroraGreen
                reviewSet.masteryPercentage >= 0.5f -> AuroraColors.SunriseOrange
                else -> AuroraColors.CoralPink
            }
            
            LinearProgressIndicator(
                progress = { reviewSet.masteryPercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = progressColor,
                trackColor = AuroraColors.GlassWhite,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

/**
 * Data class for a review set.
 */
private data class ReviewSet(
    val id: String,
    val title: String,
    val totalWords: Int,
    val wordsToReview: Int,
    val masteryPercentage: Float
)
