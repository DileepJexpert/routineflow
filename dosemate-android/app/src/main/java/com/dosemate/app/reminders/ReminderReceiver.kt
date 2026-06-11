package com.dosemate.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dosemate.app.DoseMateApp
import com.dosemate.app.domain.DosePlanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Fires at the scheduled dose time: notifies every due dose, then re-arms. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as DoseMateApp
        val epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, 0)
        val minuteOfDay = intent.getIntExtra(EXTRA_MINUTE_OF_DAY, -1)
        if (minuteOfDay < 0) return
        val result = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                val meds = app.repository.getMedsWithTimes()
                DosePlanner.dosesAtMinute(meds, minuteOfDay).forEach { medication ->
                    NotificationHelper.showDoseReminder(
                        context, medication, epochDay, minuteOfDay
                    )
                }
                app.alarmScheduler.refresh()
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val EXTRA_EPOCH_DAY = "epoch_day"
        const val EXTRA_MINUTE_OF_DAY = "minute_of_day"
    }
}
