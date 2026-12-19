package com.qazan.app.data.timer

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.qazan.app.domain.model.TimerState
import com.qazan.app.domain.repository.CookingTimer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Starts [CookingTimerService] and shares its progress with the rest of the app. */
class CookingTimerImpl(private val context: Context) : CookingTimer {

    private val _state = MutableStateFlow<TimerState>(TimerState.Idle)
    override val state: StateFlow<TimerState> = _state.asStateFlow()

    override fun start(recipeId: String, recipeTitle: String, minutes: Int) {
        ContextCompat.startForegroundService(
            context,
            CookingTimerService.startIntent(context, recipeId, recipeTitle, minutes),
        )
    }

    override fun stop() {
        context.stopService(Intent(context, CookingTimerService::class.java))
    }

    internal fun update(state: TimerState) {
        _state.value = state
    }
}
