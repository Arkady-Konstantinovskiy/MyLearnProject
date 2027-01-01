package com.example.learnapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.learnapplication.App
import com.example.learnapplication.ui.favorites.FavoritesViewModel
import com.example.learnapplication.ui.watch_later.WatchLaterViewModel
import com.example.learnapplication.ui.home.HomeViewModel
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.details.DetailsViewModel

class ViewModelFactory(private val interactor: Interactor) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass.name) {
            // Проверяем, какой класс запрошен, и возвращаем нужную ViewModel
            FavoritesViewModel::class.java.name -> FavoritesViewModel(interactor) as T
            HomeViewModel::class.java.name -> HomeViewModel(interactor) as T
            WatchLaterViewModel::class.java.name -> WatchLaterViewModel(interactor) as T
            DetailsViewModel::class.java.name -> DetailsViewModel(interactor) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
