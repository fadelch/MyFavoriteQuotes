package com.example.myfavoritequotes.landing.viewmodels

import androidx.lifecycle.ViewModel

class AddQuoteViewModel : ViewModel() {
    fun validateQuote(quote: String): Boolean{
        return quote.isNotBlank() && quote.length<=500
    }
    fun validateAuthor(author: String): Boolean{
        return author.isNotBlank()
    }
}