package com.example.learnapplication.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Film(
    val title: String,
    val poster: String,
    val description: String,
    val favorite: Boolean = false,
    val watchLater: Boolean = false,
    val rating: Double = 0.0
) : Parcelable