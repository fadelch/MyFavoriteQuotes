package com.example.myfavoritequotes.landing.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.RandomQuoteRepository

class RandomQuoteViewModel : ViewModel() {

    private val _repository = RandomQuoteRepository()

    private val _liveRandomQuote = MutableLiveData<SQuotes?>()
    private val _liveLoading = MutableLiveData<Boolean>(false)
    private val _liveError = MutableLiveData<Boolean>(false)

    fun liveRandomQuote() = _liveRandomQuote
    fun liveLoading() = _liveLoading
    fun liveError() = _liveError

    private var _hasRequestedQuote = false

    fun getRandomQuote() {

        if (_liveLoading.value == true) return

        _liveLoading.value = true
        _liveError.value = false

        _repository.getRandomQuote(
            onFinish = { isSuccess, quote ->

                _liveLoading.value = false

                if (isSuccess && quote != null) {

                    _liveRandomQuote.value = quote

                } else {

                    _liveError.value = true

                }
            }
        )
    }
    fun loadInitialQuote() {

        if (_hasRequestedQuote) return

        _hasRequestedQuote = true

        getRandomQuote()
    }

    fun clearError() {

        _liveError.value = false

    }

}