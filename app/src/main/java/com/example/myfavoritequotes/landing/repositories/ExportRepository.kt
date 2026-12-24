package com.example.myfavoritequotes.landing.repositories

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.myfavoritequotes.base.DataStoreManager
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
class ExportRepository {

    fun getQuotesForExport(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (
            quotes: List<SQuotes>?,
            favoriteQuoteId: Long?
        ) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val quotes: List<SQuotes>?
            val favoriteQuoteId: Long?

            try {

                val db = AppDatabase.getDatabase(appContext)

                quotes = db.quoteDao().getAllQuotes()

                favoriteQuoteId = DataStoreManager.getFavoriteQuoteId(
                    appContext,
                    longPreferencesKey(
                        DataStoreManager.PREF_KEY_FAVORITE_QUOTE_ID
                    )
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "ExportRepository",
                    "Failed to retrieve quotes for export",
                    e
                )

                onFinish(null, null)

                return@launch
            }

            onFinish(quotes, favoriteQuoteId)

        }
    }



    fun saveQuotesToFile(
        viewModelScope: CoroutineScope,
        context: Context,
        uri: Uri,
        quotes: List<SQuotes>,
        favoriteQuoteId: Long?,
        onFinish: (isSuccess: Boolean) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val isSuccess = try {

                withContext(Dispatchers.IO) {

                    val outputStream =
                        appContext.contentResolver.openOutputStream(uri)
                            ?: throw IOException("Cannot open file")

                    outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->

                        writer.appendLine("================================")
                        writer.appendLine("       MY FAVORITE QUOTES")
                        writer.appendLine("================================")
                        writer.appendLine()

                        writer.appendLine("Total Quotes: ${quotes.size}")
                        writer.appendLine()

                        quotes.forEachIndexed { index, quote ->

                            val quoteText = quote.quote.trim()
                                .removeSurrounding("“", "”")
                                .removeSurrounding("\"")

                            writer.appendLine(
                                "${index + 1}. “$quoteText”"
                            )

                            writer.appendLine(
                                "   — ${quote.author}"
                            )

                            if (quote.id == favoriteQuoteId) {

                                writer.appendLine("   ★ Favorite")

                            }

                            writer.appendLine()

                            writer.appendLine(
                                "--------------------------------"
                            )

                            writer.appendLine()
                        }
                    }
                }

                true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "ExportRepository",
                    "Failed to save quotes to file",
                    e
                )

                false
            }

            onFinish(isSuccess)
        }
    }
}