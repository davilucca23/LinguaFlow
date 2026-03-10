package com.linguaflow.app.domain.usecase.srs

import com.linguaflow.app.domain.engine.SpacedRepetitionEngine
import com.linguaflow.app.domain.engine.SrsStats
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * UseCase for getting SRS statistics about vocabulary learning progress.
 */
class GetSrsStatsUseCase @Inject constructor(
    private val srsEngine: SpacedRepetitionEngine,
    private val vocabularyRepository: VocabularyRepository
) {
    /**
     * Get SRS statistics for all vocabulary or filtered by language.
     *
     * @param languageCode Optional language code to filter by
     * @return Flow of Result containing SRS statistics
     */
    operator fun invoke(languageCode: String? = null): Flow<Result<SrsStats>> {
        return vocabularyRepository.getAllUserVocabulary()
            .map { allCards ->
                val filteredCards = if (languageCode != null) {
                    allCards.filter { it.language.code == languageCode }
                } else {
                    allCards
                }
                
                val stats = srsEngine.calculateStats(filteredCards)
                Result.Success(stats) as Result<SrsStats>
            }
            .catch { e ->
                emit(Result.Error(Exception(e)))
            }
    }

    /**
     * Get predicted review load for the upcoming days.
     */
    fun getReviewForecast(
        languageCode: String? = null,
        daysAhead: Int = 7
    ): Flow<Result<Map<Int, Int>>> {
        return vocabularyRepository.getAllUserVocabulary()
            .map { allCards ->
                val filteredCards = if (languageCode != null) {
                    allCards.filter { it.language.code == languageCode }
                } else {
                    allCards
                }
                
                val forecast = srsEngine.predictReviewLoad(filteredCards, daysAhead)
                Result.Success(forecast) as Result<Map<Int, Int>>
            }
            .catch { e ->
                emit(Result.Error(Exception(e)))
            }
    }
}
