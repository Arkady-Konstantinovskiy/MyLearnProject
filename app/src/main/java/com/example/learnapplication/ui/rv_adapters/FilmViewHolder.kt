package com.example.learnapplication.ui.rv_adapters

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.learnapplication.domain.Film
import com.example.learnapplication.R
import com.example.learnapplication.data.ApiConstants
import com.example.learnapplication.databinding.FilmItemBinding
import kotlin.text.toInt

//вариант с отрисовкой в FilmViewHolder, получаем от RececlerAdapter только слушатель
class FilmViewHolder (itemView: View,
    private val clickListener: FilmListRecyclerAdapter.OnItemClickListener // Получаем слушатель
) : RecyclerView.ViewHolder(itemView) {
    private val filmItemBinding = FilmItemBinding.bind(itemView)
    //Привязываем view из layout к переменным
    private val title = filmItemBinding.title
    private val poster = filmItemBinding.poster
    private val description = filmItemBinding.description
    private val rvBtnFavorite = filmItemBinding.rvBtnFavorite
    private val rvBtnWatchLater = filmItemBinding.rvBtnWatchLater
    private var ratingDonutView = filmItemBinding.ratingDonut


    //В этом методе кладем данные из film в наши view
    fun bind(film: Film) {
        //Устанавливаем заголовок
        title.text = film.title
        //Устанавливаем постер
        Glide.with(itemView)
            //Загружаем сам ресурс
            .load(ApiConstants.IMAGES_URL + "w342" + film.poster)
            //Центруем изображение
            .centerCrop()
            //Указываем ImageView, куда будем загружать изображение
            .into(poster)
        //Устанавливаем описание
        description.text = film.description
        //Устанавливаем рейтинг
        ratingDonutView.setProgress((film.rating * 10).toInt())

        val favoriteIcon = if (film.favorite) R.drawable.ic_round_favorite else R.drawable.ic_round_unfavorite
        rvBtnFavorite.setIconResource(favoriteIcon)

        rvBtnFavorite.setOnClickListener {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                clickListener.onFavoriteClick(film, pos)
            }
        }

        val watchLaterIcon = if (film.watchLater) R.drawable.ic_round_watch_later else R.drawable.ic_round_unpressed_watch_later
        rvBtnWatchLater.setIconResource(watchLaterIcon)

        rvBtnWatchLater.setOnClickListener {
            val pos = adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                clickListener.onWatchLaterClick(film, pos)
            }
        }

    }
}