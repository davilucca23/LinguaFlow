package com.linguaflow.app.domain.usecase.srs

import com.linguaflow.app.domain.engine.SpacedRepetitionEngine
import com.linguaflow.app.domain.model.Vocabulary
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * UseCase for getting vocabulary cards that are due for review today.
 */
class GetDueCardsUseCase @Inject constructor(
    private val srsEngine: SpacedRepetitionEngine,
    private val vocabularyRepository: VocabularyRepository
) {
    /**
     * Get cards due for review, optionally filtered by language.
     *
     * @param languageCode Optional language code to filter by
     * @param maxCards Maximum number of cards to return
     * @return Flow of Result containing due vocabulary cards
     */
    operator fun invoke(
        languageCode: String? = null,
        maxCards: Int = 100
    ): Flow<Result<List<Vocabulary>>> {
        return vocabularyRepository.getAllUserVocabulary()
            .map { allCards ->
                val filteredCards = if (languageCode != null) {
                    allCards.filter { it.language.code == languageCode }
                } else {
                    allCards
                }
                
                val dueCards = srsEngine.getDueCards(filteredCards, maxCards)
                Result.Success(dueCards) as Result<List<Vocabulary>>
            }
            .catch { e ->
                emit(Result.Error(Exception(e)))
            }
    }

    /**
     * Get the count of cards due for review today.
     */
    fun getDueCount(languageCode: String? = null): Flow<Int> {
        return vocabularyRepository.getAllUserVocabulary()
            .map { allCards ->
                val filteredCards = if (languageCode != null) {
                    allCards.filter { it.language.code == languageCode }
                } else {
                    allCards
                }
                srsEngine.getDueCards(filteredCards).size
            }
    }
}
