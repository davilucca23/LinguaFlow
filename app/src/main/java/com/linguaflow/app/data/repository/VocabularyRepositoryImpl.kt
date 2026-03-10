package com.linguaflow.app.data.repository

import com.linguaflow.app.data.local.dao.VocabularyDao
import com.linguaflow.app.data.local.entity.VocabularyEntity
import com.linguaflow.app.di.IoDispatcher
import com.linguaflow.app.domain.model.Language
import com.linguaflow.app.domain.model.MasteryLevel
import com.linguaflow.app.domain.model.PartOfSpeech
import com.linguaflow.app.domain.model.ReviewQuality
import com.linguaflow.app.domain.model.SrsData
import com.linguaflow.app.domain.model.Vocabulary
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.domain.repository.VocabularyStats
import com.linguaflow.app.domain.usecase.vocabulary.ReviewVocabularyUseCase
import com.linguaflow.app.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VocabularyRepositoryImpl @Inject constructor(
    private val vocabularyDao: VocabularyDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : VocabularyRepository {

    override fun getVocabulary(language: Language): Flow<List<Vocabulary>> {
        return vocabularyDao.getVocabulary(language.code)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getVocabularyDueForReview(language: Language): Flow<List<Vocabulary>> {
        return vocabularyDao.getVocabularyDueForReview(language.code, LocalDateTime.now())
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getVocabularyByMasteryLevel(
        language: Language,
        masteryLevel: MasteryLevel
    ): Flow<List<Vocabulary>> {
        return vocabularyDao.getVocabularyByMasteryLevel(language.code, masteryLevel.name)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getFavoriteVocabulary(): Flow<List<Vocabulary>> {
        return vocabularyDao.getFavoriteVocabulary()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun searchVocabulary(query: String): Flow<List<Vocabulary>> {
        return vocabularyDao.searchVocabulary(query)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override fun getVocabularyById(id: String): Flow<Vocabulary?> {
        return vocabularyDao.getVocabularyById(id)
            .map { entity -> entity?.toDomain() }
            .flowOn(ioDispatcher)
    }

    override suspend fun addVocabulary(vocabulary: Vocabulary): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.insertVocabulary(vocabulary.toEntity())
        }
    }

    override suspend fun addVocabularyBatch(vocabularyList: List<Vocabulary>): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.insertVocabularyBatch(vocabularyList.map { it.toEntity() })
        }
    }

    override suspend fun reviewVocabulary(
        vocabularyId: String,
        quality: ReviewQuality
    ): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.getVocabularyById(vocabularyId).collect { entity ->
                entity?.let {
                    val currentSrs = SrsData(
                        interval = it.srsInterval,
                        repetitions = it.srsRepetitions,
                        easeFactor = it.srsEaseFactor,
                        nextReviewDate = it.srsNextReviewDate,
                        lastReviewDate = it.srsLastReviewDate,
                        masteryLevel = MasteryLevel.valueOf(it.masteryLevel)
                    )
                    
                    val newSrs = ReviewVocabularyUseCase.calculateNewSrsData(currentSrs, quality)
                    
                    vocabularyDao.updateSrsData(
                        id = vocabularyId,
                        interval = newSrs.interval,
                        repetitions = newSrs.repetitions,
                        easeFactor = newSrs.easeFactor,
                        nextReviewDate = newSrs.nextReviewDate,
                        lastReviewDate = newSrs.lastReviewDate ?: LocalDateTime.now(),
                        masteryLevel = newSrs.masteryLevel.name
                    )
                }
            }
        }
    }

    override suspend fun toggleFavorite(vocabularyId: String): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.toggleFavorite(vocabularyId)
        }
    }

    override suspend fun deleteVocabulary(vocabularyId: String): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.deleteVocabulary(vocabularyId)
        }
    }

    override fun getVocabularyStats(language: Language): Flow<VocabularyStats> {
        val languageCode = language.code
        val now = LocalDateTime.now()
        
        return combine(
            vocabularyDao.getTotalCount(languageCode),
            vocabularyDao.getNewCount(languageCode),
            vocabularyDao.getLearningCount(languageCode),
            vocabularyDao.getMasteredCount(languageCode),
            vocabularyDao.getDueForReviewCount(languageCode, now)
        ) { total, new, learning, mastered, due ->
            VocabularyStats(
                totalCount = total,
                newCount = new,
                learningCount = learning,
                reviewingCount = total - new - learning - mastered,
                masteredCount = mastered,
                dueForReviewCount = due
            )
        }.flowOn(ioDispatcher)
    }

    // Mapping functions
    private fun VocabularyEntity.toDomain(): Vocabulary {
        return Vocabulary(
            id = id,
            word = word,
            translation = translation,
            language = Language.fromCode(languageCode) ?: Language.ENGLISH,
            targetLanguage = Language.fromCode(targetLanguageCode) ?: Language.GERMAN,
            pronunciation = pronunciation,
            phoneticTranscription = phoneticTranscription,
            audioUrl = audioUrl,
            imageUrl = imageUrl,
            partOfSpeech = PartOfSpeech.valueOf(partOfSpeech),
            exampleSentence = exampleSentence,
            exampleTranslation = exampleTranslation,
            tags = tags,
            srsData = SrsData(
                interval = srsInterval,
                repetitions = srsRepetitions,
                easeFactor = srsEaseFactor,
                nextReviewDate = srsNextReviewDate,
                lastReviewDate = srsLastReviewDate,
                masteryLevel = MasteryLevel.valueOf(masteryLevel)
            ),
            createdAt = createdAt,
            isFavorite = isFavorite
        )
    }

    private fun Vocabulary.toEntity(): VocabularyEntity {
        return VocabularyEntity(
            id = id,
            word = word,
            translation = translation,
            languageCode = language.code,
            targetLanguageCode = targetLanguage.code,
            pronunciation = pronunciation,
            phoneticTranscription = phoneticTranscription,
            audioUrl = audioUrl,
            imageUrl = imageUrl,
            partOfSpeech = partOfSpeech.name,
            exampleSentence = exampleSentence,
            exampleTranslation = exampleTranslation,
            tags = tags,
            srsInterval = srsData.interval,
            srsRepetitions = srsData.repetitions,
            srsEaseFactor = srsData.easeFactor,
            srsNextReviewDate = srsData.nextReviewDate,
            srsLastReviewDate = srsData.lastReviewDate,
            masteryLevel = srsData.masteryLevel.name,
            createdAt = createdAt,
            isFavorite = isFavorite
        )
    }

    override fun getAllUserVocabulary(): Flow<List<Vocabulary>> {
        return vocabularyDao.getAllVocabulary()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override suspend fun updateVocabulary(vocabulary: Vocabulary): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.updateVocabulary(vocabulary.toEntity())
        }
    }

    override suspend fun updateVocabularies(vocabularies: List<Vocabulary>): Result<Unit> = withContext(ioDispatcher) {
        Result.runCatching {
            vocabularyDao.updateVocabularies(vocabularies.map { it.toEntity() })
        }
    }
}
