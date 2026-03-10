package com.linguaflow.app.presentation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape scale for LinguaFlow following Material 3 guidelines.
 */
val LinguaFlowShapes = Shapes(
    // Extra small - for chips, small buttons
    extraSmall = RoundedCornerShape(4.dp),
    
    // Small - for text fields, cards with less emphasis
    small = RoundedCornerShape(8.dp),
    
    // Medium - for cards, dialogs
    medium = RoundedCornerShape(12.dp),
    
    // Large - for bottom sheets, navigation drawers
    large = RoundedCornerShape(16.dp),
    
    // Extra large - for large cards, expanded FABs
    extraLarge = RoundedCornerShape(28.dp)
)

// Custom shapes for specific components
object LinguaFlowCustomShapes {
    val Pill = RoundedCornerShape(50)
    val TopSheet = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 28.dp,
        bottomEnd = 28.dp
    )
    val BottomSheet = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    val LeftCard = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 16.dp,
        bottomStart = 0.dp,
        bottomEnd = 16.dp
    )
    val RightCard = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 0.dp,
        bottomStart = 16.dp,
        bottomEnd = 0.dp
    )
    val LessonCard = RoundedCornerShape(20.dp)
    val ExerciseOption = RoundedCornerShape(16.dp)
    val ProgressBar = RoundedCornerShape(8.dp)
    val Avatar = RoundedCornerShape(50)
    val Badge = RoundedCornerShape(50)
}
