package com.example.learnapplication.ui.details

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.learnapplication.domain.Film
import com.example.learnapplication.domain.Interactor

class DetailsViewModel(private val interactor: Interactor) : ViewModel() {

    // LiveData для хранения текущего состояния фильма
    private val _film = MutableLiveData<Film>()
    val film: LiveData<Film> get() = _film

    // LiveData для отображения сообщений (Snackbar)
    private val _message = MutableLiveData<String>()
    val message: LiveData<String> get() = _message

    // Инициализируем данные фильма
    fun setFilm(film: Film) {
        _film.value = film
    }

    fun toggleFavorite() {
        val currentFilm = _film.value ?: return
        interactor.toggleFavorite(currentFilm)

        // Получаем обновленное состояние (так как в Interactor мы делаем .copy())
        val updatedFilm = currentFilm.copy(favorite = !currentFilm.favorite)
        _film.value = updatedFilm

        _message.value = if (updatedFilm.favorite) "Добавлено в избранное" else "Удалено из избранного"
    }

    fun toggleWatchLater() {
        val currentFilm = _film.value ?: return
        interactor.toggleWatchLater(currentFilm)

        val updatedFilm = currentFilm.copy(watchLater = !currentFilm.watchLater)
        _film.value = updatedFilm

        _message.value = if (updatedFilm.watchLater) "Добавлено в смотреть позже" else "Удалено из смотреть позже"
    }
}
