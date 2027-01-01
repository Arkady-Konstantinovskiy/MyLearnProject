package com.example.learnapplication.data

import com.example.learnapplication.R
import com.example.learnapplication.domain.Film

class MainRepository () {

    val filmsDataBase = mutableListOf<Film>()

    private fun resToUri(resId: Int): String =
        "android.resource://com.example.learnapplication/$resId"

}