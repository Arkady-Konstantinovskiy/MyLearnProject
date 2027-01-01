package com.example.learnapplication.ui.home

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.learnapplication.domain.Film
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.learnapplication.ui.rv_adapters.FilmListRecyclerAdapter
import com.example.learnapplication.ui.MainActivity
import com.example.learnapplication.R
import com.example.learnapplication.ui.rv_adapters.TopSpacingItemDecoration
import com.example.learnapplication.databinding.FragmentHomeBinding
import android.view.Gravity
import androidx.core.view.doOnPreDraw
import androidx.transition.TransitionManager
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Slide
import androidx.transition.TransitionSet
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.ViewModelFactory
import androidx.lifecycle.ViewModelProvider
import com.example.learnapplication.App
import android.view.ContextThemeWrapper
import androidx.appcompat.widget.PopupMenu
import javax.inject.Inject

class HomeFragment : Fragment() {

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private var shouldScrollToTop = false
    private var isHomeAnimated = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dagger заполнит viewModelFactory, предварительно собрав для неё Interactor
        App.instance.dagger.inject(this)

        // Инициализируем ViewModel с помощью внедренной фабрик
        viewModel = ViewModelProvider(this, viewModelFactory)[HomeViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initRecyckler()
        setupSearch() // Вызываем метод настройки поиска
        setupFilterButton()
        initMenuBtn()
        isHomeAnimated = false

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    private fun setupSearch() {
        // 1. Находим нашу поисковую строку
        val searchEditText = binding.searchEditTextHome

        // Вместо doOnTextChanged мы используем классический addTextChangedListener
        searchEditText.addTextChangedListener(object : TextWatcher {

            // 1. Вызывается ПЕРЕД тем, как текст изменился
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Здесь нам ничего не нужно делать, оставляем пустым
            }

            // 3. Вызывается ПОСЛЕ того, как текст изменился
            override fun afterTextChanged(s: Editable?) {
                // Здесь нам ничего не нужно делать
            }

            // 2. Вызывается в момент ИЗМЕНЕНИЯ текста (самый важный метод для поиска)
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.performSearch(s.toString()) // Просто отправляем запрос в VM
            }

        })
    }

    private fun initMenuBtn() {
        binding.toolbarHome.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.settings -> {
                    if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                        Toast.makeText(requireContext(), "Ночная тема выкл", Toast.LENGTH_SHORT).show()
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                        Toast.makeText(requireContext(), "Ночная тема вкл", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                else -> false
            }
        }
    }

    // В onViewCreated() вызовите setupFilterButton() и подпишитесь на текст кнопки:
    private fun setupFilterButton() {
        // 1. Подписываемся на изменение текста кнопки (при старте будет "Фильтр")
        viewModel.filterButtonText.observe(viewLifecycleOwner) { title ->
            binding.filterButton.text = title
        }

        // 2. Открываем выпадающий список по клику на кнопку
        binding.filterButton.setOnClickListener { buttonView ->
            showFilterPopup(buttonView)
        }
    }

    private fun showFilterPopup(anchor: View) {
        // Оборачиваем контекст в кастомную тему для всплывающего окна
        val wrapper = ContextThemeWrapper(requireContext(), R.style.CustomPopupMenu)
        val popup = PopupMenu(wrapper, anchor)
        popup.menuInflater.inflate(R.menu.filter_menu, popup.menu)

        // Узнаем, какая категория сейчас активна в SharedPreferences
        val currentCategory = viewModel.getCurrentCategory()

        // Проходимся по всем пунктам меню и выделяем активный цветом и жирным шрифтом
        for (i in 0 until popup.menu.size()) {
            val menuItem = popup.menu.getItem(i)
            val itemCategory = mapMenuIdToCategory(menuItem.itemId)

            if (itemCategory == currentCategory) {
                val spannable = android.text.SpannableString(menuItem.title)
                // Берем акцентный цвет из темы Material 3
                val highlightColor = com.google.android.material.color.MaterialColors.getColor(
                    anchor,
                    com.google.android.material.R.attr.colorPrimary
                )
                spannable.setSpan(
                    android.text.style.ForegroundColorSpan(highlightColor),
                    0,
                    spannable.length,
                    0
                )
                spannable.setSpan(
                    android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    0,
                    spannable.length,
                    0
                )
                menuItem.title = spannable
            }
        }

        // Обрабатываем выбор пункта
        popup.setOnMenuItemClickListener { item ->
            val category = mapMenuIdToCategory(item.itemId) ?: return@setOnMenuItemClickListener false
            //Ставим флаг прокрутки списка, чтобы после перерисовки списка DiffUtil не закинул позицию в списке в случайное место
            shouldScrollToTop = true
            // Передаем и ключ для API ("top_rated"), и чистое название для кнопки ("Высокий рейтинг")
            viewModel.setCategory(category, item.title.toString())
            // Опционально: очищаем строку поиска и скроллим список наверх
            binding.searchEditTextHome.text?.clear()
            binding.mainRecycler.scrollToPosition(0)
            true
        }

        popup.show()
    }

    private fun mapMenuIdToCategory(itemId: Int): String? {
        return when (itemId) {
            R.id.category_popular -> "popular"
            R.id.category_top_rated -> "top_rated"
            R.id.category_upcoming -> "upcoming"
            R.id.category_now_playing -> "now_playing"
            else -> null
        }
    }


    private fun initRecyckler() {
            filmsAdapter =
                FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
                    override fun click(film: Film) {
//                        Вариант с использованием Navigate
                        val bundle = Bundle()
                        bundle.putParcelable("film", film)
                        (activity as MainActivity).findNavController(R.id.nav_host_fragment_content_main).navigate(
                            R.id.action_nav_selections_to_nav_details, bundle)

                    }

                    override fun onFavoriteClick(film: Film, position: Int) {
                        viewModel.toggleFavorite(film) // Просто просим ViewModel изменить данные
                    }

                    override fun onWatchLaterClick(film: Film, position: Int) {
                        viewModel.toggleWatchLater(film) // Просто просим ViewModel изменить данные
                    }
                })

            val linearLayoutManager = LinearLayoutManager(requireContext())

            binding.mainRecycler.apply {
            //Присваиваем адаптер
            adapter = filmsAdapter
            //Присваиваем layoutmanager
            layoutManager = LinearLayoutManager(requireContext())
            //Применяем декоратор для отступов
            val decorator = TopSpacingItemDecoration(12)
            addItemDecoration(decorator)

                // Добавляем слушатель прокрутки для пагинации
                addOnScrollListener(object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)

                        // Реагируем только на прокрутку вниз (dy > 0)
                        if (dy > 0) {
                            val visibleItemCount = linearLayoutManager.childCount
                            val totalItemCount = linearLayoutManager.itemCount
                            val pastVisibleItems = linearLayoutManager.findFirstVisibleItemPosition()

                            // Если до конца списка осталось 4 или меньше элементов — грузим следующую страницу
                            if ((visibleItemCount + pastVisibleItems) >= totalItemCount - 4) {
                                viewModel.loadNextPage()
                            }
                        }
                    }
                })
            }
        // ПОДПИСКА: Как только во ViewModel изменятся данные, список обновится сам
        viewModel.selected.observe(viewLifecycleOwner) { list ->
            filmsAdapter.updateList(list)

            if (shouldScrollToTop) {
                binding.mainRecycler.scrollToPosition(0)
                shouldScrollToTop = false
            }

            //Лечим прыжки анимации
            //p.s: лучше не анимировать элементы интерфейса без функциональной целесообразности 
            if (list.isNotEmpty() && !isHomeAnimated) {
                isHomeAnimated = true

                if (isFirstColdStart) {
                    // Холодный старт: показываем сразу без анимации
                    isFirstColdStart = false
                    filmsAdapter.updateList(list)
                    binding.topHolder.visibility = View.VISIBLE
                    binding.mainRecycler.visibility = View.VISIBLE
                } else {
                    // Повторные открытия (переключение вкладок, возврат назад, смена темы): плавная анимация
                    val defaultAnimator = binding.mainRecycler.itemAnimator
                    binding.mainRecycler.itemAnimator = null

                    filmsAdapter.updateList(list)

                    binding.topHolder.visibility = View.INVISIBLE
                    binding.mainRecycler.visibility = View.INVISIBLE

                    binding.root.post {
                        if (_binding == null) return@post
                        binding.topHolder.visibility = View.GONE
                        binding.mainRecycler.visibility = View.GONE

                        startHomeAnimation(
                            binding.root as ViewGroup,
                            binding.mainRecycler,
                            binding.topHolder
                        )

                        binding.mainRecycler.itemAnimator = defaultAnimator
                    }
                }
            } else {
                filmsAdapter.updateList(list)
            }
        }
    }

    // При обновление ViewModel загружаем/обновляем текущие фильмы
    override fun onResume() {
        super.onResume()
        viewModel.refreshList()
    }

    private fun startHomeAnimation(
        container: ViewGroup,
        viewFromBottom: RecyclerView, // Появится снизу вверх
        viewFromTop: View     // Появится сверху вниз
    ) {
        // 1. Анимация выезда снизу вверх (начальная точка — BOTTOM)
        val slideFromBottom = Slide(Gravity.BOTTOM).apply {
            addTarget(viewFromBottom)
        }

        // 2. Анимация выезда сверху вниз (начальная точка — TOP)
        val slideFromTop = Slide(Gravity.TOP).apply {
            addTarget(viewFromTop)
        }

        // 3. Объединяем обе анимации в один набор
        val transitionSet = TransitionSet().apply {
            addTransition(slideFromBottom)
            addTransition(slideFromTop)
            duration = 500 // Длительность в миллисекундах
            interpolator = FastOutSlowInInterpolator() // Плавное замедление в конце
        }

        // Запускаем отслеживание изменений внутри контейнера
        TransitionManager.beginDelayedTransition(container, transitionSet)

        binding.topHolder.visibility = View.VISIBLE
        binding.mainRecycler.visibility = View.VISIBLE
    }

    companion object {
        private var isFirstColdStart = true
    }

}

