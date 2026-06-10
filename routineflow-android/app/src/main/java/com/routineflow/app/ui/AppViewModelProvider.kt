package com.routineflow.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.routineflow.app.RoutineFlowApp
import com.routineflow.app.ui.builder.RoutineBuilderViewModel
import com.routineflow.app.ui.player.RoutinePlayerViewModel
import com.routineflow.app.ui.routines.RoutineListViewModel

object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            RoutineListViewModel(routineFlowApp().repository)
        }
        initializer {
            RoutineBuilderViewModel(routineFlowApp().repository)
        }
        initializer {
            RoutinePlayerViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = routineFlowApp().repository
            )
        }
    }

    private fun CreationExtras.routineFlowApp(): RoutineFlowApp =
        (this[APPLICATION_KEY] as RoutineFlowApp)
}
