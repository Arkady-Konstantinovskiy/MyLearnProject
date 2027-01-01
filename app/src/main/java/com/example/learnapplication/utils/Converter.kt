package com.example.learnapplication.utils
import com.example.learnapplication.data.entity.TmdbFilm
import com.example.learnapplication.domain.Film

object Converter {
    fun convertApiListToDTOList(list: List<TmdbFilm>?): List<Film> {
        val result = mutableListOf<Film>()
        list?.forEach {
            result.add(Film(
                title = it.title,
                poster = it.posterPath,
                description = it.overview,
                rating = it.voteAverage,
                favorite = false,
                watchLater = false
            ))
        }
        return result
    }
}