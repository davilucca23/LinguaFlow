package com.linguaflow.app.presentation.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.linguaflow.app.domain.model.Achievement
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import com.linguaflow.app.presentation.ui.theme.AuroraGradients
import com.linguaflow.app.presentation.ui.theme.glassCard
import com.linguaflow.app.presentation.ui.theme.glassChip
import com.linguaflow.app.presentation.ui.theme.primaryGlass
import kotlinx.coroutines.delay

/**
 * Profile screen with Aurora Glass design showing user stats, achievements, and settings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onNavigateToSettings: () -> Unit,
    onAddLanguage: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        showContent = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = AuroraGradients.AuroraBackground)
    ) {
        // Ambient glows
        ProfileAmbientGlows()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with settings
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = AuroraColors.PureWhite
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .glassCard()
                            .clip(CircleShape)
                            .clickable(onClick = onNavigateToSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Einstellungen",
                            tint = AuroraColors.SoftWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Profile Header
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn() + slideInVertically { -30 }
                ) {
                    GlassProfileHeader(
                        displayName = uiState.displayName,
                        totalXp = uiState.totalXp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Stats Row
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(initialAlpha = 0.3f) + slideInVertically { 30 }
                ) {
                    GlassStatsSection(
                        currentStreak = uiState.currentStreak,
                        longestStreak = uiState.longestStreak,
                        lessonsCompleted = uiState.lessonsCompleted,
                        totalXp = uiState.totalXp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Languages
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(initialAlpha = 0.3f) + slideInVertically { 30 }
                ) {
                    GlassLanguagesSection(
                        languages = uiState.learningLanguages,
                        onAddLanguage = onAddLanguage,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Achievements
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(initialAlpha = 0.3f) + slideInVertically { 30 }
                ) {
                    GlassAchievementsSection(
                        achievements = uiState.unlockedAchievements,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Settings
            item {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(initialAlpha = 0.3f)
                ) {
                    GlassSettingsSection(
                        dailyGoalMinutes = uiState.dailyGoalMinutes,
                        notificationsEnabled = uiState.notificationsEnabled,
                        darkModeEnabled = uiState.darkModeEnabled,
                        onToggleNotifications = { viewModel.toggleNotifications(it) },
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onLogout = { viewModel.logout() },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun ProfileAmbientGlows() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Purple glow top
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopCenter)
                .blur(150.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )
        
        // Cyan glow bottom
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomEnd)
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
private fun GlassProfileHeader(
    displayName: String,
    totalXp: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .primaryGlass()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar with gradient
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        brush = AuroraGradients.CyanPurpleGradient,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = AuroraColors.PureWhite
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AuroraColors.PureWhite
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⭐", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$totalXp XP",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = AuroraColors.NeonCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassStatsSection(
    currentStreak: Int,
    longestStreak: Int,
    lessonsCompleted: Int,
    totalXp: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Statistiken",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = AuroraColors.PureWhite
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassStatItem(
                modifier = Modifier.weight(1f),
                emoji = "🔥",
                value = "$currentStreak",
                label = "Aktueller Streak",
                accentColor = AuroraColors.SunriseOrange
            )
            GlassStatItem(
                modifier = Modifier.weight(1f),
                emoji = "🏆",
                value = "$longestStreak",
                label = "Längster Streak",
                accentColor = AuroraColors.ElectricPurple
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassStatItem(
                modifier = Modifier.weight(1f),
                emoji = "📚",
                value = "$lessonsCompleted",
                label = "Lektionen",
                accentColor = AuroraColors.AuroraGreen
            )
            GlassStatItem(
                modifier = Modifier.weight(1f),
                emoji = "⭐",
                value = "$totalXp",
                label = "Gesamt XP",
                accentColor = AuroraColors.NeonCyan
            )
        }
    }
}

@Composable
private fun GlassStatItem(
    emoji: String,
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.glassCard()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 30.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = AuroraColors.SoftWhite
                )
            }
        }
    }
}

@Composable
private fun GlassLanguagesSection(
    languages: List<Language>,
    onAddLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Meine Sprachen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = AuroraColors.PureWhite
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .glassCard()
                    .clip(CircleShape)
                    .clickable(onClick = onAddLanguage),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Sprache hinzufügen",
                    tint = AuroraColors.NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(languages) { language ->
                GlassLanguageChip(language = language)
            }
            
            item {
                Box(
                    modifier = Modifier
                        .glassChip()
                        .clickable(onClick = onAddLanguage)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = AuroraColors.NeonCyan
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hinzufügen",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AuroraColors.NeonCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassLanguageChip(
    language: Language,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.primaryGlass()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = language.flagEmoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = language.nativeName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = AuroraColors.PureWhite
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlassAchievementsSection(
    achievements: List<Achievement>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Errungenschaften",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = AuroraColors.PureWhite
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (achievements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCard()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🏆", fontSize = 44.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Noch keine Errungenschaften",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AuroraColors.SoftWhite
                    )
                    Text(
                        text = "Lerne weiter, um welche freizuschalten!",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraColors.SoftWhite.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                achievements.forEach { achievement ->
                    GlassAchievementBadge(achievement = achievement)
                }
            }
        }
    }
}

@Composable
private fun GlassAchievementBadge(
    achievement: Achievement,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.glassChip()
    ) {
        // Accent overlay
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            AuroraColors.ElectricPurple.copy(alpha = 0.15f),
                            AuroraColors.NeonCyan.copy(alpha = 0.1f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
        )
        
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = achievement.type.iconEmoji, fontSize = 30.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = achievement.type.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = AuroraColors.PureWhite
            )
        }
    }
}

@Composable
private fun GlassSettingsSection(
    dailyGoalMinutes: Int,
    notificationsEnabled: Boolean,
    darkModeEnabled: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Einstellungen",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = AuroraColors.PureWhite
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard()
        ) {
            Column {
                // Daily goal
                GlassSettingsItem(
                    icon = "🎯",
                    title = "Tagesziel",
                    subtitle = "$dailyGoalMinutes Minuten pro Tag",
                    onClick = { }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = AuroraColors.GlassBorderSubtle
                )

                // Notifications
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🔔", fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Benachrichtigungen",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = AuroraColors.PureWhite
                        )
                        Text(
                            text = "Erinnerungen zum Lernen",
                            style = MaterialTheme.typography.bodySmall,
                            color = AuroraColors.SoftWhite
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AuroraColors.PureWhite,
                            checkedTrackColor = AuroraColors.NeonCyan,
                            uncheckedThumbColor = AuroraColors.SoftWhite,
                            uncheckedTrackColor = AuroraColors.GlassFrost
                        )
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = AuroraColors.GlassBorderSubtle
                )

                // Dark mode - always enabled for Aurora Glass
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🌙", fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aurora Glass Modus",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = AuroraColors.PureWhite
                        )
                        Text(
                            text = "Immer aktiviert",
                            style = MaterialTheme.typography.bodySmall,
                            color = AuroraColors.NeonCyan
                        )
                    }
                    Switch(
                        checked = true,
                        onCheckedChange = { },
                        enabled = false,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AuroraColors.PureWhite,
                            checkedTrackColor = AuroraColors.NeonCyan.copy(alpha = 0.6f),
                            disabledCheckedThumbColor = AuroraColors.PureWhite.copy(alpha = 0.7f),
                            disabledCheckedTrackColor = AuroraColors.NeonCyan.copy(alpha = 0.4f)
                        )
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = AuroraColors.GlassBorderSubtle
                )

                // Logout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onLogout)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = AuroraColors.CoralPink,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Abmelden",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = AuroraColors.CoralPink
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassSettingsItem(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 26.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = AuroraColors.PureWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AuroraColors.SoftWhite
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AuroraColors.SoftWhite
        )
    }
}
