package com.linguaflow.app.data.local

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads course data from JSON files in assets.
 */
@Singleton
class CourseLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val moshi = Moshi.Builder()
        .build()
    
    private val courseAdapter = moshi.adapter(CourseJson::class.java)
    
    /**
     * Load a course from assets by ID.
     */
    fun loadCourse(courseId: String): CourseJson? {
        return try {
            val json = context.assets
                .open("courses/$courseId.json")
                .bufferedReader()
                .use { it.readText() }
            
            courseAdapter.fromJson(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Get list of available course IDs.
     */
    fun getAvailableCourses(): List<String> {
        return try {
            context.assets.list("courses")
                ?.filter { it.endsWith(".json") }
                ?.map { it.removeSuffix(".json") }
                ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Load all available courses.
     */
    fun loadAllCourses(): List<CourseJson> {
        return getAvailableCourses().mapNotNull { loadCourse(it) }
    }
}

// JSON Data Classes

@JsonClass(generateAdapter = true)
data class CourseJson(
    @Json(name = "courseId") val courseId: String,
    @Json(name = "language") val language: LanguageJson,
    @Json(name = "cefrLevel") val cefrLevel: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "totalXP") val totalXP: Int,
    @Json(name = "estimatedHours") val estimatedHours: Int,
    @Json(name = "units") val units: List<UnitJson>,
    @Json(name = "grammarNotes") val grammarNotes: List<GrammarNoteJson>? = null,
    @Json(name = "culturalNotes") val culturalNotes: List<CulturalNoteJson>? = null
)

@JsonClass(generateAdapter = true)
data class LanguageJson(
    @Json(name = "code") val code: String,
    @Json(name = "name") val name: String,
    @Json(name = "nativeName") val nativeName: String,
    @Json(name = "flag") val flag: String
)

@JsonClass(generateAdapter = true)
data class UnitJson(
    @Json(name = "unitId") val unitId: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "order") val order: Int,
    @Json(name = "lessons") val lessons: List<LessonJson>
)

@JsonClass(generateAdapter = true)
data class LessonJson(
    @Json(name = "lessonId") val lessonId: String,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String,
    @Json(name = "order") val order: Int,
    @Json(name = "xpReward") val xpReward: Int,
    @Json(name = "exercises") val exercises: List<ExerciseJson>,
    @Json(name = "vocabulary") val vocabulary: List<VocabularyJson>? = null
)

@JsonClass(generateAdapter = true)
data class ExerciseJson(
    @Json(name = "exerciseId") val exerciseId: String,
    @Json(name = "type") val type: String,
    @Json(name = "instructions") val instructions: String,
    @Json(name = "xpValue") val xpValue: Int,
    @Json(name = "difficulty") val difficulty: String,
    @Json(name = "data") val data: Map<String, Any?>
)

@JsonClass(generateAdapter = true)
data class VocabularyJson(
    @Json(name = "word") val word: String,
    @Json(name = "translation") val translation: String,
    @Json(name = "pronunciation") val pronunciation: String?,
    @Json(name = "audioUrl") val audioUrl: String?,
    @Json(name = "exampleSentence") val exampleSentence: String?,
    @Json(name = "exampleTranslation") val exampleTranslation: String?
)

@JsonClass(generateAdapter = true)
data class GrammarNoteJson(
    @Json(name = "topic") val topic: String,
    @Json(name = "explanation") val explanation: String,
    @Json(name = "examples") val examples: List<String>
)

@JsonClass(generateAdapter = true)
data class CulturalNoteJson(
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String
)
