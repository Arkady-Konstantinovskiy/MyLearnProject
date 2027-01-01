package com.example.learnapplication.di.modules

import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.data.TmdbApi
import com.example.learnapplication.data.preferenes.PreferenceProvider
import com.example.learnapplication.domain.Interactor
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DomainModule {
    @Singleton
    @Provides
    fun provideInteractor(
        repository: MainRepository,
        tmdbApi: TmdbApi,
        preferenceProvider: PreferenceProvider
    ) = Interactor(
        repo = repository,
        retrofitService = tmdbApi,
        preferences = preferenceProvider
    )
}