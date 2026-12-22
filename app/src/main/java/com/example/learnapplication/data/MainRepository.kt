package com.example.learnapplication.data

import com.example.learnapplication.R
import com.example.learnapplication.domain.Film

class MainRepository private constructor() {

        val filmsDataBase = mutableListOf(
            Film(
                "The Godfather",
                R.drawable.p_5,
                "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son."
            ),
            Film(
                "The Dark Knight",
                R.drawable.p_6,
                "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice."
            ),
            Film(
                "Pulp Fiction",
                R.drawable.p_7,
                "The lives of two mob hitmen, a boxer, a gangster and his wife, and a pair of diner bandits intertwine in four tales of violence and redemption."
            ),
            Film(
                "Inception",
                R.drawable.p_8,
                "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O."
            ),
            Film(
                "Hamilton",
                R.drawable.p_9,
                "The real life of one of America's foremost founding fathers and first Secretary of the Treasury, Alexander Hamilton. Captured live on Broadway from the Richard Rodgers Theater with the original Broadway cast."
            ),
            Film(
                "Gisaengchung",
                R.drawable.p_10,
                "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan."
            ),
            Film(
                "Interstellar",
                R.drawable.p_11,
                "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival."
            )
        )

    companion object {
        // Singleton: один экземпляр на всё приложение
        val instance: MainRepository by lazy { MainRepository() }
    }

}