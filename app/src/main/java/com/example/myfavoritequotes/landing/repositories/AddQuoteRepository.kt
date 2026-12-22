package com.example.myfavoritequotes.landing.repositories

import android.content.Context
import android.util.Log
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class AddQuoteRepository {
    fun insertQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        quote: SQuotes,
        onFinish:(quoteId:Long?)->Unit
    ){
        val appContext = context.applicationContext
        viewModelScope.launch {
            val quoteId = try{
                val db = AppDatabase.getDatabase(appContext)
                db.quoteDao().insert(quote)
            }catch (e: CancellationException){
                throw e
            }
            catch (e: Exception){
                Log.e("AddQuoteRepository", "Failed to save quote", e)
                null
            }
            onFinish(quoteId)
        }
    }
}