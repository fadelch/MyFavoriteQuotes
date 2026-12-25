package com.example.landing.viewmodels

import com.example.myfavoritequotes.landing.viewmodels.AddQuoteViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AddQuoteViewModelTest {

    private lateinit var _viewModel: AddQuoteViewModel

    @Before
    fun setup() {

        _viewModel = AddQuoteViewModel()

    }

    @Test
    fun validateQuote_validQuote_returnsTrue() {

        val result = _viewModel.validateQuote(
            "Never stop learning."
        )

        assertTrue(result)

    }

    @Test
    fun validateQuote_emptyQuote_returnsFalse() {

        val result = _viewModel.validateQuote("")

        assertFalse(result)

    }

    @Test
    fun validateQuote_spacesOnly_returnsFalse() {

        val result = _viewModel.validateQuote("     ")

        assertFalse(result)

    }

    @Test
    fun validateQuote_500Characters_returnsTrue() {

        val quote = "A".repeat(500)

        val result = _viewModel.validateQuote(quote)

        assertTrue(result)

    }

    @Test
    fun validateQuote_moreThan500Characters_returnsFalse() {

        val quote = "A".repeat(501)

        val result = _viewModel.validateQuote(quote)

        assertFalse(result)

    }

    @Test
    fun validateQuote_arabicQuote_returnsTrue() {

        val result = _viewModel.validateQuote(
            "لا تتوقف عن التعلم"
        )

        assertTrue(result)

    }

    @Test
    fun validateAuthor_validAuthor_returnsTrue() {

        val result = _viewModel.validateAuthor(
            "Fadel Chaaban"
        )

        assertTrue(result)

    }

    @Test
    fun validateAuthor_emptyAuthor_returnsFalse() {

        val result = _viewModel.validateAuthor("")

        assertFalse(result)

    }

    @Test
    fun validateAuthor_spacesOnly_returnsFalse() {

        val result = _viewModel.validateAuthor("     ")

        assertFalse(result)

    }

    @Test
    fun isSaving_initialState_returnsFalse() {

        val result = _viewModel.isSaving()

        assertFalse(result)

    }

    @Test
    fun consumeSaveResult_initialState_returnsFalse() {

        val result = _viewModel.consumeSaveResult()

        assertFalse(result)

    }
}