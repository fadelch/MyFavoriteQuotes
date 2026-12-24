package com.example.myfavoritequotes.landing.repositories

import android.content.Context
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.myfavoritequotes.base.DataStoreManager
import android.util.Log
import kotlin.coroutines.cancellation.CancellationException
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

    fun setFavoriteQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        quoteId: Long,
        onFinish:(isSuccess: Boolean)-> Unit
    ){
        val appContext = context.applicationContext
        viewModelScope.launch {
            val isSuccess = try{
                DataStoreManager.setFavoriteQuoteId(
                    appContext,
                    quoteId,
                    longPreferencesKey(DataStoreManager.PREF_KEY_FAVORITE_QUOTE_ID)
                )
                true
            }catch (e: CancellationException){
                throw e
            }
            catch (e: Exception){
                Log.e("MainRepository", "Failed to save favorite", e)

                false
            }
            onFinish(isSuccess)
        }
    }
    fun getFavoriteQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (favoriteQuote: SQuotes?, isSuccess: Boolean) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val favoriteQuote = try {

                val favoriteQuoteId = DataStoreManager.getFavoriteQuoteId(
                    appContext,
                    longPreferencesKey(DataStoreManager.PREF_KEY_FAVORITE_QUOTE_ID)
                )

                favoriteQuoteId?.let { id ->

                    val db = AppDatabase.getDatabase(appContext)

                    db.quoteDao().getQuoteById(id)

                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("MainRepository", "Failed to retrieve favorite", e)

                onFinish(null, false)

                return@launch
            }

            onFinish(favoriteQuote, true)
        }
    }

    fun clearFavoriteQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (isSuccess: Boolean) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val isSuccess = try {

                DataStoreManager.clearFavoriteQuoteId(
                    appContext,
                    longPreferencesKey(DataStoreManager.PREF_KEY_FAVORITE_QUOTE_ID)
                )

                true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("MainRepository", "Failed to clear favorite", e)

                false
            }

            onFinish(isSuccess)
        }
    }
    fun deleteQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        quoteId: Long,
        onFinish:(isDeleted: Boolean,favoriteCleanupFailed: Boolean)-> Unit
    ){
        val appContext = context.applicationContext

        viewModelScope.launch {
            val isDeleted = try{
                val db = AppDatabase.getDatabase(appContext)
                val deletedRows = db.quoteDao().deleteQuoteById(quoteId)

                deletedRows>0
            }catch (e: CancellationException){
                throw e
            }
            catch (e: Exception){
                Log.e("MainRepository", "Failed to delete quote", e)

                false
            }
            if(!isDeleted){
                onFinish(false,false)
                return@launch
            }
            val favoriteCleanupFailed = try {
                DataStoreManager.clearFavoriteQuoteIdFmatches(
                    appContext,
                    quoteId,
                    longPreferencesKey(
                        DataStoreManager.PREF_KEY_FAVORITE_QUOTE_ID
                    )
                )
                false
            }catch (e: CancellationException){
                throw e
            }
            catch (e: Exception){
                Log.e("MainRepository", "Failed to clear favorite ID", e)
                true
            }
            onFinish(true,favoriteCleanupFailed)
        }
    }
}