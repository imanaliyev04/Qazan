package com.qazan.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.qazan.app.data.common.safeCall
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.User
import com.qazan.app.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Firebase keeps the session on the device, so the user stays signed in after a restart. */
class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val ioDispatcher: CoroutineDispatcher,
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let { User(id = it.uid, email = it.email.orEmpty()) })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signIn(email: String, password: String): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeCall<Unit> { firebaseAuth.signInWithEmailAndPassword(email, password).await() }
        }

    override suspend fun signUp(email: String, password: String): AppResult<Unit> =
        withContext(ioDispatcher) {
            safeCall<Unit> { firebaseAuth.createUserWithEmailAndPassword(email, password).await() }
        }

    override suspend fun signOut() {
        withContext(ioDispatcher) { firebaseAuth.signOut() }
    }
}
