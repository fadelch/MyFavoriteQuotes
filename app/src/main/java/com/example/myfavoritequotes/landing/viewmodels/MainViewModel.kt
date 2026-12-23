package com.example.myfavoritequotes.landing.viewmodels

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.MainRepository
import com.example.myfavoritequotes.R

class MainViewModel : ViewModel() {
    private val _repository = MainRepository()
    private val _liveQuotes = MutableLiveData<ArrayList<SQuotes>>()
    private val _liveFavoriteQuote = MutableLiveData<SQuotes?>()
    private val _liveFavoriteError = MutableLiveData<Int?>()


    fun liveFavoriteError() = _liveFavoriteError

    fun liveFavoriteQuote() = _liveFavoriteQuote
    fun liveQuotes() = _liveQuotes

    private var _isFavoriteBusy = false

    private var _favoriteLoaded = false

    var quote: SQuotes?=null

    fun getQuotes(context: Context){
        _repository.getAllQuotes(viewModelScope,context, onFinish = {quotes->
            _liveQuotes.value = ArrayList(quotes)
        })
    }

    fun getFavoriteQuote(
        context: Context,
        onLoaded: (() -> Unit)? = null
    ) {

        if (_isFavoriteBusy) return

        _isFavoriteBusy = true

        _repository.getFavoriteQuote(
            viewModelScope,
            context,
            onFinish = { favoriteQuote, isSuccess ->

                _isFavoriteBusy = false
                _favoriteLoaded = isSuccess

                if (isSuccess) {

                    _liveFavoriteQuote.value = favoriteQuote

                    onLoaded?.invoke()

                } else {

                    _liveFavoriteError.value =
                        R.string.favorite_load_failed

                }
            }
        )
    }

    private fun setFavoriteQuote(
        context: Context,
        quote: SQuotes
    ) {

        _isFavoriteBusy = true

        _repository.setFavoriteQuote(
            viewModelScope,
            context,
            quote.id,
            onFinish = { isSuccess ->

                _isFavoriteBusy = false

                if (isSuccess) {

                    _liveFavoriteQuote.value = quote

                } else {

                    _liveFavoriteError.value =
                        R.string.favorite_save_failed

                }
            }
        )
    }

    private fun clearFavoriteQuote(context: Context) {

        _isFavoriteBusy = true

        _repository.clearFavoriteQuote(
            viewModelScope,
            context,
            onFinish = { isSuccess ->

                _isFavoriteBusy = false

                if (isSuccess) {

                    _liveFavoriteQuote.value = null

                } else {

                    _liveFavoriteError.value =
                        R.string.favorite_clear_failed

                }
            }
        )
    }
    //This is the main function responsible for deciding whether to select or remove a favorite.
    fun toggleFavoriteQuote(
        context: Context,
        quote: SQuotes
    ) {

        if (_isFavoriteBusy) return

        if (!_favoriteLoaded) {

            val appContext = context.applicationContext

            getFavoriteQuote(appContext) {

                toggleFavoriteQuote(appContext, quote)

            }

            return
        }

        val currentFavorite = _liveFavoriteQuote.value

        if (currentFavorite?.id == quote.id) {

            clearFavoriteQuote(context)

        } else {

            setFavoriteQuote(context, quote)

        }
    }

    fun clearFavoriteError() {

        _liveFavoriteError.value = null

    }

}