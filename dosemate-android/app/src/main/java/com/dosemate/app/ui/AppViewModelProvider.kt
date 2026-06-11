package com.dosemate.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dosemate.app.DoseMateApp
import com.dosemate.app.ui.editor.MedEditorViewModel
import com.dosemate.app.ui.meds.MedListViewModel
import com.dosemate.app.ui.today.TodayViewModel

object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            TodayViewModel(doseMateApp().repository)
        }
        initializer {
            MedListViewModel(
                repository = doseMateApp().repository,
                alarmScheduler = doseMateApp().alarmScheduler
            )
        }
        initializer {
            MedEditorViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = doseMateApp().repository,
                alarmScheduler = doseMateApp().alarmScheduler
            )
        }
    }

    private fun CreationExtras.doseMateApp(): DoseMateApp =
        (this[APPLICATION_KEY] as DoseMateApp)
}
