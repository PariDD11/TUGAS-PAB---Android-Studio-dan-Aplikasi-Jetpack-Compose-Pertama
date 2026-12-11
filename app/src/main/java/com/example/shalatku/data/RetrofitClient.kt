package com.example.shalatku.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Stage 1: a single Retrofit instance for the reminder API
object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val api: ReminderApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ReminderApiService::class.java)
}
