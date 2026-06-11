package com.routineflow.app.timer

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.routineflow.app.MainActivity
import com.routineflow.app.R
import com.routineflow.app.RoutineFlowApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Keeps the running routine alive while the app is backgrounded and mirrors it
 * into a persistent notification — current step, time left, and next step are
 * glanceable from the shade. Plays the system notification chime when a step
 * ends so users hear transitions without watching the screen.
 */
class RoutineTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var watchJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val placeholder = buildNotification(
            title = getString(R.string.app_name),
            text = getString(R.string.timer_starting),
            progressMax = 0,
            progressNow = 0
        )
        val type = if (Build.VERSION.SDK_INT >= 34) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, placeholder, type)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (watchJob == null) {
            watchJob = scope.launch { watchSession() }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun watchSession() {
        val manager = (application as RoutineFlowApp).sessionManager
        var lastStepIndex = -1
        var lastShown: Triple<Int, Int, Boolean>? = null
        manager.state.collect { state ->
            if (state == null || state.isFinished) {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                scope.cancel()
                return@collect
            }
            if (lastStepIndex != -1 && state.currentStepIndex > lastStepIndex) {
                playStepChime()
            }
            lastStepIndex = state.currentStepIndex
            val shown = Triple(state.currentStepIndex, state.remainingSeconds, state.isPaused)
            if (shown != lastShown) {
                lastShown = shown
                notifyState(state)
            }
        }
    }

    private fun notifyState(state: PlayerUiState) {
        val step = state.currentStep ?: return
        val timeLeft = formatSeconds(state.remainingSeconds)
        val next = state.nextStep
        val text = when {
            state.isPaused -> getString(R.string.notification_paused, timeLeft)
            next != null -> getString(R.string.notification_time_next, timeLeft, next.name)
            else -> getString(R.string.notification_time_left, timeLeft)
        }
        val title = getString(
            R.string.notification_step_title,
            state.currentStepIndex + 1,
            state.steps.size,
            step.name
        )
        val elapsed = (step.durationSeconds - state.remainingSeconds)
            .coerceIn(0, step.durationSeconds)
        val notification = buildNotification(title, text, step.durationSeconds, elapsed)
        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(
        title: String,
        text: String,
        progressMax: Int,
        progressNow: Int
    ): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .apply { if (progressMax > 0) setProgress(progressMax, progressNow, false) }
            .build()
    }

    private fun playStepChime() {
        runCatching {
            RingtoneManager.getRingtone(
                applicationContext,
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            )?.play()
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.description = getString(R.string.notification_channel_desc)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "routine_timer"
        private const val NOTIFICATION_ID = 1
    }
}
