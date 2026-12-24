package com.example.myfavoritequotes.landing.viewmodels

import androidx.lifecycle.ViewModel
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.AddQuoteRepository
import com.example.myfavoritequotes.landing.repositories.MainRepository
class AddQuoteViewModel : ViewModel() {
    private val _repository = AddQuoteRepository()

    private val _liveQuoteId = MutableLiveData<Long?>()
    private var _isSaving = false
    private var _hasNewResult = false
    private val _mainRepository = MainRepository()

    private var _favoriteSaveFailed = false

    fun isSaving() = _isSaving

    fun liveQuoteId() = _liveQuoteId
    fun favoriteSaveFailed() = _favoriteSaveFailed

    fun validateQuote(quote: String): Boolean{
        return quote.isNotBlank() && quote.length<=500
    }
    fun validateAuthor(author: String): Boolean{
        return author.isNotBlank()
    }

    private fun finishSaving(quoteId: Long?) {

        _isSaving = false
        _hasNewResult = true
        _liveQuoteId.value = quoteId

    }


    fun insertQuote(
        context: Context,
        quote: String,
        author: String,
        isFavorite: Boolean
    ) {

        if (isSaving()) return

        _isSaving = true
        _favoriteSaveFailed = false

        val newQuote = SQuotes(
            quote = quote,
            author = author
        )

        _repository.insertQuote(
            viewModelScope,
            context,
            newQuote,
            onFinish = { quoteId ->

                if (quoteId == null || quoteId == -1L) {

                    finishSaving(null)

                } else if (isFavorite) {

                    _mainRepository.setFavoriteQuote(
                        viewModelScope,
                        context,
                        quoteId,
                        onFinish = { isSuccess ->

                            _favoriteSaveFailed = !isSuccess

                            finishSaving(quoteId)

                        }
                    )

                } else {

                    finishSaving(quoteId)

                }
            }
        )
    }
    fun consumeSaveResult(): Boolean{
        if(!_hasNewResult) return false
        _hasNewResult= false
        return true
    }

}