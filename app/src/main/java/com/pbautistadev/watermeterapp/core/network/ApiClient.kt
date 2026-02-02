package com.pbautistadev.watermeterapp.core.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL =
        "http://apm.integraaposta.com/gestione/api/"

    private const val USE_MOCKS = false

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        if (USE_MOCKS) {
            MockApiService()
        } else {
            retrofit.create(ApiService::class.java)
        }
    }
}