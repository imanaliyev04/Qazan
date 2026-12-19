package com.qazan.app.data.timer

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import com.qazan.app.domain.model.TimerState
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Foreground service with the countdown. A ViewModel cannot do this job: it is destroyed with its
 * screen, while dinner keeps cooking.
 */
class CookingTimerService : Service() {

    private val timer: CookingTimerImpl by inject()
    private val notifications: TimerNotifications by inject()

    // A service has no viewModelScope, so it owns a scope and cancels it in onDestroy.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var countdown: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startCountdown(
                recipeId = intent.getStringExtra(EXTRA_RECIPE_ID).orEmpty(),
                recipeTitle = intent.getStringExtra(EXTRA_RECIPE_TITLE).orEmpty(),
                minutes = intent.getIntExtra(EXTRA_MINUTES, 1),
            )
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startCountdown(recipeId: String, recipeTitle: String, minutes: Int) {
        val durationMillis = TimeUnit.MINUTES.toMillis(minutes.toLong())
        val endTime = SystemClock.elapsedRealtime() + durationMillis

        notifications.createChannels()
        ServiceCompat.startForeground(
            this,
            TimerNotifications.RUNNING_ID,
            notifications.running(recipeTitle, durationMillis),
            foregroundServiceType(),
        )
        acquireWakeLock(durationMillis)

        countdown?.cancel()
        countdown = scope.launch {
            // Time left is computed from the clock, so small delays never add up.
            var remainingMillis = durationMillis
            while (remainingMillis > 0) {
                val seconds = (remainingMillis + MILLIS_IN_SECOND - 1) / MILLIS_IN_SECOND
                timer.update(TimerState.Running(recipeId, recipeTitle, seconds))
                delay(minOf(remainingMillis, MILLIS_IN_SECOND))
                remainingMillis = endTime - SystemClock.elapsedRealtime()
            }
            notifications.showFinished(recipeTitle)
            stopSelf()
        }
    }

    /** Keeps the CPU awake while the screen is off. The timeout releases it in any case. */
    private fun acquireWakeLock(durationMillis: Long) {
        releaseWakeLock()
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "qazan:cooking-timer")
            .apply { acquire(durationMillis + WAKE_LOCK_RESERVE_MILLIS) }
    }

    private fun releaseWakeLock() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }

    private fun foregroundServiceType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }

    override fun onDestroy() {
        scope.cancel()
        releaseWakeLock()
        timer.update(TimerState.Idle)
        super.onDestroy()
    }

    companion object {
        private const val ACTION_START = "com.qazan.app.timer.START"
        private const val ACTION_STOP = "com.qazan.app.timer.STOP"
        private const val EXTRA_RECIPE_ID = "recipe_id"
        private const val EXTRA_RECIPE_TITLE = "recipe_title"
        private const val EXTRA_MINUTES = "minutes"
        private const val MILLIS_IN_SECOND = 1_000L
        private const val WAKE_LOCK_RESERVE_MILLIS = 10_000L

        fun startIntent(context: Context, recipeId: String, recipeTitle: String, minutes: Int): Intent =
            Intent(context, CookingTimerService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_RECIPE_ID, recipeId)
                .putExtra(EXTRA_RECIPE_TITLE, recipeTitle)
                .putExtra(EXTRA_MINUTES, minutes)

        fun stopIntent(context: Context): Intent =
            Intent(context, CookingTimerService::class.java).setAction(ACTION_STOP)
    }
}
