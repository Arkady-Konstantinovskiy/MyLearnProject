package com.example.learnapplication.ui.favorites

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.learnapplication.domain.Film
import com.example.learnapplication.ui.rv_adapters.FilmListRecyclerAdapter
import com.example.learnapplication.ui.MainActivity
import com.example.learnapplication.R
import com.example.learnapplication.ui.rv_adapters.TopSpacingItemDecoration
import com.example.learnapplication.databinding.FragmentFavoritesBinding
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.data.MainRepository
import androidx.lifecycle.ViewModelProvider
import com.example.learnapplication.App
import com.example.learnapplication.ui.ViewModelFactory


class FavoritesFragment : Fragment() {
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: FavoritesViewModel
    private lateinit var filmsAdapter: FilmListRecyclerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализируем зависимости (в реальных проектах это делает Hilt/Koin)
        val interactor = App.instance.interactor

        // Инициализируем ViewModel через фабрику
        val factory = ViewModelFactory(interactor)
        viewModel = ViewModelProvider(this, factory)[FavoritesViewModel::class.java]
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initRecyckler()
        setupSearch() // Вызываем метод настройки поиска
        initMenuBtn()
        val icons = listOf(
            binding.iconAnim1,
            binding.iconAnim2,
            binding.iconAnim3,
            binding.iconAnim4,
            binding.iconAnim5
        )
        // Запускаем после того, как разметка отрисуется
        view.post {
            favoriteAnimation(icons)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initRecyckler() {
            filmsAdapter =
                FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
                    override fun click(film: Film) {
//                        Вариант с использованием Navigate
                        val bundle = Bundle()
                        bundle.putParcelable("film", film)
                        (activity as MainActivity).findNavController(R.id.nav_host_fragment_content_main)
                            .navigate(
                                R.id.action_nav_favorites_to_nav_details, bundle
                            )

                    }

                    override fun onFavoriteClick(
                        film: Film,
                        position: Int
                    ) {
                        viewModel.toggleFavorite(film) // Просто просим ViewModel изменить данные
                    }

                    override fun onWatchLaterClick(
                        film: Film,
                        position: Int
                    ) {
                        viewModel.toggleWatchLater(film) // Просто просим ViewModel изменить данные

                    }
                })
            binding.favoritesRecycler.apply {
                //Присваиваем адаптер
                adapter = filmsAdapter
                //Присваиваем layoutmanager
                layoutManager = LinearLayoutManager(requireContext())
                //Применяем декоратор для отступов
                val decorator = TopSpacingItemDecoration(12)
                addItemDecoration(decorator)
            }
            // ПОДПИСКА: Как только во ViewModel изменятся данные, список обновится сам
            viewModel.favorites.observe(viewLifecycleOwner) { list ->
                filmsAdapter.updateList(list)
            }
    }



    private fun setupSearch() {
        // 1. Находим нашу поисковую строку
        val searchEditText = binding.searchEditTextFavorite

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
        binding.toolbarFavorite.setOnMenuItemClickListener {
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

    // При обновление ViewModel загружаем/обновляем текущие фильмы
    override fun onResume() {
        super.onResume()
        viewModel.refreshList()
    }

    private fun favoriteAnimation(icons: List<View>) {
        icons.forEachIndexed { index, icon ->
            // Базовое направление: вправо (по X) и вверх (отрицательный Y)
            // Добавляем случайный разброс для естественности
            val targetX = 0f + (-200..200).random()
            val targetY = -600f + (-300..300).random()
            val randomRotation = (-90..90).random().toFloat()

            icon.animate()
                .translationX(targetX)
                .translationY(targetY)
                .rotation(randomRotation)
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(600L) // Длительность полета в мс
                .setStartDelay(index * 60L) // Небольшая задержка между вылетом иконок
                .setInterpolator(DecelerateInterpolator()) // Плавное замедление в конце
                .withEndAction {
                    // Опционально: плавное исчезновение после приземления
                    icon.animate()
                        .alpha(0f)
                        .setDuration(200L)
                        .start()
                }
                .start()
        }
    }

}