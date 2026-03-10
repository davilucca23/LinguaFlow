package com.linguaflow.app.di

import com.linguaflow.app.data.repository.CourseRepositoryImpl
import com.linguaflow.app.data.repository.LessonRepositoryImpl
import com.linguaflow.app.data.repository.ProgressRepositoryImpl
import com.linguaflow.app.data.repository.UserRepositoryImpl
import com.linguaflow.app.data.repository.VocabularyRepositoryImpl
import com.linguaflow.app.domain.repository.CourseRepository
import com.linguaflow.app.domain.repository.LessonRepository
import com.linguaflow.app.domain.repository.ProgressRepository
import com.linguaflow.app.domain.repository.UserRepository
import com.linguaflow.app.domain.repository.VocabularyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for binding repository interfaces to implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindCourseRepository(
        impl: CourseRepositoryImpl
    ): CourseRepository

    @Binds
    @Singleton
    abstract fun bindLessonRepository(
        impl: LessonRepositoryImpl
    ): LessonRepository

    @Binds
    @Singleton
    abstract fun bindVocabularyRepository(
        impl: VocabularyRepositoryImpl
    ): VocabularyRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(
        impl: ProgressRepositoryImpl
    ): ProgressRepository
}
