package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.extensions.showToast
import com.example.myfavoritequotes.databinding.FragmentAddQuoteBinding
import com.example.myfavoritequotes.landing.viewmodels.AddQuoteViewModel
import com.example.myfavoritequotes.base.extensions.animateButtonPress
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
    private fun setview() {

        updateQuoteCounter()

        _binding.buttonSaveQuote.isEnabled =
            !_viewModel.isSaving()

        _binding.switchFavorite.isEnabled =
            !_viewModel.isSaving()

        handleButtonAnimations()

    }
    private fun setlistener(){
        _binding.buttonSaveQuote.setOnClickListener {
            validateInputs()
        }
    }
    private fun setObserves() {

        _viewModel.liveQuoteId().removeObservers(viewLifecycleOwner)

        _viewModel.liveQuoteId().observe(viewLifecycleOwner) { quoteId ->

            if (!_viewModel.consumeSaveResult()) return@observe

            _binding.buttonSaveQuote.isEnabled = true
            _binding.switchFavorite.isEnabled = true

            if (quoteId != null) {

                if (_viewModel.favoriteSaveFailed()) {

                    showToast(
                        getString(R.string.quote_saved_favorite_failed)
                    )

                } else {

                    showToast(
                        getString(R.string.quote_saved_successfully)
                    )

                }

                findNavController().popBackStack()

            } else {

                showToast(getString(R.string.quote_save_failed))

            }
        }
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
        saveQuote()
    }
    private fun getQuote(): String{
        val quote = _binding.editTextQuote.text.toString().trim()
        return quote
    }

    private fun getAuthor(): String{
        val author = _binding.editTextAuthor.text.toString().trim()
        return author
    }

    private fun isFavorite(): Boolean {

        return _binding.switchFavorite.isChecked

    }
    private fun isQuoteValid(): Boolean {
        return _viewModel.validateQuote(getQuote())
    }

    private fun isAuthorValid(): Boolean {
        return _viewModel.validateAuthor(getAuthor())
    }

    private fun saveQuote() {

        _binding.buttonSaveQuote.isEnabled = false
        _binding.switchFavorite.isEnabled = false

        _viewModel.insertQuote(
            requireContext().applicationContext,
            getQuote(),
            getAuthor(),
            isFavorite()
        )
    }

    private fun handleButtonAnimations() {

        _binding.buttonSaveQuote.animateButtonPress()

        _binding.imageButtonBack.animateButtonPress(0.90f)

    }
}