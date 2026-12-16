package com.example.learnapplication.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Film(
    val title: String,
    val poster: Int,
    val description: String,
    val favorite: Boolean = true,
    val watchLater: Boolean = true,
    //Продажный рейтинг купленный рандомом
    val rating: Int = (0..100).random()
) : Parcelable