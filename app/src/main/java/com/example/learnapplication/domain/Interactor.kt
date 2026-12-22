package com.example.learnapplication.domain

import com.example.learnapplication.data.MainRepository

class Interactor(val repo: MainRepository) {

    // Логика переключения "Избранное"
    fun toggleFavorite(film: Film) {
        // Находим индекс фильма в списке репозитория
        val index = repo.filmsDataBase.indexOfFirst { it.title == film.title }
        if (index != -1) {
            // Создаем обновленную копию объекта
            val updatedFilm = repo.filmsDataBase[index].copy(favorite = !repo.filmsDataBase[index].favorite)
            // Обновляем элемент в репозитории
            repo.filmsDataBase[index] = updatedFilm
        }

    }

    // Логика переключения "Смотреть позже"
    fun toggleWatchLater(film: Film) {
        val index = repo.filmsDataBase.indexOfFirst { it.title == film.title }
        if (index != -1) {
            val updatedFilm = repo.filmsDataBase[index].copy(watchLater = !repo.filmsDataBase[index].watchLater)
            repo.filmsDataBase[index] = updatedFilm
        }
    }

    // Метод для получения текущего списка
    fun getAllFilms(): List<Film> {
        return repo.filmsDataBase
    }
    // Метод для получения только фильмов "Смотреть позже"
    fun getWatchLaterFilms(): List<Film> {
        return repo.filmsDataBase.filter { it.watchLater }
    }
    // Метод для получения только фильмов "Избранное"
    fun getFavoritesFilms(): List<Film> {
        return repo.filmsDataBase.filter { it.favorite }
    }

    fun getFilmByTitle(title: String): Film? {
        return repo.filmsDataBase.find { it.title == title }
    }

}
