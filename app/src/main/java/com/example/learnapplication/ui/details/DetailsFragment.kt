package com.example.learnapplication.ui.details

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.learnapplication.App
import com.example.learnapplication.domain.Film
import com.example.learnapplication.R
import com.example.learnapplication.data.ApiConstants
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.databinding.FragmentDetailsBinding
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.ViewModelFactory
import com.example.learnapplication.ui.favorites.FavoritesViewModel
import com.google.android.material.snackbar.Snackbar

class DetailsFragment : Fragment() {
    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    // Используем делегат viewModels и передаем нашу фабрику
    // Внимание: для работы viewModels() нужна зависимость:
    // implementation "androidx.fragment:fragment-ktx:1.6.2"
    private lateinit var viewModel: DetailsViewModel
    val interactor = App.instance.interactor


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Инициализируем зависимости (в реальных проектах это делает Hilt/Koin)
        val interactor = App.instance.interactor
        // Получаем ViewModel через фабрику (она должна быть доступна через activity или передана)
        // Предположим, фабрика создается в Activity и доступна здесь
        val factory = ViewModelFactory(interactor)
        viewModel = ViewModelProvider(this, factory)[DetailsViewModel::class.java]

        setupObservers()
        setupListeners()
        setFilmsDetails()
    }

    private fun setupObservers() {
        // Наблюдаем за изменением фильма (чтобы менять иконки и текст)
        viewModel.film.observe(viewLifecycleOwner) { film ->
            updateUI(film)
        }

        // Наблюдаем за сообщениями
        viewModel.message.observe(viewLifecycleOwner) { text ->
            Snackbar.make(binding.root, text, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.detailsFabShare.setOnClickListener {
            val film = viewModel.film.value ?: return@setOnClickListener
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out this film: ${film.title} \n\n ${film.description}")
            }
            startActivity(Intent.createChooser(intent, "Share To:"))
        }

        binding.detailsFabFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }

        binding.detailsFabWatchLater.setOnClickListener {
            viewModel.toggleWatchLater()
        }
    }

    private fun setFilmsDetails() {
        // 1. Берем фильм из аргументов (это наш "ключ")
        val filmFromArgs = arguments?.getParcelable<Film>("film") ?: return

        // 2. Вместо использования filmFromArgs, идем в Interactor за СВЕЖИМИ данными
        // Используем title как ID, чтобы найти актуальное состояние в БД
        val freshFilm = interactor.getFilmByTitle(filmFromArgs.title) ?: filmFromArgs

        // 3. Передаем в ViewModel уже актуальный объект
        viewModel.setFilm(freshFilm)

        // Обновляем UI
        binding.detailsToolbar.title = freshFilm.title
        Glide.with(this)
            .load(ApiConstants.IMAGES_URL + "w780" + freshFilm.poster)
            .centerCrop()
            .into(binding.detailsPoster)
        binding.detailsDescription.text = freshFilm.description
    }

    private fun updateUI(film: Film) {
        // Обновляем иконку избранного
        val favIcon = if (film.favorite) R.drawable.ic_round_favorite else R.drawable.ic_round_unfavorite
        binding.detailsFabFavorite.setImageResource(favIcon)

        // Обновляем иконку смотреть позже
        val watchIcon = if (film.watchLater) R.drawable.ic_round_watch_later else R.drawable.ic_round_unpressed_watch_later
        binding.detailsFabWatchLater.setImageResource(watchIcon)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
