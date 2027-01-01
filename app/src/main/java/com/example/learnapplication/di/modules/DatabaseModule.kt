package com.example.learnapplication.di.modules

import android.content.Context
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.data.preferenes.PreferenceProvider
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {
    @Provides
    @Singleton
    fun provideRepository() = MainRepository()

    @Provides
    @Singleton
    fun providePreferenceProvider(context: Context) = PreferenceProvider(context)
}