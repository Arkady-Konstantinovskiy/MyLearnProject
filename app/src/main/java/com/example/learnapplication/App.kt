package com.example.learnapplication

import android.app.Application
import com.example.learnapplication.di.AppComponent
import com.example.learnapplication.di.DaggerAppComponent

class App : Application() {
    lateinit var dagger: AppComponent

    override fun onCreate() {
        super.onCreate()
        instance = this
        dagger = DaggerAppComponent.builder()
            .context(this)
            .build()
    }

    companion object {
        lateinit var instance: App
            private set
    }
}
