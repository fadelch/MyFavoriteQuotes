package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.myfavoritequotes.databinding.FragmentAddQuoteBinding
import com.example.myfavoritequotes.landing.viewmodels.AddQuoteViewModel
import androidx.navigation.fragment.findNavController
import androidx.core.widget.doAfterTextChanged
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.extensions.showToast

class AddQuoteFragment: BaseFragment() {
    private lateinit var _binding: FragmentAddQuoteBinding
    private val _viewModel: AddQuoteViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        _binding = FragmentAddQuoteBinding.inflate(inflater,container,false)


        _binding.editTextQuote.doAfterTextChanged {
            updateQuoteCounter()
        }


        return _binding.root
    }

    override fun onStart() {
        super.onStart()

        setlistener()
        setview()
        handleback(_binding.imageButtonBack)
        setObserves()
    }
    private fun setview(){
        updateQuoteCounter()
    }
    private fun setlistener(){
        _binding.buttonSaveQuote.setOnClickListener {
            validateInputs()
        }
    }
    private fun setObserves(){

    }
    private fun updateQuoteCounter(){
        val count = _binding.editTextQuote.text.length

        _binding.textViewQuoteCounter.text = getString(R.string.quote_counter,count)
    }

    private fun validateInputs(){
        _binding.editTextQuote.error = null
        _binding.editTextAuthor.error = null

        if(!isQuoteValid()){
            _binding.editTextQuote.error = getString(R.string.error_empty_quote)
            _binding.editTextQuote.requestFocus()
            return
        }
        if(!isAuthorValid()){
            _binding.editTextAuthor.error = getString(R.string.error_empty_author)
            _binding.editTextAuthor.requestFocus()
            return
        }
        showToast(getString(R.string.validation_success))
    }
    private fun getQuote(): String{
        val quote = _binding.editTextQuote.text.toString().trim()
        return quote
    }

    private fun getAuthor(): String{
        val author = _binding.editTextAuthor.text.toString().trim()
        return author
    }

    private fun isQuoteValid(): Boolean {
        return _viewModel.validateQuote(getQuote())
    }

    private fun isAuthorValid(): Boolean {
        return _viewModel.validateAuthor(getAuthor())
    }
}