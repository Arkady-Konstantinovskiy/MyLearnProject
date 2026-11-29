package com.example.learnapplication.ui.home.watch_later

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
import com.example.learnapplication.Film
import com.example.learnapplication.FilmListRecyclerAdapter
import com.example.learnapplication.MainActivity
import com.example.learnapplication.R
import com.example.learnapplication.TopSpacingItemDecoration
import com.example.learnapplication.databinding.FragmentWatchLaterBinding
import android.animation.Animator
import android.animation.ValueAnimator
import android.graphics.drawable.Animatable
import android.animation.AnimatorListenerAdapter
import androidx.core.view.doOnLayout
import kotlin.math.hypot

class WatchLaterFragment : Fragment() {
    private var _binding: FragmentWatchLaterBinding? = null
    private val binding get() = _binding!!
    private lateinit var filmsAdapter: FilmListRecyclerAdapter
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchLaterBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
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
        binding.watchLaterRecycler.apply {
            filmsAdapter =
                FilmListRecyclerAdapter(object : FilmListRecyclerAdapter.OnItemClickListener {
                    override fun click(film: Film) {
//                        Вариант с использованием Navigate
                        val bundle = Bundle()
                        bundle.putParcelable("film", film)
                        (activity as MainActivity).findNavController(R.id.nav_host_fragment_content_main).navigate(
                            R.id.action_nav_watch_later_to_nav_details, bundle)

                    }

                    override fun onWatchLaterClick(
                        film: Film,
                        position: Int
                    ) {
                        // 1. Меняем данные в "базе"
                        FilmListRecyclerAdapter.toggleWatchLaterInDatabase(film)

                        // 2. Обновляем список в адаптере, но применяем ФИЛЬТР!
                        // Теперь мы передаем только те, что подходят под условие
                        val watchLaterOnly = FilmListRecyclerAdapter.filmsDataBase.filter { it.watchLater }
                        filmsAdapter.updateList(watchLaterOnly)
                    }

                    override fun onFavoriteClick(
                        film: Film,
                        position: Int
                    ) {
                        // 1. Меняем данные в "базе" через companion object
                        FilmListRecyclerAdapter.toggleFavoriteInDatabase(film)

                        // 2. Просим адаптер перерисовать весь список (в WatchLater остаются только watchLater=true)
                        val watchLaterOnly = FilmListRecyclerAdapter.filmsDataBase.filter { it.watchLater }
                        filmsAdapter.updateList(watchLaterOnly)
                    }

                })
            //Присваиваем адаптер
            adapter = filmsAdapter
            //Присвои layoutmanager
            layoutManager = LinearLayoutManager(requireContext())
            //Применяем декоратор для отступов
            val decorator = TopSpacingItemDecoration(12)
            addItemDecoration(decorator)
        }
        //Кладем нашу БД в RV
        val watchLaterOnly = FilmListRecyclerAdapter.filmsDataBase.filter { it.watchLater }
        filmsAdapter.updateList(watchLaterOnly)
    }

    private fun setupSearch() {
        // 1. Находим нашу поисковую строку
        val searchEditText = binding.searchEditTextWatchLater

        // Вместо doOnTextChanged мы используем классический addTextChangedListener
        searchEditText.addTextChangedListener(object : android.text.TextWatcher {

            // 1. Вызывается ПЕРЕД тем, как текст изменился
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Здесь нам ничего не нужно делать, оставляем пустым
            }

            // 2. Вызывается в момент ИЗМЕНЕНИЯ текста (самый важный метод для поиска)
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()

                // Создаем новый список для результатов поиска
                val filteredList = mutableListOf<Film>()

                if (query.isEmpty()) {
                    // Если поиск пустой, то копируем весь список watchLater=true из базы
                    filteredList.addAll(FilmListRecyclerAdapter.filmsDataBase.filter { it.watchLater })
                } else {
                    // Можно использовать .filter { ... }
                    // или обычный цикл for
                    for (film in FilmListRecyclerAdapter.filmsDataBase) {
                        // Если название фильма содержит текст запроса (без учета регистра)
                        if (film.title.contains(query, ignoreCase = true)) {
                            filteredList.add(film) // Добавляем подходящий фильм в список
                        }
                    }
                }

                // Отправляем полученный список в адаптер
                filmsAdapter.updateList(filteredList)
            }

            // 3. Вызывается ПОСЛЕ того, как текст изменился
            override fun afterTextChanged(p0: Editable) {
                // Здесь нам ничего не нужно делать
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

//    private fun applyTrueCircularReveal() {
//        // Находим наш кастомный CircularLayout по ID
//        val circularLayout = binding.rootCircularLayout
//
//        circularLayout.post {
//            val width = circularLayout.width.toFloat()
//            val height = circularLayout.height.toFloat()
//
//            // Вычисляем расстояние от центра до самого дальнего угла
//            // Чтобы круг полностью перекрыл экран
//            val maxRadius = Math.hypot(width.toDouble(), height.toDouble()).toFloat()
//
//            val animator = android.animation.ValueAnimator.ofFloat(0f, maxRadius)
//            animator.duration = 500
//            animator.addUpdateListener { animation ->
//                circularLayout.setReveal(animation.animatedValue as Float)
//            }
//            animator.start()
//        }
//    }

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