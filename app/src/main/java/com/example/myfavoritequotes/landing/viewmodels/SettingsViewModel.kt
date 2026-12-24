package com.example.myfavoritequotes.landing.viewmodels

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.SettingsRepository

class SettingsViewModel : ViewModel() {

    private val _repository = SettingsRepository()

    private val _liveQuotesCount = MutableLiveData<Int?>()
    private val _liveFavoriteQuote = MutableLiveData<SQuotes?>()
    private val _liveError = MutableLiveData<Int?>()
    private val _liveQuotesCleared = MutableLiveData<Boolean>()
    private val _liveThemeMode = MutableLiveData<Int>()

    private val _liveThemeBusy = MutableLiveData<Boolean>(false)

    fun liveQuotesCleared() = _liveQuotesCleared

    fun liveQuotesCount() = _liveQuotesCount

    fun liveFavoriteQuote() = _liveFavoriteQuote

    fun liveError() = _liveError
    fun liveThemeMode() = _liveThemeMode

    fun liveThemeBusy() = _liveThemeBusy

    private var _isClearing = false

    private var _favoriteCleanupFailed = false

    private var _hasNewClearResult = false

    fun isClearing() = _isClearing

    fun favoriteCleanupFailed() = _favoriteCleanupFailed

    fun getQuotesCount(context: Context) {

        _repository.getQuotesCount(
            viewModelScope,
            context,
            onFinish = { count ->

                _liveQuotesCount.value = count

                if (count == null) {

                    _liveError.value = R.string.quotes_count_failed

                }
            }
        )
    }

    fun getFavoriteQuote(context: Context) {

        _repository.getFavoriteQuote(
            viewModelScope,
            context,
            onFinish = { favoriteQuote, isSuccess ->

                if (isSuccess) {

                    _liveFavoriteQuote.value = favoriteQuote

                } else {

                    _liveError.value =
                        R.string.settings_favorite_failed

                }
            }
        )
    }
    fun clearError() {

        _liveError.value = null

    }
    fun clearAllQuotes(context: Context) {

        if (_isClearing) return

        _isClearing = true
        _favoriteCleanupFailed = false

        _repository.clearAllQuotes(
            viewModelScope,
            context,
            onFinish = { isCleared, favoriteCleanupFailed ->

                _isClearing = false

                _favoriteCleanupFailed = favoriteCleanupFailed

                if (isCleared) {

                    _liveQuotesCount.value = 0

                    _liveFavoriteQuote.value = null

                }

                _hasNewClearResult = true

                _liveQuotesCleared.value = isCleared

            }
        )
    }
    fun consumeClearResult(): Boolean {

        if (!_hasNewClearResult) return false

        _hasNewClearResult = false

        return true
    }

    fun getThemeMode(context: Context) {

        if (_liveThemeBusy.value == true) return

        _liveThemeBusy.value = true

        _repository.getThemeMode(
            viewModelScope,
            context,
            onFinish = { themeMode ->

                if (themeMode != null) {

                    _liveThemeMode.value = themeMode

                } else {

                    _liveError.value = R.string.theme_load_failed

                }

                _liveThemeBusy.value = false
            }
        )
    }

    fun setThemeMode(context: Context, themeMode: Int) {

        if (_liveThemeBusy.value == true) return

        val currentTheme = _liveThemeMode.value

        if (currentTheme == themeMode) return

        _liveThemeBusy.value = true

        _repository.setThemeMode(
            viewModelScope,
            context,
            themeMode,
            onFinish = { isSuccess ->

                if (isSuccess) {

                    _liveThemeMode.value = themeMode

                } else {

                    currentTheme?.let {

                        _liveThemeMode.value = it

                    }

                    _liveError.value = R.string.theme_save_failed

                }

                _liveThemeBusy.value = false
            }
        )
    }

}