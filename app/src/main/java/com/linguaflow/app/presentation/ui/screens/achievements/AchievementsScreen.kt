package com.linguaflow.app.presentation.ui.screens.achievements

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.domain.model.Achievement
import com.linguaflow.app.domain.model.AchievementTier
import com.linguaflow.app.domain.model.AchievementType
import com.linguaflow.app.presentation.ui.components.glass.AuroraScaffold
import com.linguaflow.app.presentation.ui.components.glass.GlassCard
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Sample achievements for display
    val achievements = remember { generateSampleAchievements() }
    val unlockedCount = achievements.count { it.unlockedAt != null }
    val totalCount = achievements.size
    
    AuroraScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Erfolge",
                        color = AuroraColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Zurück",
                            tint = AuroraColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Progress header
            item {
                AchievementProgressHeader(
                    unlockedCount = unlockedCount,
                    totalCount = totalCount
                )
            }
            
            // Group achievements by category
            val groupedAchievements = achievements.groupBy { it.type.category }
            
            groupedAchievements.forEach { (category, categoryAchievements) ->
                item {
                    CategoryHeader(category = category)
                }
                
                items(categoryAchievements) { achievement ->
                    AchievementCard(achievement = achievement)
                }
            }
        }
    }
}

@Composable
private fun AchievementProgressHeader(
    unlockedCount: Int,
    totalCount: Int
) {
    val progress = unlockedCount.toFloat() / totalCount
    
    GlassCard {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏆",
                    fontSize = 32.sp
                )
                Column {
                    Text(
                        text = "$unlockedCount / $totalCount",
                        color = AuroraColors.NeonCyan,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Erfolge freigeschaltet",
                        color = AuroraColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
            
            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(AuroraColors.CardBackground)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    AuroraColors.NeonCyan,
                                    AuroraColors.ElectricPurple
                                )
                            )
                        )
                )
            }
            
            Text(
                text = "${(progress * 100).toInt()}% abgeschlossen",
                color = AuroraColors.TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CategoryHeader(category: String) {
    val emoji = when (category) {
        "Streak" -> "🔥"
        "Experience" -> "⭐"
        "Lessons" -> "📚"
        "Vocabulary" -> "📝"
        "Time" -> "⏰"
        "Special" -> "✨"
        else -> "🎯"
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 20.sp
        )
        Text(
            text = category,
            color = AuroraColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AchievementCard(
    achievement: Achievement
) {
    val isUnlocked = achievement.unlockedAt != null
    val tierColor = getTierColor(achievement.tier)
    
    // Subtle pulse animation for recently unlocked
    val infiniteTransition = rememberInfiniteTransition(label = "achievement_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (isUnlocked) {
                    Modifier.border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                tierColor.copy(alpha = glowAlpha),
                                tierColor.copy(alpha = glowAlpha * 0.5f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else Modifier
            )
            .background(
                color = if (isUnlocked) 
                    AuroraColors.CardBackground 
                else 
                    AuroraColors.CardBackground.copy(alpha = 0.5f)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.alpha(if (isUnlocked) 1f else 0.6f)
        ) {
            // Achievement icon/badge
            AchievementBadge(
                achievement = achievement,
                isUnlocked = isUnlocked,
                tierColor = tierColor
            )
            
            // Achievement details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = achievement.title,
                        color = if (isUnlocked) AuroraColors.TextPrimary else AuroraColors.TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    // Tier badge
                    TierBadge(tier = achievement.tier, isUnlocked = isUnlocked)
                }
                
                Text(
                    text = achievement.description,
                    color = AuroraColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                
                // Progress bar if not unlocked
                if (!isUnlocked && achievement.progress > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(AuroraColors.DeepSpaceBlue)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(achievement.progress)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(tierColor.copy(alpha = 0.7f))
                            )
                        }
                        Text(
                            text = "${(achievement.progress * 100).toInt()}%",
                            color = AuroraColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            
            // XP bonus
            if (isUnlocked) {
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "+${achievement.tier.xpBonus}",
                        color = AuroraColors.NeonCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "XP",
                        color = AuroraColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementBadge(
    achievement: Achievement,
    isUnlocked: Boolean,
    tierColor: Color
) {
    val scale by animateFloatAsState(
        targetValue = if (isUnlocked) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "badge_scale"
    )
    
    Box(
        modifier = Modifier
            .size(56.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(
                brush = if (isUnlocked) {
                    Brush.radialGradient(
                        colors = listOf(
                            tierColor.copy(alpha = 0.3f),
                            tierColor.copy(alpha = 0.1f)
                        )
                    )
                } else {
                    Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.TextSecondary.copy(alpha = 0.2f),
                            AuroraColors.TextSecondary.copy(alpha = 0.05f)
                        )
                    )
                }
            )
            .border(2.dp, if (isUnlocked) tierColor else AuroraColors.TextSecondary.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isUnlocked) {
            Text(
                text = achievement.type.iconEmoji,
                fontSize = 24.sp
            )
        } else {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Gesperrt",
                tint = AuroraColors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun TierBadge(
    tier: AchievementTier,
    isUnlocked: Boolean
) {
    val tierColor = getTierColor(tier)
    
    Text(
        text = tier.displayName,
        color = if (isUnlocked) tierColor else AuroraColors.TextSecondary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isUnlocked) 
                    tierColor.copy(alpha = 0.15f) 
                else 
                    AuroraColors.TextSecondary.copy(alpha = 0.1f)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

private fun getTierColor(tier: AchievementTier): Color {
    return when (tier) {
        AchievementTier.BRONZE -> Color(0xFFCD7F32)
        AchievementTier.SILVER -> Color(0xFFC0C0C0)
        AchievementTier.GOLD -> Color(0xFFFFD700)
        AchievementTier.PLATINUM -> Color(0xFFE5E4E2)
        AchievementTier.DIAMOND -> AuroraColors.NeonCyan
    }
}

private fun generateSampleAchievements(): List<Achievement> {
    return listOf(
        // Streak achievements
        Achievement(
            id = "streak_3",
            type = AchievementType.STREAK_3,
            title = "3-Tage-Serie",
            description = "Lerne 3 Tage in Folge",
            iconUrl = "",
            unlockedAt = java.time.LocalDateTime.now(),
            progress = 1f,
            tier = AchievementTier.BRONZE
        ),
        Achievement(
            id = "streak_7",
            type = AchievementType.STREAK_7,
            title = "Wochenserie",
            description = "Lerne 7 Tage in Folge",
            iconUrl = "",
            unlockedAt = null,
            progress = 0.57f,
            tier = AchievementTier.SILVER
        ),
        Achievement(
            id = "streak_30",
            type = AchievementType.STREAK_30,
            title = "Monatsserie",
            description = "Lerne 30 Tage in Folge",
            iconUrl = "",
            unlockedAt = null,
            progress = 0.13f,
            tier = AchievementTier.GOLD
        ),
        // XP achievements
        Achievement(
            id = "xp_100",
            type = AchievementType.XP_100,
            title = "100 XP",
            description = "Sammle insgesamt 100 XP",
            iconUrl = "",
            unlockedAt = java.time.LocalDateTime.now(),
            progress = 1f,
            tier = AchievementTier.BRONZE
        ),
        Achievement(
            id = "xp_1000",
            type = AchievementType.XP_1000,
            title = "1000 XP",
            description = "Sammle insgesamt 1000 XP",
            iconUrl = "",
            unlockedAt = null,
            progress = 0.35f,
            tier = AchievementTier.SILVER
        ),
        // Lesson achievements
        Achievement(
            id = "first_lesson",
            type = AchievementType.FIRST_LESSON,
            title = "Erste Lektion",
            description = "Schließe deine erste Lektion ab",
            iconUrl = "",
            unlockedAt = java.time.LocalDateTime.now(),
            progress = 1f,
            tier = AchievementTier.BRONZE
        ),
        Achievement(
            id = "perfect_lesson",
            type = AchievementType.PERFECT_LESSON,
            title = "Perfekt!",
            description = "Schließe eine Lektion ohne Fehler ab",
            iconUrl = "",
            unlockedAt = java.time.LocalDateTime.now(),
            progress = 1f,
            tier = AchievementTier.GOLD
        ),
        // Vocabulary achievements
        Achievement(
            id = "vocab_50",
            type = AchievementType.VOCAB_50,
            title = "50 Vokabeln",
            description = "Lerne 50 neue Vokabeln",
            iconUrl = "",
            unlockedAt = null,
            progress = 0.24f,
            tier = AchievementTier.BRONZE
        ),
        // Special achievements
        Achievement(
            id = "night_owl",
            type = AchievementType.NIGHT_OWL,
            title = "Nachteule",
            description = "Lerne nach 22 Uhr",
            iconUrl = "",
            unlockedAt = null,
            progress = 0f,
            tier = AchievementTier.SILVER
        ),
        Achievement(
            id = "early_bird",
            type = AchievementType.EARLY_BIRD,
            title = "Frühaufsteher",
            description = "Lerne vor 7 Uhr morgens",
            iconUrl = "",
            unlockedAt = null,
            progress = 0f,
            tier = AchievementTier.SILVER
        )
    )
}
