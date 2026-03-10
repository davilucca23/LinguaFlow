package com.linguaflow.app.presentation.ui.screens.lesson

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.linguaflow.app.domain.model.ArrangementExercise
import com.linguaflow.app.domain.model.Exercise
import com.linguaflow.app.domain.model.FillInBlankExercise
import com.linguaflow.app.domain.model.ImageExercise
import com.linguaflow.app.domain.model.ListeningExercise
import com.linguaflow.app.domain.model.MatchingExercise
import com.linguaflow.app.domain.model.MultipleChoiceExercise
import com.linguaflow.app.domain.model.SpeakingExercise
import com.linguaflow.app.domain.model.TranslationExercise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: LessonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Show LessonCompleteScreen when lesson is complete
    if (uiState.isLessonComplete) {
        LessonCompleteScreen(
            xpEarned = uiState.xpEarned,
            accuracy = uiState.finalAccuracy,
            correctAnswers = uiState.correctAnswers,
            totalExercises = uiState.exercises.size,
            onContinue = onNavigateToHome,
            onRetry = { viewModel.retryLesson() },
            onNavigateToOverview = onNavigateToHome
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.lesson?.title ?: "Lektion",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${uiState.currentExerciseIndex + 1}/${uiState.exercises.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Schließen")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Progress bar
            val progress by animateFloatAsState(
                targetValue = if (uiState.exercises.isNotEmpty()) {
                    (uiState.currentExerciseIndex + 1).toFloat() / uiState.exercises.size
                } else 0f,
                label = "progress"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.error ?: "Ein Fehler ist aufgetreten",
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onNavigateBack) {
                                Text("Zurück")
                            }
                        }
                    }
                }
                else -> {
                    ExerciseContent(
                        exercise = uiState.currentExercise,
                        showFeedback = uiState.showFeedback,
                        lastAnswerCorrect = uiState.lastAnswerCorrect ?: false,
                        selectedAnswer = uiState.selectedAnswer,
                        onSubmitAnswer = viewModel::submitAnswer,
                        onProceed = viewModel::proceedToNext,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseContent(
    exercise: Exercise?,
    showFeedback: Boolean,
    lastAnswerCorrect: Boolean,
    selectedAnswer: String?,
    onSubmitAnswer: (String) -> Unit,
    onProceed: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (exercise == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Keine Übung gefunden")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Instructions
            Text(
                text = exercise.instructions,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Exercise content based on type
            when (exercise) {
                is MultipleChoiceExercise -> MultipleChoiceContent(
                    exercise = exercise,
                    selectedAnswer = selectedAnswer,
                    showFeedback = showFeedback,
                    onAnswerSelected = onSubmitAnswer
                )
                is FillInBlankExercise -> FillInBlankContent(
                    exercise = exercise,
                    showFeedback = showFeedback,
                    onSubmit = onSubmitAnswer
                )
                is TranslationExercise -> TranslationContent(
                    exercise = exercise,
                    showFeedback = showFeedback,
                    onSubmit = onSubmitAnswer
                )
                is ListeningExercise -> ListeningContent(
                    exercise = exercise,
                    selectedAnswer = selectedAnswer,
                    showFeedback = showFeedback,
                    onAnswerSelected = onSubmitAnswer
                )
                is SpeakingExercise -> SpeakingContent(
                    exercise = exercise,
                    showFeedback = showFeedback,
                    onSubmit = onSubmitAnswer
                )
                is MatchingExercise -> MatchingContent(
                    exercise = exercise,
                    showFeedback = showFeedback,
                    onComplete = { onSubmitAnswer("matched") }
                )
                is ArrangementExercise -> ArrangementContent(
                    exercise = exercise,
                    showFeedback = showFeedback,
                    onSubmit = onSubmitAnswer
                )
                is ImageExercise -> ImageSelectionContent(
                    exercise = exercise,
                    selectedAnswer = selectedAnswer,
                    showFeedback = showFeedback,
                    onAnswerSelected = onSubmitAnswer
                )
            }
        }

        // Feedback section
        AnimatedVisibility(visible = showFeedback) {
            Column {
                FeedbackCard(
                    isCorrect = lastAnswerCorrect,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onProceed,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (lastAnswerCorrect) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                ) {
                    Text("Weiter")
                }
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    isCorrect: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) {
                Color(0xFF4CAF50).copy(alpha = 0.1f)
            } else {
                Color(0xFFF44336).copy(alpha = 0.1f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = if (isCorrect) "Richtig! 🎉" else "Falsch. Versuch es nochmal!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}

@Composable
private fun MultipleChoiceContent(
    exercise: MultipleChoiceExercise,
    selectedAnswer: String?,
    showFeedback: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Column {
        Text(
            text = exercise.question,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        exercise.options.forEachIndexed { index, option ->
            val isSelected = selectedAnswer == option
            val isCorrect = index == exercise.correctOptionIndex
            
            val backgroundColor = when {
                showFeedback && isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                showFeedback && isSelected && !isCorrect -> Color(0xFFF44336).copy(alpha = 0.2f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(enabled = !showFeedback) { onAnswerSelected(option) },
                colors = CardDefaults.cardColors(containerColor = backgroundColor)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun FillInBlankContent(
    exercise: FillInBlankExercise,
    showFeedback: Boolean,
    onSubmit: (String) -> Unit
) {
    var answer by remember { mutableStateOf("") }
    
    Column {
        Text(
            text = exercise.sentence,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            modifier = Modifier.fillMaxWidth(),
            enabled = !showFeedback,
            label = { Text("Deine Antwort") },
            singleLine = true
        )
        
        exercise.hint?.let { hint ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Hinweis: $hint",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        if (!showFeedback) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSubmit(answer) },
                modifier = Modifier.fillMaxWidth(),
                enabled = answer.isNotBlank()
            ) {
                Text("Überprüfen")
            }
        }
    }
}

@Composable
private fun TranslationContent(
    exercise: TranslationExercise,
    showFeedback: Boolean,
    onSubmit: (String) -> Unit
) {
    var translation by remember { mutableStateOf("") }
    
    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = exercise.sourceText,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "${exercise.sourceLanguage.flagEmoji} → ${exercise.targetLanguage.flagEmoji}",
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = translation,
            onValueChange = { translation = it },
            modifier = Modifier.fillMaxWidth(),
            enabled = !showFeedback,
            label = { Text("Übersetzung") },
            minLines = 2
        )
        
        if (!showFeedback) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSubmit(translation) },
                modifier = Modifier.fillMaxWidth(),
                enabled = translation.isNotBlank()
            ) {
                Text("Überprüfen")
            }
        }
    }
}

@Composable
private fun ListeningContent(
    exercise: ListeningExercise,
    selectedAnswer: String?,
    showFeedback: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Column {
        // Audio player placeholder
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("🔊 Audio abspielen", style = MaterialTheme.typography.titleMedium)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = exercise.question,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        exercise.options.forEachIndexed { index, option ->
            val isSelected = selectedAnswer == option
            val isCorrect = index == exercise.correctOptionIndex
            
            val backgroundColor = when {
                showFeedback && isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                showFeedback && isSelected && !isCorrect -> Color(0xFFF44336).copy(alpha = 0.2f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(enabled = !showFeedback) { onAnswerSelected(option) },
                colors = CardDefaults.cardColors(containerColor = backgroundColor)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun SpeakingContent(
    exercise: SpeakingExercise,
    showFeedback: Boolean,
    onSubmit: (String) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Sprich diesen Text:",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = exercise.textToSpeak,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
        }
        
        exercise.phoneticTranscription?.let { phonetic ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "[$phonetic]",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Mic button placeholder
        if (!showFeedback) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { onSubmit(exercise.textToSpeak) },
                contentAlignment = Alignment.Center
            ) {
                Text("🎤", style = MaterialTheme.typography.headlineLarge)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tippen zum Sprechen",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun MatchingContent(
    exercise: MatchingExercise,
    showFeedback: Boolean,
    onComplete: () -> Unit
) {
    Column {
        Text(
            text = "Verbinde die passenden Paare:",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        exercise.pairs.forEach { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = pair.left,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                Spacer(modifier = Modifier.size(8.dp))
                
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = pair.right,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        
        if (!showFeedback) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Fertig")
            }
        }
    }
}

@Composable
private fun ArrangementContent(
    exercise: ArrangementExercise,
    showFeedback: Boolean,
    onSubmit: (String) -> Unit
) {
    var arrangedWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var availableWords by remember { mutableStateOf(exercise.shuffledWords) }
    
    Column {
        Text(
            text = "Bringe die Wörter in die richtige Reihenfolge:",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = exercise.translation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Arranged words area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                arrangedWords.forEach { word ->
                    Card(
                        modifier = Modifier
                            .padding(2.dp)
                            .clickable(enabled = !showFeedback) {
                                arrangedWords = arrangedWords - word
                                availableWords = availableWords + word
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = word,
                            modifier = Modifier.padding(8.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Available words
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            availableWords.forEach { word ->
                Card(
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable(enabled = !showFeedback) {
                            availableWords = availableWords - word
                            arrangedWords = arrangedWords + word
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = word,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        
        if (!showFeedback && arrangedWords.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSubmit(arrangedWords.joinToString(" ")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Überprüfen")
            }
        }
    }
}

@Composable
private fun ImageSelectionContent(
    exercise: ImageExercise,
    selectedAnswer: String?,
    showFeedback: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Column {
        // Image placeholder
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("🖼️", style = MaterialTheme.typography.displayLarge)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Was siehst du auf dem Bild?",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        exercise.options.forEach { option ->
            val isSelected = selectedAnswer == option
            val isCorrect = option == exercise.correctWord
            
            val backgroundColor = when {
                showFeedback && isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                showFeedback && isSelected && !isCorrect -> Color(0xFFF44336).copy(alpha = 0.2f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(enabled = !showFeedback) { onAnswerSelected(option) },
                colors = CardDefaults.cardColors(containerColor = backgroundColor)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
