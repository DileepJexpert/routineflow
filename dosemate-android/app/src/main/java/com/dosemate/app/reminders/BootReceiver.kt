package com.dosemate.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dosemate.app.DoseMateApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Re-arms the dose alarm after reboot or clock/timezone changes. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                val app = context.applicationContext as DoseMateApp
                val result = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
                    try {
                        app.alarmScheduler.refresh()
                    } finally {
                        result.finish()
                    }
                }
            }
        }
    }
}
