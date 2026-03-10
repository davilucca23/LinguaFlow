package com.linguaflow.app.di

import android.content.Context
import androidx.room.Room
import com.linguaflow.app.data.local.LinguaFlowDatabase
import com.linguaflow.app.data.local.dao.CourseDao
import com.linguaflow.app.data.local.dao.LessonDao
import com.linguaflow.app.data.local.dao.ProgressDao
import com.linguaflow.app.data.local.dao.UserDao
import com.linguaflow.app.data.local.dao.VocabularyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for Room database dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "linguaflow_database"

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): LinguaFlowDatabase {
        return Room.databaseBuilder(
            context,
            LinguaFlowDatabase::class.java,
            DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: LinguaFlowDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideCourseDao(database: LinguaFlowDatabase): CourseDao = database.courseDao()

    @Provides
    @Singleton
    fun provideLessonDao(database: LinguaFlowDatabase): LessonDao = database.lessonDao()

    @Provides
    @Singleton
    fun provideVocabularyDao(database: LinguaFlowDatabase): VocabularyDao = database.vocabularyDao()

    @Provides
    @Singleton
    fun provideProgressDao(database: LinguaFlowDatabase): ProgressDao = database.progressDao()
}
