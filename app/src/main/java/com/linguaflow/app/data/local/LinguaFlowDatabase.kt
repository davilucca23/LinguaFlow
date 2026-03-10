package com.linguaflow.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.linguaflow.app.data.local.converter.DateTimeConverters
import com.linguaflow.app.data.local.converter.ListConverters
import com.linguaflow.app.data.local.dao.CourseDao
import com.linguaflow.app.data.local.dao.LessonDao
import com.linguaflow.app.data.local.dao.ProgressDao
import com.linguaflow.app.data.local.dao.UserDao
import com.linguaflow.app.data.local.dao.VocabularyDao
import com.linguaflow.app.data.local.entity.AchievementEntity
import com.linguaflow.app.data.local.entity.CourseEntity
import com.linguaflow.app.data.local.entity.DailyProgressEntity
import com.linguaflow.app.data.local.entity.ExerciseEntity
import com.linguaflow.app.data.local.entity.LearningLanguageEntity
import com.linguaflow.app.data.local.entity.LessonEntity
import com.linguaflow.app.data.local.entity.LessonProgressEntity
import com.linguaflow.app.data.local.entity.StreakDataEntity
import com.linguaflow.app.data.local.entity.UnitEntity
import com.linguaflow.app.data.local.entity.UserEntity
import com.linguaflow.app.data.local.entity.VocabularyEntity

/**
 * Main Room database for LinguaFlow.
 */
@Database(
    entities = [
        UserEntity::class,
        LearningLanguageEntity::class,
        CourseEntity::class,
        UnitEntity::class,
        LessonEntity::class,
        ExerciseEntity::class,
        LessonProgressEntity::class,
        VocabularyEntity::class,
        DailyProgressEntity::class,
        AchievementEntity::class,
        StreakDataEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(
    DateTimeConverters::class,
    ListConverters::class
)
abstract class LinguaFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun lessonDao(): LessonDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun progressDao(): ProgressDao
}
