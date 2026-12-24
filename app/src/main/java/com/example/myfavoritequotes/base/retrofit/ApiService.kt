package com.example.myfavoritequotes.base.retrofit

import com.google.gson.JsonArray
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {

    @GET("randomquotes")
    fun getRandomQuote(): Call<JsonArray>

}