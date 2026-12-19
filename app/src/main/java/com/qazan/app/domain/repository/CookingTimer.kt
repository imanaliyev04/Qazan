package com.qazan.app.domain.repository

import com.qazan.app.domain.model.TimerState
import kotlinx.coroutines.flow.StateFlow

/** Countdown that keeps running while the app is in the background. */
interface CookingTimer {
    val state: StateFlow<TimerState>

    fun start(recipeId: String, recipeTitle: String, minutes: Int)
    fun stop()
}
