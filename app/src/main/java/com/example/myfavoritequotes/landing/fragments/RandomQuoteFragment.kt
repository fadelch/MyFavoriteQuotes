package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.myfavoritequotes.databinding.FragmentRandomQuoteBinding
import com.example.myfavoritequotes.landing.viewmodels.RandomQuoteViewModel
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.extensions.showToast
import com.example.myfavoritequotes.landing.viewmodels.AddQuoteViewModel
import androidx.navigation.fragment.findNavController
import com.example.myfavoritequotes.base.extensions.animateButtonPress
import android.animation.ValueAnimator
import androidx.core.animation.doOnEnd
import com.example.myfavoritequotes.base.extensions.animateRandomQuote
class RandomQuoteFragment : BaseFragment() {

    private lateinit var _binding: FragmentRandomQuoteBinding

    private val _viewModel: RandomQuoteViewModel by viewModels()

    private val _addQuoteViewModel: AddQuoteViewModel by viewModels()

    private var _previousQuote: SQuotes? = null

    private var _quoteAnimator: ValueAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentRandomQuoteBinding.inflate(
            inflater, container, false
        )

        return _binding.root
    }

    override fun onStart() {
        super.onStart()

        _viewModel.loadInitialQuote()

        setlistener()
        setview()
        handleback(_binding.imageButtonBack)
        setObserves()
    }

    private fun setview() {

        updateButtons()
        handleButtonAnimations()

    }

    private fun setlistener() {

        _binding.buttonAnotherQuote.setOnClickListener {

            _viewModel.getRandomQuote()

        }

        _binding.buttonSaveQuote.setOnClickListener {

            saveQuote()

        }
    }

    private fun setObserves() {

        _viewModel.liveRandomQuote().removeObservers(viewLifecycleOwner)

        _viewModel.liveRandomQuote().observe(viewLifecycleOwner) { quote ->

            handleRandomQuoteAnimation(quote)

        }

        _viewModel.liveLoading().removeObservers(viewLifecycleOwner)

        _viewModel.liveLoading().observe(viewLifecycleOwner) { isLoading ->

            handleLoading(isLoading)

            updateButtons()

        }

        _viewModel.liveError().removeObservers(viewLifecycleOwner)

        _viewModel.liveError().observe(viewLifecycleOwner) { isError ->

            if (isError) {

                showToast(
                    getString(R.string.random_quote_error)
                )

                _viewModel.clearError()

            }
        }

        _addQuoteViewModel.liveQuoteId().removeObservers(viewLifecycleOwner)

        _addQuoteViewModel.liveQuoteId().observe(viewLifecycleOwner) { quoteId ->

            if (!_addQuoteViewModel.consumeSaveResult()) return@observe

            updateButtons()

            if (quoteId != null) {

                if (_addQuoteViewModel.favoriteSaveFailed()) {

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

                showToast(
                    getString(R.string.quote_save_failed)
                )

            }
        }
    }
    private fun handleRandomQuote(quote: SQuotes?) {

        quote?.let {

            val quoteText = it.quote.trim()
                .removeSurrounding("“", "”")
                .removeSurrounding("\"")

            _binding.textViewRandomQuote.text =
                getString(R.string.quote_format, quoteText)

            _binding.textViewRandomAuthor.text = it.author

        }
    }
    private fun handleLoading(isLoading: Boolean) {

        if (isLoading) {

            _binding.progressBarLoading.visibility = View.VISIBLE

            if (_viewModel.liveRandomQuote().value == null) {

                _binding.textViewRandomQuote.text =
                    getString(R.string.loading_quote)

            }

        } else {

            _binding.progressBarLoading.visibility = View.GONE

            if (_viewModel.liveRandomQuote().value == null) {

                _binding.textViewRandomQuote.text =
                    getString(R.string.random_quote_error)

            }
        }
    }

    private fun updateButtons() {

        val isLoading =
            _viewModel.liveLoading().value == true

        val isSaving =
            _addQuoteViewModel.isSaving()

        val hasQuote =
            _viewModel.liveRandomQuote().value != null

        val isAnimating =
            _quoteAnimator != null

        _binding.buttonSaveQuote.isEnabled =
            hasQuote && !isLoading && !isSaving && !isAnimating

        _binding.buttonAnotherQuote.isEnabled =
            !isLoading && !isSaving && !isAnimating

        _binding.switchFavorite.isEnabled =
            hasQuote && !isLoading && !isSaving && !isAnimating

    }
    private fun saveQuote() {

        val quote = _viewModel.liveRandomQuote().value

        quote?.let {

            _addQuoteViewModel.insertQuote(
                requireContext().applicationContext,
                it.quote,
                it.author,
                _binding.switchFavorite.isChecked
            )

            updateButtons()

        }
    }

    private fun handleButtonAnimations() {

        _binding.buttonAnotherQuote.animateButtonPress()

        _binding.buttonSaveQuote.animateButtonPress()

        _binding.imageButtonBack.animateButtonPress(0.90f)

    }

    private fun handleRandomQuoteAnimation(
        quote: SQuotes?
    ) {

        quote ?: return

        val previousQuote = _previousQuote

        if (previousQuote == null) {

            _previousQuote = quote

            handleRandomQuote(quote)

            updateButtons()

            return
        }

        if (previousQuote.quote == quote.quote &&
            previousQuote.author == quote.author
        ) {

            updateButtons()

            return
        }

        _quoteAnimator?.end()

        val animation = _binding.textViewRandomQuote.animateRandomQuote(
            _binding.textViewRandomAuthor,
            onChange = {

                _binding.switchFavorite.isChecked = false

                _previousQuote = quote

                handleRandomQuote(quote)

            }
        )

        _quoteAnimator = animation

        updateButtons()

        animation.doOnEnd {

            _binding.textViewRandomQuote.alpha = 1f

            _binding.textViewRandomAuthor.alpha = 1f

            _quoteAnimator = null

            updateButtons()

        }

        animation.start()

    }

    override fun onStop() {

        _quoteAnimator?.end()

        super.onStop()

    }

    override fun onDestroyView() {

        _quoteAnimator?.cancel()

        _quoteAnimator = null

        _previousQuote = null

        super.onDestroyView()

    }
}