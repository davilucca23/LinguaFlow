package com.linguaflow.app.domain.usecase.user

import com.linguaflow.app.domain.model.User
import com.linguaflow.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get the current logged-in user.
 */
class GetCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<User?> = userRepository.getCurrentUser()
}
