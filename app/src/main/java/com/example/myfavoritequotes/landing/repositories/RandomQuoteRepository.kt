package com.example.myfavoritequotes.landing.repositories

import android.util.Log
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.retrofit.ApiClient
import com.google.gson.JsonArray
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RandomQuoteRepository {

    fun getRandomQuote(
        onFinish: (isSuccess: Boolean, quote: SQuotes?) -> Unit
    ) {

        val call = ApiClient.apiService.getRandomQuote()

        call.enqueue(object : Callback<JsonArray> {

            override fun onResponse(
                call: Call<JsonArray>,
                response: Response<JsonArray>
            ) {

                if (response.isSuccessful) {

                    val result = response.body()
                        ?.firstOrNull()
                        ?.takeIf { it.isJsonObject }
                        ?.asJsonObject

                    val quote = result?.get("quote")
                        ?.takeIf { it.isJsonPrimitive }
                        ?.asString

                    val author = result?.get("author")
                        ?.takeIf { it.isJsonPrimitive }
                        ?.asString

                    if (!quote.isNullOrBlank() &&
                        !author.isNullOrBlank()
                    ) {

                        val randomQuote = SQuotes(
                            quote = quote,
                            author = author
                        )

                        onFinish(true, randomQuote)

                    } else {

                        onFinish(false, null)

                    }

                } else {

                    Log.e(
                        "RandomQuoteRepository",
                        "API error: ${response.code()}"
                    )

                    onFinish(false, null)

                }
            }

            override fun onFailure(
                call: Call<JsonArray>,
                t: Throwable
            ) {

                Log.e(
                    "RandomQuoteRepository",
                    "Failed to fetch quote",
                    t
                )

                onFinish(false, null)

            }
        })
    }
}