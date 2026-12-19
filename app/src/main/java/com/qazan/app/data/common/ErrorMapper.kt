package com.qazan.app.data.common

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.common.AppException
import com.qazan.app.domain.common.AppResult
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Turns library exceptions into [AppError], so the upper layers never see Retrofit or Firebase. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is FirebaseNetworkException -> AppError.NETWORK
    is FirebaseTooManyRequestsException -> AppError.TOO_MANY_REQUESTS
    // The weak password exception extends the invalid credentials one, so it is checked first.
    is FirebaseAuthWeakPasswordException -> AppError.WEAK_PASSWORD
    is FirebaseAuthInvalidCredentialsException,
    is FirebaseAuthInvalidUserException -> AppError.INVALID_CREDENTIALS
    is FirebaseAuthUserCollisionException -> AppError.EMAIL_IN_USE
    is FirebaseFirestoreException -> toFirestoreError()
    is HttpException, is SerializationException -> AppError.SERVER
    is IOException -> AppError.NETWORK
    else -> AppError.UNKNOWN
}

private fun FirebaseFirestoreException.toFirestoreError(): AppError = when (code) {
    FirebaseFirestoreException.Code.PERMISSION_DENIED,
    FirebaseFirestoreException.Code.UNAUTHENTICATED -> AppError.UNAUTHORIZED
    FirebaseFirestoreException.Code.UNAVAILABLE -> AppError.NETWORK
    else -> AppError.SERVER
}

/** Runs a one-shot operation and returns its failure as a value. Cancellation is not a failure. */
suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    AppResult.Failure(e.toAppError())
}

fun <T> Flow<T>.mapErrors(): Flow<T> = catch { throw AppException(it.toAppError(), it) }
