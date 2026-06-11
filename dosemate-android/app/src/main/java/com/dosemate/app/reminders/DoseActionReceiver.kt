package com.dosemate.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.dosemate.app.DoseMateApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Handles Taken/Skip taps straight from the reminder notification. */
class DoseActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as DoseMateApp
        val medicationId = intent.getLongExtra(EXTRA_MEDICATION_ID, -1)
        val epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, -1)
        val minuteOfDay = intent.getIntExtra(EXTRA_MINUTE_OF_DAY, -1)
        val status = intent.getStringExtra(EXTRA_STATUS)
        if (medicationId < 0 || epochDay < 0 || minuteOfDay < 0 || status == null) return
        val result = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                app.repository.setDoseStatus(medicationId, epochDay, minuteOfDay, status)
                NotificationManagerCompat.from(context)
                    .cancel(NotificationHelper.notificationId(medicationId, minuteOfDay))
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val EXTRA_MEDICATION_ID = "medication_id"
        const val EXTRA_EPOCH_DAY = "epoch_day"
        const val EXTRA_MINUTE_OF_DAY = "minute_of_day"
        const val EXTRA_STATUS = "status"
    }
}
