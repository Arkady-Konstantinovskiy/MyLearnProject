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
    private var currentPage = 1
    private var isLoading = false



    fun refreshList(forceNetwork: Boolean = false) {
        val cached = interactor.getCachedNetworkFilms()

        // Если кэш уже есть и мы не просили принудительно обновить с сервера — берем из кэша
        if (cached.isNotEmpty() && !forceNetwork) {
            applyFilter(cached)
        } else {
            loadNextPage(isInitial = true)
        }
    }

    // Метод для загрузки следующей страницы при прокрутке
    fun loadNextPage(isInitial: Boolean = false) {
        // Не грузим, если уже идет запрос или используется поиск
        if (isLoading || lastQuery.isNotBlank()) return

        if (isInitial) {
            currentPage = 1
        }

        isLoading = true
        interactor.getFilmsFromApi(currentPage, object : ApiCallback {
            override fun onSuccess(films: List<Film>) {
                isLoading = false
                currentPage++ // Увеличиваем счетчик для следующего запроса
                applyFilter(films)
            }

            override fun onFailure() {
                isLoading = false
                val cached = interactor.getCachedNetworkFilms()
                if (cached.isNotEmpty()) applyFilter(cached)
            }
        })
    }

    private fun applyFilter(sourceList: List<Film>) {
        val filtered = if (lastQuery.isBlank()) {
            sourceList
        } else {
            sourceList.filter { it.title.contains(lastQuery, ignoreCase = true) }
        }
        _selected.postValue(filtered)
    }

    // Текст на кнопке фильтра (живет, пока жива ViewModel / приложение)
    private val _filterButtonText = MutableLiveData("Фильтр")
    val filterButtonText: LiveData<String> get() = _filterButtonText

    // Вспомогательный метод, чтобы узнать текущую активную категорию для подсветки в меню
    fun getCurrentCategory(): String = interactor.getDefaultCategoryFromPreferences()

    fun setCategory(category: String, displayTitle: String) {
        // 1. Обновляем текст на кнопке (сохранится до закрытия приложения и при повороте экрана)
        _filterButtonText.value = displayTitle

        // 2. Если категория не менялась — повторный запрос в сеть не делаем
        if (interactor.getDefaultCategoryFromPreferences() == category) return

        // 3. Сохраняем выбор в SharedPreferences и грузим 1-ю страницу с сервера
        interactor.saveDefaultCategoryToPreferences(category)
        lastQuery = ""
        refreshList(forceNetwork = true)
    }

    fun toggleFavorite(film: Film) {
        interactor.toggleHomeFavorite(film)
        // Забираем обновленный список из единого источника и применяем текущий фильтр поиска
        applyFilter(interactor.getCachedNetworkFilms())
    }

    fun toggleWatchLater(film: Film) {
        interactor.toggleHomeWatchLater(film)
        // Забираем обновленный список из единого источника и применяем текущий фильтр поиска
        applyFilter(interactor.getCachedNetworkFilms())
    }

    fun performSearch(query: String) {
        lastQuery = query
        // Фильтруем уже загруженный кэш без обращения к сети
        applyFilter(interactor.getCachedNetworkFilms())
    }

    interface ApiCallback {
        fun onSuccess(films: List<Film>)
        fun onFailure()
    }

}
