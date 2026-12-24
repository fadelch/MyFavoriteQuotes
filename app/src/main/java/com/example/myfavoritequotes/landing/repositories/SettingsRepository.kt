package com.example.myfavoritequotes.landing.repositories

import android.content.Context
import android.util.Log
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.myfavoritequotes.base.DataStoreManager
class SettingsRepository {

    private val _mainRepository = MainRepository()

    fun getQuotesCount(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (count: Int?) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val count = try {

                val db = AppDatabase.getDatabase(appContext)

                db.quoteDao().getQuotesCount()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "SettingsRepository",
                    "Failed to retrieve quotes count",
                    e
                )

                null
            }

            onFinish(count)
        }
    }
    fun getFavoriteQuote(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (favoriteQuote: SQuotes?, isSuccess: Boolean) -> Unit
    ) {

        _mainRepository.getFavoriteQuote(
            viewModelScope,
            context,
            onFinish = { favoriteQuote, isSuccess ->

                onFinish(favoriteQuote, isSuccess)

            }
        )
    }
    fun clearAllQuotes(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (isCleared: Boolean, favoriteCleanupFailed: Boolean) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val isCleared = try {

                val db = AppDatabase.getDatabase(appContext)

                db.quoteDao().deleteAllQuotes()

                true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "SettingsRepository",
                    "Failed to delete all quotes",
                    e
                )

                false
            }

            if (!isCleared) {

                onFinish(false, false)

                return@launch
            }

            _mainRepository.clearFavoriteQuote(
                viewModelScope,
                appContext,
                onFinish = { isSuccess ->

                    onFinish(true, !isSuccess)

                }
            )
        }
    }

    fun setThemeMode(
        viewModelScope: CoroutineScope,
        context: Context,
        themeMode: Int,
        onFinish: (isSuccess: Boolean) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val isSuccess = try {

                DataStoreManager.setThemeMode(
                    appContext,
                    themeMode,
                    intPreferencesKey(DataStoreManager.PREF_KEY_THEME_MODE)
                )

                true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "SettingsRepository",
                    "Failed to save theme mode",
                    e
                )

                false
            }

            onFinish(isSuccess)
        }
    }

    fun getThemeMode(
        viewModelScope: CoroutineScope,
        context: Context,
        onFinish: (themeMode: Int?) -> Unit
    ) {

        val appContext = context.applicationContext

        viewModelScope.launch {

            val themeMode = try {

                DataStoreManager.getThemeMode(
                    appContext,
                    intPreferencesKey(DataStoreManager.PREF_KEY_THEME_MODE)
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "SettingsRepository",
                    "Failed to retrieve theme mode",
                    e
                )

                null
            }

            onFinish(themeMode)
        }
    }

}