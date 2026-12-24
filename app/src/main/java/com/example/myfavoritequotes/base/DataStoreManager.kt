package com.example.myfavoritequotes.base

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

object DataStoreManager {

    private const val _PREF_DATASTORE_APP_NAME =
        "quotes_datastore"

    const val PREF_KEY_FAVORITE_QUOTE_ID =
        "favorite_quote_id"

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
}