package com.routineflow.app

import android.app.Application
import android.os.SystemClock
import com.routineflow.app.data.RoutineDatabase
import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.timer.RoutineSessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class RoutineFlowApp : Application() {

    val repository: RoutineRepository by lazy {
        RoutineRepository(RoutineDatabase.getInstance(this).routineDao())
    }

    val sessionManager: RoutineSessionManager by lazy {
        RoutineSessionManager(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            // elapsedRealtime keeps counting through doze, unlike uptimeMillis.
            clock = SystemClock::elapsedRealtime,
            repository = repository
        )
    }
}
