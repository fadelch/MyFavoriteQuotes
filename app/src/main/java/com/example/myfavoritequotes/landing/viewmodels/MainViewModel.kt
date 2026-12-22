package com.example.myfavoritequotes.landing.viewmodels

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.MainRepository


class MainViewModel : ViewModel() {
    private val _repository = MainRepository()
    private val _liveQuotes = MutableLiveData<ArrayList<SQuotes>>()

    fun liveQuotes() = _liveQuotes

    var quote: SQuotes?=null

    fun getQuotes(context: Context){
        _repository.getAllQuotes(viewModelScope,context, onFinish = {quotes->
            _liveQuotes.value = ArrayList(quotes)
        })
    }

}