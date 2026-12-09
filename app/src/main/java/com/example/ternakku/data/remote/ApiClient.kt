package com.example.ternakku.data.remote

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    private val gsonConverter = GsonConverterFactory.create(
        GsonBuilder().serializeNulls().create()
    )

    fun create(httpClient: OkHttpClient = OkHttpClient()): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(gsonConverter)
            .build()
    }
}
