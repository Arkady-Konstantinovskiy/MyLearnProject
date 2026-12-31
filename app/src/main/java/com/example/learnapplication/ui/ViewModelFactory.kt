package com.example.learnapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.details.DetailsViewModel
import com.example.learnapplication.ui.favorites.FavoritesViewModel
import com.example.learnapplication.ui.home.HomeViewModel
import com.example.learnapplication.ui.watch_later.WatchLaterViewModel
import javax.inject.Inject

// Dagger теперь сам знает, как создать ViewModelFactory, взяв Interactor из DomainModule
class ViewModelFactory @Inject constructor(
    private val interactor: Interactor
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            FavoritesViewModel::class.java -> FavoritesViewModel(interactor) as T
            HomeViewModel::class.java -> HomeViewModel(interactor) as T
            WatchLaterViewModel::class.java -> WatchLaterViewModel(interactor) as T
            DetailsViewModel::class.java -> DetailsViewModel(interactor) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

