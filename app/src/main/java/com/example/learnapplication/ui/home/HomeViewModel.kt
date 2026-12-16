package com.example.learnapplication.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.learnapplication.domain.Film
import com.example.learnapplication.domain.Interactor

class HomeViewModel(private val interactor: Interactor) : ViewModel() {

    // _favorites — это внутренний (private) LiveData, который можно менять только внутри ViewModel
    private val _selected = MutableLiveData<List<Film>>()

    // public LiveData — это то, что будет "слушать" Fragment (только для чтения)
    val selected: LiveData<List<Film>> get() = _selected

    // Поле для результатов поиска
    private var lastQuery: String = ""

    init {
        // При создании ViewModel сразу загружаем текущие избранные фильмы
        refreshList()
    }

    fun refreshList() {
        // Если был поиск, обновляем список с учетом фильтра по поиску
        _selected.value = interactor.getAllFilms().filter {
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
        val filtered = interactor.getAllFilms().filter {
            it.title.contains(query, ignoreCase = true)
        }
        _selected.value = filtered
    }

}
