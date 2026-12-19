package com.qazan.app.domain.model

sealed interface TimerState {
    data object Idle : TimerState

    data class Running(
        val recipeId: String,
        val recipeTitle: String,
        val remainingSeconds: Long,
    ) : TimerState
}
