package com.dosemate.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.dosemate.app.data.MedRepository
import com.dosemate.app.domain.DosePlanner
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Keeps exactly one alarm armed: the next dose across all medications.
 * When it fires, ReminderReceiver notifies and re-arms the next one.
 */
class AlarmScheduler(
    private val context: Context,
    private val repository: MedRepository
) {

    suspend fun refresh(after: LocalDateTime = LocalDateTime.now()) {
        val meds = repository.getMedsWithTimes()
        val next = DosePlanner.nextDoseAt(meds, after)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        if (next == null) {
            alarmManager.cancel(pendingIntent())
            return
        }
        val minuteOfDay = next.hour * 60 + next.minute
        val intent = pendingIntent(
            epochDay = next.toLocalDate().toEpochDay(),
            minuteOfDay = minuteOfDay
        )
        val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val canExact = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAt, intent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
            }
        } catch (_: SecurityException) {
            // Exact-alarm access revoked between check and call.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        }
    }

    private fun pendingIntent(epochDay: Long = 0, minuteOfDay: Int = 0): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, ReminderReceiver::class.java)
                .putExtra(ReminderReceiver.EXTRA_EPOCH_DAY, epochDay)
                .putExtra(ReminderReceiver.EXTRA_MINUTE_OF_DAY, minuteOfDay),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
