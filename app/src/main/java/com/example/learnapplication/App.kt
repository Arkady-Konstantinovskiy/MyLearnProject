package com.example.learnapplication

import android.app.Application
import com.example.learnapplication.data.ApiConstants
import com.example.learnapplication.data.MainRepository
import com.example.learnapplication.data.TmdbApi
import com.example.learnapplication.domain.Interactor
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class App : Application() {
    lateinit var repo: MainRepository
    lateinit var interactor: Interactor
    lateinit var retrofitService: TmdbApi

    override fun onCreate() {
        super.onCreate()
        // Инициализируем экземпляр App, через который будем получать доступ к остальным переменным
        instance = this
        // Инициализируем репозиторий
        repo = MainRepository()

        // Создаем кастомный клиент
        val okHttpClient = OkHttpClient.Builder()
            // Настраиваем таймауты для медленного интернета
            .callTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            // Добавляем логгер
            .addInterceptor(HttpLoggingInterceptor().apply {
                if (BuildConfig.DEBUG) {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            })
            .build()

        // Настройка Json для kotlinx.serialization
        val json = Json {
            ignoreUnknownKeys = true // Чтобы приложение не падало, если в ответе придут лишние поля
            coerceInputValues = true // Позволяет использовать значения по умолчанию, если в JSON пришел null для не-nullable поля
            isLenient = true         // Более мягкая обработка JSON
        }

        // Создаем ретрофит
        val retrofit = Retrofit.Builder()
            // Указываем базовый URL из констант
            .baseUrl(ApiConstants.BASE_URL)
            // Используем kotlinx.serialization вместо Gson
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            // Добавляем кастомный клиент
            .client(okHttpClient)
            .build()

        // Создаем сам сервис с методами для запросов
        retrofitService = retrofit.create(TmdbApi::class.java)
        // Инициализируем интерактор
        interactor = Interactor(repo, retrofitService)
    }

    companion object {
        // Здесь статически хранится ссылка на экземпляр App
        lateinit var instance: App
            private set
    }
}
