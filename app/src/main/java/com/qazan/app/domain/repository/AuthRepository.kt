package com.qazan.app.domain.repository

import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the signed-in user, or null when nobody is signed in. */
    val currentUser: Flow<User?>

    suspend fun signIn(email: String, password: String): AppResult<Unit>
    suspend fun signUp(email: String, password: String): AppResult<Unit>
    suspend fun signOut()
}
