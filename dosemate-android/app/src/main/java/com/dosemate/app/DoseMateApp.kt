package com.dosemate.app

import android.app.Application
import com.dosemate.app.data.MedDatabase
import com.dosemate.app.data.MedRepository
import com.dosemate.app.reminders.AlarmScheduler

class DoseMateApp : Application() {

    val repository: MedRepository by lazy {
        MedRepository(MedDatabase.getInstance(this).medicationDao())
    }

    val alarmScheduler: AlarmScheduler by lazy {
        AlarmScheduler(this, repository)
    }
}
