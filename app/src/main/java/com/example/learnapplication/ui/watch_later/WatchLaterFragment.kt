package com.example.learnapplication.ui.watch_later

import android.os.Bundle
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.learnapplication.databinding.FragmentWatchLaterBinding
import android.animation.Animator
import android.animation.ValueAnimator
import android.graphics.drawable.Animatable
import android.animation.AnimatorListenerAdapter
import android.text.TextWatcher
import androidx.core.view.doOnLayout
import androidx.lifecycle.ViewModelProvider
import com.example.learnapplication.App
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.ViewModelFactory
import com.example.learnapplication.ui.home.HomeViewModel
import kotlin.math.hypot

class WatchLaterFragment : Fragment() {
    private var _binding: FragmentWatchLaterBinding? = null
    private val binding get() = _binding!!
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    private lateinit var viewModel: WatchLaterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализируем зависимости (в реальных проектах это делает Hilt/Koin)
        val interactor = App.instance.interactor

        // Инициализируем ViewModel через фабрику
        val factory = ViewModelFactory(interactor)
        viewModel = ViewModelProvider(this, factory)[WatchLaterViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchLaterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initRecyckler()
        setupSearch() // Вызываем метод настройки поиска
        initMenuBtn()
        // Ждем, пока layout получит реальные размеры width и height
        binding.rootCircularLayout.doOnLayout {
            watchLaterAnimation()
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
                            R.id.action_nav_watch_later_to_nav_details, bundle
                        )

                }

                override fun onFavoriteClick(film: Film, position: Int) {
                    viewModel.toggleFavorite(film) // Просто просим ViewModel изменить данные
                }

                override fun onWatchLaterClick(film: Film, position: Int) {
                    viewModel.toggleWatchLater(film) // Просто просим ViewModel изменить данные
                }

            })
        binding.watchLaterRecycler.apply {
            //Присваиваем адаптер
            adapter = filmsAdapter
            //Присваиваем layoutmanager
            layoutManager = LinearLayoutManager(requireContext())
            //Применяем декоратор для отступов
            val decorator = TopSpacingItemDecoration(12)
            addItemDecoration(decorator)
        }
        // ПОДПИСКА: Как только во ViewModel изменятся данные, список обновится сам
        viewModel.watchLater.observe(viewLifecycleOwner) { list ->
            filmsAdapter.updateList(list)
        }
    }

    // При обновление ViewModel загружаем/обновляем текущие фильмы
    override fun onResume() {
        super.onResume()
        viewModel.refreshList()
    }

    private fun setupSearch() {
        // 1. Находим нашу поисковую строку
        val searchEditText = binding.searchEditTextWatchLater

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
        binding.toolbarWatchLater.setOnMenuItemClickListener {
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

    private fun watchLaterAnimation() {
        val circularLayout = binding.rootCircularLayout
        val watchImageView = binding.watchAnimation
        val avd = watchImageView.drawable

        // Используем половину ширины и высоты, так как круг растет из центра
        val maxRadius = hypot(circularLayout.width / 2.0, circularLayout.height / 2.0).toFloat()

        val radiusAnimator = ValueAnimator.ofFloat(0f, maxRadius).apply {
            duration = 500
            addUpdateListener { animation ->
                circularLayout.setReveal(animation.animatedValue as Float)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animation: Animator) {
                    (avd as? Animatable)?.start()
                }

                override fun onAnimationEnd(animation: Animator) {
                    circularLayout.disableReveal() // Отключаем обрезку после завершения
                    watchImageView.animate()
                        .alpha(0f)
                        .setDuration(100)
                        .withEndAction { watchImageView.visibility = View.GONE }
                        .start()
                }
            })
        }

        radiusAnimator.start()
    }


}