package com.routineflow.app

import android.app.Application
import com.routineflow.app.data.RoutineDatabase
import com.routineflow.app.data.RoutineRepository

class RoutineFlowApp : Application() {

    val repository: RoutineRepository by lazy {
        RoutineRepository(RoutineDatabase.getInstance(this).routineDao())
    }
}
