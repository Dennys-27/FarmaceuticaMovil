package com.example.farmaceuticamovil.data.api

import android.util.Log
import com.example.farmaceuticamovil.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    // ⭐⭐ PUERTO 5000 (COMO EN EL API .NET) ⭐⭐
    private const val BASE_URL = "http://192.168.100.34:5000/api/"

    init {
        Log.d("RETROFIT_DEBUG", "🚀 URL API: $BASE_URL")
        Log.d("RETROFIT_DEBUG", "📡 Puerto: 5000")
        Log.d("RETROFIT_DEBUG", "🔓 HTTP (no HTTPS)")
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}