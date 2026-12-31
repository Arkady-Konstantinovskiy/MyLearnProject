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
import javax.inject.Inject

class HomeFragment : Fragment() {

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel
    private lateinit var filmsAdapter: FilmListRecyclerAdapter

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
        initMenuBtn()
        // Гарантируем, что перед анимацией элементы точно скрыты
        // Это предотвратит "прыжок" анимации при возвращение на экран
        binding.topHolder.visibility = View.GONE
        binding.mainRecycler.visibility = View.GONE
        // Ждем, пока макет измерится перед первым кадром
        view.doOnPreDraw {
            startHomeAnimation(binding.mainRecycler.rootView as ViewGroup,
                                binding.mainRecycler,
                                binding.topHolder)
        }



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

}

