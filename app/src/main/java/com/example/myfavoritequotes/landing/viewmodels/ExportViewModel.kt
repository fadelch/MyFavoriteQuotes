package com.example.myfavoritequotes.landing.viewmodels

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.repositories.ExportRepository
import android.net.Uri
class ExportViewModel : ViewModel() {

    private val _repository = ExportRepository()

    private val _liveExportReady = MutableLiveData<Boolean>(false)
    private val _liveExportBusy = MutableLiveData<Boolean>(false)
    private val _liveError = MutableLiveData<Int?>()
    private val _liveExportSuccess = MutableLiveData<Boolean>(false)

    fun liveExportReady() = _liveExportReady

    fun liveExportBusy() = _liveExportBusy

    fun liveError() = _liveError
    fun liveExportSuccess() = _liveExportSuccess
    private var _quotesForExport: List<SQuotes> = emptyList()

    private var _favoriteQuoteId: Long? = null


    fun getQuotesForExport(context: Context) {

        if (_liveExportBusy.value == true) return

        _liveExportBusy.value = true
        _liveError.value = null

        _repository.getQuotesForExport(
            viewModelScope,
            context,
            onFinish = { quotes, favoriteQuoteId ->

                if (quotes == null) {

                    resetExport()

                    _liveError.value = R.string.export_failed

                } else if (quotes.isEmpty()) {

                    resetExport()

                    _liveError.value = R.string.export_empty

                } else {

                    _quotesForExport = quotes

                    _favoriteQuoteId = favoriteQuoteId

                    _liveExportReady.value = true

                }
            }
        )
    }

    fun consumeExportReady(): Boolean {

        if (_liveExportReady.value != true) return false

        _liveExportReady.value = false

        return true
    }

    fun resetExport() {

        _quotesForExport = emptyList()

        _favoriteQuoteId = null

        _liveExportReady.value = false

        _liveExportBusy.value = false

    }

    fun clearError() {

        _liveError.value = null

    }

    fun saveQuotesToFile(context: Context, uri: Uri) {

        if (_quotesForExport.isEmpty()) {

            resetExport()

            _liveError.value = R.string.export_empty

            return
        }

        _repository.saveQuotesToFile(
            viewModelScope,
            context,
            uri,
            _quotesForExport,
            _favoriteQuoteId,
            onFinish = { isSuccess ->

                resetExport()

                if (isSuccess) {

                    _liveExportSuccess.value = true

                } else {

                    _liveError.value = R.string.export_failed

                }
            }
        )
    }

    fun consumeExportSuccess(): Boolean {

        if (_liveExportSuccess.value != true) return false

        _liveExportSuccess.value = false

        return true
    }
}