package com.example.myfavoritequotes.landing.viewmodels

import androidx.lifecycle.ViewModel
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.AddQuoteRepository
class AddQuoteViewModel : ViewModel() {
    private val _repository = AddQuoteRepository()

    private val _liveQuoteId = MutableLiveData<Long?>()
    private var _isSaving = false
    private var _hasNewResult = false

    fun isSaving() = _isSaving

    fun liveQuoteId() = _liveQuoteId
    fun validateQuote(quote: String): Boolean{
        return quote.isNotBlank() && quote.length<=500
    }
    fun validateAuthor(author: String): Boolean{
        return author.isNotBlank()
    }


    fun insertQuote(
        context: Context,
        quote: String,
        author: String
    ){
        if(isSaving()){
            return
        }
        _isSaving = true
        val newQuote = SQuotes(
            quote = quote,
            author = author
        )
        _repository.insertQuote(viewModelScope,context,newQuote, onFinish = {quoteId ->
            _isSaving = false
            _hasNewResult= true
            _liveQuoteId.value = quoteId
        })
    }
    fun consumeSaveResult(): Boolean{
        if(!_hasNewResult) return false
        _hasNewResult= false
        return true
    }
}