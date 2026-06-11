package com.merapanchang.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.merapanchang.app.PanchangApp
import com.merapanchang.app.ui.festivals.FestivalsViewModel
import com.merapanchang.app.ui.today.TodayViewModel

object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            TodayViewModel(panchangApp().settings)
        }
        initializer {
            FestivalsViewModel(panchangApp().settings)
        }
    }

    private fun CreationExtras.panchangApp(): PanchangApp =
        (this[APPLICATION_KEY] as PanchangApp)
}
