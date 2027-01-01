package com.example.learnapplication.domain

import com.example.learnapplication.API
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.data.TmdbApi
import com.example.learnapplication.data.entity.TmdbResults
import com.example.learnapplication.data.preferenes.PreferenceProvider
import com.example.learnapplication.ui.home.HomeViewModel
import com.example.learnapplication.utils.Converter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Interactor(
    private val repo: MainRepository,
    private val retrofitService: TmdbApi,
    private val preferences: PreferenceProvider
) {

    // Кэш фильмов, загруженных с сервера (источник данных для HomeFragment)
    private val networkFilmsCache = mutableListOf<Film>()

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

    fun toggleHomeFavorite(film: Film) {
        val index = repo.filmsDataBase.indexOfFirst { it.title == film.title }
        if (index != -1) {
            // Фильм уже есть в базе — меняем флаг
            val current = repo.filmsDataBase[index]
            val updated = current.copy(favorite = !current.favorite)

            // Если фильм больше ни в избранном, ни в "смотреть позже" — удаляем из базы
            if (!updated.favorite && !updated.watchLater) {
                repo.filmsDataBase.removeAt(index)
            } else {
                repo.filmsDataBase[index] = updated
            }
        } else {
            // Фильма нет в базе (пришел из сети) — добавляем с favorite = true
            repo.filmsDataBase.add(film.copy(favorite = true))
        }
    }

    fun toggleHomeWatchLater(film: Film) {
        val index = repo.filmsDataBase.indexOfFirst { it.title == film.title }
        if (index != -1) {
            val current = repo.filmsDataBase[index]
            val updated = current.copy(watchLater = !current.watchLater)

            if (!updated.favorite && !updated.watchLater) {
                repo.filmsDataBase.removeAt(index)
            } else {
                repo.filmsDataBase[index] = updated
            }
        } else {
            repo.filmsDataBase.add(film.copy(watchLater = true))
        }
    }

    fun getFilmsFromApi(page: Int, callback: HomeViewModel.ApiCallback) {
        // Берем сохраненную категорию из SharedPreferences (например, "popular", "top_rated" и т.д.)
        val category = getDefaultCategoryFromPreferences()

        retrofitService.getFilms(category, API.KEY, "ru-RU", page).enqueue(object : Callback<TmdbResults> {
            override fun onResponse(call: Call<TmdbResults>, response: Response<TmdbResults>) {
                val apiFilms = Converter.convertApiListToDTOList(response.body()?.tmdbFilms)

                // Если загружаем 1-ю страницу заново — очищаем старый кэш
                if (page == 1) {
                    networkFilmsCache.clear()
                }

                // Добавляем только те фильмы, которых еще нет в кэше (защита от дублей)
                val existingTitles = networkFilmsCache.map { it.title }.toSet()
                val newUniqueFilms = apiFilms.filter { it.title !in existingTitles }
                networkFilmsCache.addAll(newUniqueFilms)

                // Возвращаем синхронизированный с локальной БД общий список
                callback.onSuccess(getCachedNetworkFilms())
            }

            override fun onFailure(call: Call<TmdbResults>, t: Throwable) {
                //В случае провала вызываем другой метод коллбека
                callback.onFailure()
            }
        })
    }

    // Методы для работы с выбранной сортировкой фильмов из ViewModel
    fun saveDefaultCategoryToPreferences(category: String) {
        preferences.saveDefaultCategory(category)
    }

    fun getDefaultCategoryFromPreferences(): String {
        return preferences.getDefaultCategory()
    }

    private fun syncWithDatabase(films: List<Film>): List<Film> {
        return films.map { film ->
            val savedFilm = repo.filmsDataBase.find { it.title == film.title }
            film.copy(
                favorite = savedFilm?.favorite ?: false,
                watchLater = savedFilm?.watchLater ?: false
            )
        }
    }

    // Метод возвращает актуальный сетевой кэш без запроса в интернет
    fun getCachedNetworkFilms(): List<Film> {
        // Синхронизируем весь накопленный список с локальной базой
        for (i in networkFilmsCache.indices) {
            val film = networkFilmsCache[i]
            // При возврате заново сверяем с БД на случай, если фильм убрали из favorite/watchLater на другом экране
            val savedFilm = repo.filmsDataBase.find { it.title == film.title }
            networkFilmsCache[i] = film.copy(
                favorite = savedFilm?.favorite ?: false,
                watchLater = savedFilm?.watchLater ?: false
            )
        }
        return networkFilmsCache.toList() // Возвращаем неизменяемую копию для безопасности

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
