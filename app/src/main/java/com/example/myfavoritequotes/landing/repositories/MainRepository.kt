package com.example.myfavoritequotes.landing.repositories

import android.content.Context
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MainRepository {
    fun getAllQuotes(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish:(quotes: List<SQuotes>)-> Unit
    ){
        val appContext = context.applicationContext
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(appContext)
            val getQuotes = db.quoteDao().getAllQuotes()
            onFinish(getQuotes)
        }
    }
}