package com.example.learnapplication.data.entity
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class TmdbResults(
    @SerialName("page")
    val page: Int,
    @SerialName("results")
    val tmdbFilms: List<TmdbFilm>,
    @SerialName("total_pages")
    val totalPages: Int,
    @SerialName("total_results")
    val totalResults: Int
)
