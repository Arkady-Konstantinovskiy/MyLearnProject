package com.example.learnapplication.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.learnapplication.domain.Film
import com.example.learnapplication.domain.Interactor

class FavoritesViewModel(private val interactor: Interactor) : ViewModel() {

    // _favorites — это внутренний (private) LiveData, который можно менять только внутри ViewModel
    private val _favorites = MutableLiveData<List<Film>>()

    // public LiveData — это то, что будет "слушать" Fragment (только для чтения)
    val favorites: LiveData<List<Film>> get() = _favorites

    // Список для результатов поиска
    private var lastQuery: String = ""

    init {
        // При создании ViewModel сразу загружаем текущие избранные фильмы
        refreshList()
    }

    fun refreshList() {
        // Если был поиск, обновляем список с учетом фильтра по поиску
        _favorites.value = interactor.getFavoritesFilms().filter {
            it.title.contains(lastQuery, ignoreCase = true)
        }
    }

    fun toggleFavorite(film: Film) {
        interactor.toggleFavorite(film)
        refreshList() // Обновляем данные
    }

    fun toggleWatchLater(film: Film) {
        interactor.toggleWatchLater(film)
        refreshList() // Обновляем данные
    }

    fun performSearch(query: String) {
        lastQuery = query
        val filtered = interactor.getFavoritesFilms().filter {
            it.title.contains(query, ignoreCase = true)
        }
        _favorites.value = filtered
    }

}