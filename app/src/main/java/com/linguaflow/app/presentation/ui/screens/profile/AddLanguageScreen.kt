package com.linguaflow.app.presentation.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.presentation.ui.theme.AuroraColors
import kotlinx.coroutines.delay

/**
 * Screen for adding a new learning language (post-onboarding).
 * This properly calls addLearningLanguage and sets the active course.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLanguageScreen(
    onLanguageAdded: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedLanguage by remember { mutableStateOf<Language?>(null) }
    var showContent by remember { mutableStateOf(false) }

    // Already learning languages - exclude them from selection
    val alreadyLearning = uiState.learningLanguages.map { it.code }.toSet()

    // Available languages to add
    val availableLanguages = Language.entries.filter { 
        it.code !in alreadyLearning && it != Language.GERMAN // Can't learn native language
    }

    // Navigate back on success
    LaunchedEffect(uiState.languageAdded) {
        if (uiState.languageAdded) {
            onLanguageAdded()
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        showContent = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AuroraColors.DeepSpaceBlue,
                        Color(0xFF0A1628)
                    )
                )
            )
    ) {
        // Top bar
        TopAppBar(
            title = { 
                Text(
                    text = "Sprache hinzufügen",
                    color = AuroraColors.TextPrimary
                ) 
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Zurück",
                        tint = AuroraColors.TextPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn() + slideInVertically { -30 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Welche Sprache möchtest du lernen?",
                    color = AuroraColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Wähle eine neue Sprache und sie wird sofort aktiviert.",
                    color = AuroraColors.TextSecondary,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Language grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(availableLanguages) { language ->
                        LanguageCard(
                            language = language,
                            isSelected = selectedLanguage == language,
                            onClick = { selectedLanguage = language }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Add button
                Button(
                    onClick = {
                        selectedLanguage?.let { lang ->
                            viewModel.addLanguage(lang) {
                                onLanguageAdded()
                            }
                        }
                    },
                    enabled = selectedLanguage != null && !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraColors.NeonCyan,
                        disabledContainerColor = AuroraColors.NeonCyan.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = if (selectedLanguage != null) 
                                "${selectedLanguage!!.nativeName} hinzufügen" 
                            else 
                                "Sprache auswählen",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Error snackbar
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Could show a snackbar here
            viewModel.clearError()
        }
    }
}

@Composable
private fun LanguageCard(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        AuroraColors.NeonCyan.copy(alpha = 0.2f)
    } else {
        Color.White.copy(alpha = 0.08f)
    }

    val borderColor = if (isSelected) {
        AuroraColors.NeonCyan
    } else {
        Color.White.copy(alpha = 0.1f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Flag emoji
                Text(
                    text = language.flagEmoji,
                    fontSize = 32.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Language name
                Text(
                    text = language.displayName,
                    color = if (isSelected) AuroraColors.NeonCyan else AuroraColors.TextPrimary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Checkmark for selected
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Ausgewählt",
                    tint = AuroraColors.NeonCyan,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
        }
    }
}
