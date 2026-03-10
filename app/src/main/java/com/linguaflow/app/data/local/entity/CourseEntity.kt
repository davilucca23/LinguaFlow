package com.linguaflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for Course.
 */
@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,
    val languageCode: String,
    val fromLanguageCode: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val totalLessons: Int,
    val estimatedHours: Float,
    val difficulty: String,
    val isPremium: Boolean,
    val isDownloaded: Boolean
)

/**
 * Room entity for Unit (section within a course).
 */
@Entity(
    tableName = "units",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("courseId")]
)
data class UnitEntity(
    @PrimaryKey
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val iconEmoji: String
)
