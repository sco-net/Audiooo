package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.audiooo.player.AudioooApplication
import com.audiooo.player.di.AppContainer

/** Gives view model factories access to the app-wide dependency graph. */
internal val CreationExtras.appContainer: AppContainer
    get() = (this[APPLICATION_KEY] as AudioooApplication).container
