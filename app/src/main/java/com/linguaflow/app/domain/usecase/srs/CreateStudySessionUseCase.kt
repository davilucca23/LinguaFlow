package com.linguaflow.app.domain.usecase.srs

import com.linguaflow.app.domain.engine.SpacedRepetitionEngine
import com.linguaflow.app.domain.engine.StudySession
import com.linguaflow.app.domain.repository.VocabularyRepository
import com.linguaflow.app.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * UseCase for creating an optimal study session.
 * Combines new cards, learning cards, and review cards into a balanced session.
 */
class CreateStudySessionUseCase @Inject constructor(
    private val srsEngine: SpacedRepetitionEngine,
    private val vocabularyRepository: VocabularyRepository
) {
    /**
     * Create a study session with the specified number of cards.
     *
     * @param languageCode Optional language code to filter by
     * @param maxCards Maximum number of cards in the session
     * @return Flow of Result containing the study session
     */
    operator fun invoke(
        languageCode: String? = null,
        maxCards: Int = 20
    ): Flow<Result<StudySession>> {
        return vocabularyRepository.getAllUserVocabulary()
            .map { allCards ->
                val filteredCards = if (languageCode != null) {
                    allCards.filter { it.language.code == languageCode }
                } else {
                    allCards
                }
                
                val session = srsEngine.createStudySession(filteredCards, maxCards)
                Result.Success(session) as Result<StudySession>
            }
            .catch { e ->
                emit(Result.Error(Exception(e)))
            }
    }
}
