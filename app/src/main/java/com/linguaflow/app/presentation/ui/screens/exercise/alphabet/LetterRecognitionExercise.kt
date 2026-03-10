package com.linguaflow.app.presentation.ui.screens.exercise.alphabet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguaflow.app.domain.model.alphabet.LetterRecognitionExercise
import com.linguaflow.app.presentation.ui.theme.AuroraColors

/**
 * Alphabet-Buchstaben-Erkennungsübung im Aurora Glass Design
 * Zeigt einen großen Buchstaben, spielt Audio ab, und der User muss ihn identifizieren
 */
@Composable
fun LetterRecognitionExerciseScreen(
    exercise: LetterRecognitionExercise,
    onPlayAudio: () -> Unit,
    onAnswer: (String, Boolean) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }

    // Pulse animation für den großen Buchstaben
    val infiniteTransition = rememberInfiniteTransition(label = "letterPulse")
    val letterScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Glow animation
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AuroraColors.DeepSpaceBlue,
                        AuroraColors.DeepSpaceBlue.copy(alpha = 0.95f),
                        Color(0xFF0A1628)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header mit Hinweis-Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Buchstabenerkennung",
                    color = AuroraColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )

                if (exercise.hint != null && !isAnswered) {
                    IconButton(
                        onClick = { showHint = !showHint }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Hinweis",
                            tint = if (showHint) AuroraColors.NeonCyan else AuroraColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hinweis-Card (wenn sichtbar)
            AnimatedVisibility(
                visible = showHint && exercise.hint != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = AuroraColors.ElectricPurple.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = AuroraColors.NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = exercise.hint ?: "",
                            color = AuroraColors.TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Großer Buchstabe mit Aurora Glow
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .scale(if (!isAnswered) letterScale else 1f)
            ) {
                // Glow Hintergrund
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .blur(40.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AuroraColors.NeonCyan.copy(alpha = glowAlpha),
                                    AuroraColors.ElectricPurple.copy(alpha = glowAlpha * 0.5f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Glass Card
                Card(
                    modifier = Modifier
                        .size(160.dp)
                        .clickable { onPlayAudio() },
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.3f),
                                        Color.White.copy(alpha = 0.1f)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = exercise.letter,
                                fontSize = 72.sp,
                                fontWeight = FontWeight.Bold,
                                color = AuroraColors.NeonCyan
                            )
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Audio-Hinweis
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Audio abspielen",
                                tint = AuroraColors.TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Aussprache-Info
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aussprache: ",
                        color = AuroraColors.TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = exercise.pronunciation,
                        color = AuroraColors.NeonCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    exercise.latinEquivalent?.let { latin ->
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "≈ ",
                            color = AuroraColors.TextSecondary,
                            fontSize = 14.sp
                        )
                        Text(
                            text = latin,
                            color = AuroraColors.ElectricPurple,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // "Falscher Freund" Warnung
            if (exercise.isFalseFriend) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AuroraColors.WarningOrange.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠️",
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Falscher Freund! Sieht anders aus als es klingt.",
                            color = AuroraColors.WarningOrange,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Antwort-Optionen
            Text(
                text = "Wähle den passenden Buchstaben:",
                color = AuroraColors.TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2x2 Grid für Optionen
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                exercise.options.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { option ->
                            LetterOptionButton(
                                letter = option,
                                isSelected = selectedOption == option,
                                isCorrect = isAnswered && option == exercise.letter,
                                isIncorrect = isAnswered && selectedOption == option && option != exercise.letter,
                                isEnabled = !isAnswered,
                                onClick = {
                                    if (!isAnswered) {
                                        selectedOption = option
                                        isCorrect = option == exercise.letter
                                        isAnswered = true
                                        onAnswer(option, isCorrect)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Feedback und Weiter-Button
            AnimatedVisibility(
                visible = isAnswered,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Feedback Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) 
                                AuroraColors.SuccessGreen.copy(alpha = 0.2f)
                            else 
                                AuroraColors.ErrorRed.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) AuroraColors.SuccessGreen else AuroraColors.ErrorRed,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isCorrect) "Richtig!" else "Falsch",
                                    color = if (isCorrect) AuroraColors.SuccessGreen else AuroraColors.ErrorRed,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!isCorrect) {
                                    Text(
                                        text = "Richtige Antwort: ${exercise.letter}",
                                        color = AuroraColors.TextSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weiter Button
                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCorrect) AuroraColors.SuccessGreen else AuroraColors.NeonCyan
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Weiter",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterOptionButton(
    letter: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isIncorrect: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        isCorrect -> AuroraColors.SuccessGreen.copy(alpha = 0.3f)
        isIncorrect -> AuroraColors.ErrorRed.copy(alpha = 0.3f)
        isSelected -> AuroraColors.NeonCyan.copy(alpha = 0.2f)
        else -> Color.White.copy(alpha = 0.08f)
    }

    val borderColor = when {
        isCorrect -> AuroraColors.SuccessGreen
        isIncorrect -> AuroraColors.ErrorRed
        isSelected -> AuroraColors.NeonCyan
        else -> Color.White.copy(alpha = 0.2f)
    }

    val textColor = when {
        isCorrect -> AuroraColors.SuccessGreen
        isIncorrect -> AuroraColors.ErrorRed
        else -> AuroraColors.TextPrimary
    }

    // Scale animation
    val scale by animateFloatAsState(
        targetValue = if (isSelected && !isCorrect && !isIncorrect) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "scale"
    )

    Card(
        modifier = modifier
            .height(80.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = isEnabled) { onClick() }
            .border(
                width = 2.dp,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = letter,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                // Icon für richtig/falsch
                if (isCorrect || isIncorrect) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (isCorrect) AuroraColors.SuccessGreen else AuroraColors.ErrorRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * Word Reading Exercise - Wörter entschlüsseln
 */
@Composable
fun WordReadingExerciseScreen(
    word: String,
    translation: String,
    correctPronunciation: String,
    options: List<String>,
    letterBreakdown: List<String>,
    onPlayAudio: () -> Unit,
    onAnswer: (String, Boolean) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var showBreakdown by remember { mutableStateOf(false) }

    Box(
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
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Lies das Wort",
                color = AuroraColors.TextSecondary,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Das Wort in großer Schrift
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayAudio() },
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = word,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuroraColors.NeonCyan
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Audio",
                            tint = AuroraColors.TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "= $translation",
                        color = AuroraColors.TextSecondary,
                        fontSize = 18.sp
                    )

                    // Buchstaben-Aufschlüsselung
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    TextButton(
                        onClick = { showBreakdown = !showBreakdown }
                    ) {
                        Icon(
                            imageVector = if (showBreakdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = AuroraColors.ElectricPurple
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showBreakdown) "Buchstaben verstecken" else "Buchstaben zeigen",
                            color = AuroraColors.ElectricPurple
                        )
                    }

                    AnimatedVisibility(
                        visible = showBreakdown,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            letterBreakdown.forEach { breakdown ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = AuroraColors.ElectricPurple.copy(alpha = 0.2f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = breakdown,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = AuroraColors.TextPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Wie wird es ausgesprochen?",
                color = AuroraColors.TextSecondary,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Antwort-Optionen
            options.forEach { option ->
                val isThisCorrect = option == correctPronunciation
                val isThisSelected = selectedOption == option
                
                val backgroundColor = when {
                    isAnswered && isThisCorrect -> AuroraColors.SuccessGreen.copy(alpha = 0.3f)
                    isAnswered && isThisSelected && !isThisCorrect -> AuroraColors.ErrorRed.copy(alpha = 0.3f)
                    isThisSelected -> AuroraColors.NeonCyan.copy(alpha = 0.2f)
                    else -> Color.White.copy(alpha = 0.08f)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable(enabled = !isAnswered) {
                            selectedOption = option
                            isCorrect = option == correctPronunciation
                            isAnswered = true
                            onAnswer(option, isCorrect)
                        },
                    colors = CardDefaults.cardColors(containerColor = backgroundColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = option,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = AuroraColors.TextPrimary
                        )
                        
                        if (isAnswered && (isThisCorrect || (isThisSelected && !isThisCorrect))) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = if (isThisCorrect) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (isThisCorrect) AuroraColors.SuccessGreen else AuroraColors.ErrorRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Weiter Button
            AnimatedVisibility(visible = isAnswered) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCorrect) AuroraColors.SuccessGreen else AuroraColors.NeonCyan
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Weiter",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
