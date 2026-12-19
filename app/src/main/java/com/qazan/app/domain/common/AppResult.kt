package com.qazan.app.domain.common

/** Every failure the app knows how to explain to the user. */
enum class AppError {
    NETWORK,
    SERVER,
    NOT_FOUND,
    UNAUTHORIZED,
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    TOO_MANY_REQUESTS,
    UNKNOWN,
}

/** Result of a one-shot operation (save, sign in, refresh). */
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Carries an [AppError] through a Flow, where an error can only travel as an exception. */
class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.name, cause)

fun Throwable.appErrorOrUnknown(): AppError = (this as? AppException)?.error ?: AppError.UNKNOWN
