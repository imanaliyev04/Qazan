package com.qazan.app.presentation.common

import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.common.AppResult

/** What a data screen can show. The same four states are used on every screen. */
sealed interface ContentState<out T> {
    data object Loading : ContentState<Nothing>
    data object Empty : ContentState<Nothing>
    data class Error(val error: AppError) : ContentState<Nothing>
    data class Success<out T>(val data: T) : ContentState<T>
}

/** Progress of a request that updates the cache. */
sealed interface RefreshState {
    data object Running : RefreshState
    data object Done : RefreshState
    data class Failed(val error: AppError) : RefreshState
}

fun AppResult<*>.toRefreshState(): RefreshState = when (this) {
    is AppResult.Success -> RefreshState.Done
    is AppResult.Failure -> RefreshState.Failed(error)
}

/** Cached data always wins: an error is shown only when there is nothing else to show. */
fun <T : Any> cachedContent(cached: T?, refresh: RefreshState): ContentState<T> = when {
    cached != null -> ContentState.Success(cached)
    refresh is RefreshState.Failed -> ContentState.Error(refresh.error)
    refresh is RefreshState.Running -> ContentState.Loading
    else -> ContentState.Empty
}
