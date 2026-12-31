package com.example.learnapplication.di.modules

import com.example.learnapplication.BuildConfig
import com.example.learnapplication.data.ApiConstants
import com.example.learnapplication.data.TmdbApi
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
class RemoteModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .callTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            if (BuildConfig.DEBUG) {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        })
        .build()

    @Provides
    @Singleton
    // Настройка Json для kotlinx.serialization
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // Чтобы приложение не падало, если в ответе придут лишние поля
        coerceInputValues = true // Позволяет использовать значения по умолчанию, если в JSON пришел null для не-nullable поля
        isLenient = true         // Более мягкая обработка JSON
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        //Указываем базовый URL из констант
        .baseUrl(ApiConstants.BASE_URL)
        //Добавляем конвертер(используем kotlinx.serialization вместо Gson)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        //Добавляем кастомный клиент
        .client(okHttpClient)
        .build()

    @Provides
    @Singleton
    fun provideTmdbApi(retrofit: Retrofit): TmdbApi = retrofit.create(TmdbApi::class.java)
}