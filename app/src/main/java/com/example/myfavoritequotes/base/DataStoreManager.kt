package com.example.myfavoritequotes.base

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

object DataStoreManager {

    private const val _PREF_DATASTORE_APP_NAME =
        "quotes_datastore"

    const val PREF_KEY_THEME_MODE = "theme_mode"

    const val PREF_KEY_FAVORITE_QUOTE_ID =
        "favorite_quote_id"

    const val THEME_SYSTEM = 0
    const val THEME_LIGHT = 1
    const val THEME_DARK = 2
    val Context.dataStore by preferencesDataStore(
        name = _PREF_DATASTORE_APP_NAME
    )

    suspend fun setFavoriteQuoteId(
        context: Context,
        value: Long,
        key: Preferences.Key<Long>
    ) {

        context.dataStore.edit { preferences ->

            preferences[key] = value

        }
    }

    suspend fun getFavoriteQuoteId(
        context: Context,
        key: Preferences.Key<Long>
    ): Long? {

        val preferences = context.dataStore.data.first()

        return preferences[key]
    }

    suspend fun clearFavoriteQuoteId(
        context: Context,
        key: Preferences.Key<Long>
    ) {

        context.dataStore.edit { preferences ->

            preferences.remove(key)

        }
    }

    suspend fun clearFavoriteQuoteIdFmatches(
        context: Context,
        quoteId:Long,
        key: Preferences.Key<Long>
    ){
        context.dataStore.edit {preferences ->
            if (preferences[key] == quoteId){
                preferences.remove(key)
            }
        }
    }
    suspend fun setThemeMode(
        context: Context,
        value: Int,
        key: Preferences.Key<Int>
    ) {

        context.dataStore.edit { preferences ->

            preferences[key] = value

        }
    }
    suspend fun getThemeMode(
        context: Context,
        key: Preferences.Key<Int>
    ): Int {

        val preferences = context.dataStore.data.first()

        val themeMode = preferences[key] ?: THEME_SYSTEM

        return themeMode
    }
}