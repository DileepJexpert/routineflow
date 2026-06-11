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
            RoutineListViewModel(
                repository = routineFlowApp().repository,
                sessionManager = routineFlowApp().sessionManager
            )
        }
        initializer {
            RoutineBuilderViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = routineFlowApp().repository
            )
        }
        initializer {
            RoutinePlayerViewModel(
                savedStateHandle = createSavedStateHandle(),
                sessionManager = routineFlowApp().sessionManager
            )
        }
    }

    private fun CreationExtras.routineFlowApp(): RoutineFlowApp =
        (this[APPLICATION_KEY] as RoutineFlowApp)
}
