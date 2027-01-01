package com.example.learnapplication.di

import android.content.Context
import com.example.learnapplication.di.modules.DatabaseModule
import com.example.learnapplication.di.modules.DomainModule
import com.example.learnapplication.di.modules.RemoteModule
import com.example.learnapplication.ui.details.DetailsFragment
import com.example.learnapplication.ui.favorites.FavoritesFragment
import com.example.learnapplication.ui.home.HomeFragment
import com.example.learnapplication.ui.watch_later.WatchLaterFragment
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    //Внедряем все модули, нужные для этого компонента
    modules = [
        RemoteModule::class,
        DatabaseModule::class,
        DomainModule::class
    ]
)
interface AppComponent {

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun context(context: Context): Builder
        fun build(): AppComponent
    }

    //метод для внедрения зависимостей
    fun inject(detailsFragment: DetailsFragment)
    fun inject(homeFragment: HomeFragment)
    fun inject(favoritesFragment: FavoritesFragment)
    fun inject(watchLaterFragment: WatchLaterFragment)
}