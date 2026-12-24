package com.example.myfavoritequotes.base.retrofit

import com.example.myfavoritequotes.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://api.api-ninjas.com/v2/"

    val retrofit: Retrofit by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient())
            .build()

    }

    private fun okHttpClient() = okhttp3.OkHttpClient.Builder()
        .addInterceptor { chain ->

            val request: okhttp3.Request = chain.request()
                .newBuilder()
                .header("X-Api-Key", BuildConfig.API_KEY)
                .build()

            chain.proceed(request)
        }
        .build()
}