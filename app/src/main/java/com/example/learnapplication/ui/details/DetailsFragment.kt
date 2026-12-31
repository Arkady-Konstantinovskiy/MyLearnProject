package com.example.learnapplication.ui.details

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.learnapplication.App
import com.example.learnapplication.domain.Film
import com.example.learnapplication.R
import com.example.learnapplication.data.ApiConstants
import com.example.learnapplication.databinding.FragmentDetailsBinding
import com.example.learnapplication.domain.Interactor
import com.example.learnapplication.ui.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import javax.inject.Inject

class DetailsFragment : Fragment() {
    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    // Внедряем и фабрику для ViewModel, и сам Interactor (он нужен в setFilmsDetails)
    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    @Inject
    lateinit var interactor: Interactor

    private lateinit var viewModel: DetailsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Заполняем все @Inject-поля фрагмента
        App.instance.dagger.inject(this)

        // Инициализируем ViewModel с помощью внедренной фабрики
        viewModel = ViewModelProvider(this, viewModelFactory)[DetailsViewModel::class.java]
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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
