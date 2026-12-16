package com.example.learnapplication.ui.watch_later

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.learnapplication.domain.Film
import com.example.learnapplication.domain.Interactor

class WatchLaterViewModel(private val interactor: Interactor) : ViewModel() {
    private val _watchLater = MutableLiveData<List<Film>>()
    val watchLater: LiveData<List<Film>> get() = _watchLater
    // Поле для результатов поиска
    private var lastQuery: String = ""

    init {
        refreshList()
    }

    fun refreshList() {
        // Если был поиск, обновляем список с учетом фильтра по поиску
        _watchLater.value = interactor.getWatchLaterFilms().filter {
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
        val filtered = interactor.getWatchLaterFilms().filter {
            it.title.contains(query, ignoreCase = true)
        }
        _watchLater.value = filtered
    }

}
