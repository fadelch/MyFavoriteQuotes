package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.myfavoritequotes.databinding.FragmentMainBinding
import com.example.myfavoritequotes.landing.viewmodels.MainViewModel
import androidx.navigation.fragment.findNavController
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.IClicklister
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.adapters.QuoteAdapter
import com.example.myfavoritequotes.base.extensions.showQuoteDialog
import com.example.myfavoritequotes.base.extensions.showToast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myfavoritequotes.base.extensions.showConfirmationDialog
import com.example.myfavoritequotes.base.extensions.animateQuoteEntrance
import com.example.myfavoritequotes.base.extensions.animateFavoriteQuote
import com.example.myfavoritequotes.base.extensions.animateButtonPress
class MainFragment: BaseFragment(), IClicklister {
    private lateinit var  _binding: FragmentMainBinding
    private  val _viewModel: MainViewModel by viewModels()

    private var _hasAnimatedQuotes = false
    private var _previousFavoriteId: Long? = null

    private var _hasLoadedFavorite = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentMainBinding.inflate(
            inflater, container, false
        )

        _hasAnimatedQuotes = false

        _previousFavoriteId = null

        _hasLoadedFavorite = false

        return _binding.root
    }

    override fun onStart() {
        super.onStart()

        _viewModel.getQuotes(requireContext())
        _viewModel.getFavoriteQuote(requireContext())

        setlistener()
        setview()
        setObserves()
    }
    private fun setview() {

        _binding.recyclerViewQuotes.layoutManager =
            LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.VERTICAL,
                false
            )

        handleButtonAnimations()

    }
    private fun handleButtonAnimations() {

        _binding.buttonAddQuote.animateButtonPress()

        _binding.fabRandomQuote.animateButtonPress(0.90f)

        _binding.imageButtonSettings.animateButtonPress(0.90f)

    }

    private fun setlistener() {

        _binding.buttonAddQuote.setOnClickListener {

            findNavController().navigate(
                R.id.action_mainFragment_to_addQuoteFragment
            )

        }

        _binding.cardViewFavorite.setOnClickListener {

            _viewModel.liveFavoriteQuote().value?.let { favoriteQuote ->

                showQuoteDialog(
                    favoriteQuote.quote,
                    favoriteQuote.author
                )

            }
        }

        _binding.fabRandomQuote.setOnClickListener {

            findNavController().navigate(
                R.id.action_mainFragment_to_randomQuoteFragment
            )

        }

        _binding.imageButtonSettings.setOnClickListener {

            findNavController().navigate(
                R.id.action_mainFragment_to_settingsFragment
            )

        }
    }

    private fun setObserves() {

        _viewModel.liveQuotes().removeObservers(viewLifecycleOwner)

        _viewModel.liveQuotes().observe(viewLifecycleOwner) { quotes ->

            handleEmptyState(quotes)

            _binding.textViewQuotesCount.text =
                resources.getQuantityString(
                    R.plurals.quotes_saved,
                    quotes.size,
                    quotes.size
                )

            _binding.recyclerViewQuotes.adapter =
                QuoteAdapter(quotes).apply {

                    inter = this@MainFragment

                    updateFavorite(
                        _viewModel.liveFavoriteQuote().value?.id
                    )
                }

            handleQuoteAnimation(quotes)

        }

        _viewModel.liveFavoriteQuote().removeObservers(viewLifecycleOwner)

        _viewModel.liveFavoriteQuote().observe(viewLifecycleOwner) { favoriteQuote ->

            val adapter =
                _binding.recyclerViewQuotes.adapter as? QuoteAdapter

            adapter?.updateFavorite(favoriteQuote?.id)

            handleFavoriteQuote(favoriteQuote)

            handleFavoriteAnimation(favoriteQuote)

        }

        _viewModel.liveFavoriteError().removeObservers(viewLifecycleOwner)

        _viewModel.liveFavoriteError().observe(viewLifecycleOwner) { error ->

            error?.let {

                showToast(getString(it))

                _viewModel.clearFavoriteError()

            }
        }

        _viewModel.liveQuoteDeleted().removeObservers(viewLifecycleOwner)

        _viewModel.liveQuoteDeleted().observe(viewLifecycleOwner) { isDeleted ->

            if (!_viewModel.consumeDeleteResult()) return@observe

            if (isDeleted) {

                if (_viewModel.favoriteCleanupFailed()) {

                    showToast(
                        getString(R.string.quote_deleted_cleanup_failed)
                    )

                } else {

                    showToast(
                        getString(R.string.quote_deleted_successfully)
                    )

                }

            } else {

                showToast(
                    getString(R.string.quote_delete_failed)
                )

            }
        }
    }

    private fun handleFavoriteQuote(favoriteQuote: SQuotes?) {

        if (favoriteQuote != null) {

            val quoteText = favoriteQuote.quote.trim()
                .removeSurrounding("“", "”")
                .removeSurrounding("\"")

            _binding.textViewFavoriteQuote.text =
                getString(R.string.quote_format, quoteText)

            _binding.textViewFavoriteAuthor.text =
                favoriteQuote.author

        } else {

            _binding.textViewFavoriteQuote.text =
                getString(R.string.no_favorite_quote)

            _binding.textViewFavoriteAuthor.text =
                getString(R.string.favorite_hint)

        }
    }

    private fun handleEmptyState(quotes: ArrayList<SQuotes>) {

        if (quotes.isEmpty()) {

            _binding.layoutEmptyQuotes.visibility = View.VISIBLE
            _binding.recyclerViewQuotes.visibility = View.GONE

        } else {

            _binding.layoutEmptyQuotes.visibility = View.GONE
            _binding.recyclerViewQuotes.visibility = View.VISIBLE

        }
    }

    override fun onFavoriteClicked(quote: SQuotes) {

        _viewModel.quote = quote

        _viewModel.toggleFavoriteQuote(
            requireContext(),
            quote
        )

    }

    override fun onItemClick(quote: SQuotes) {

        _viewModel.quote = quote

        showQuoteDialog(
            quote.quote,
            quote.author
        )

    }

    override fun onItemLongClick(quote: SQuotes) {

        if (_viewModel.isDeleting()) return

        _viewModel.quote = quote

        showConfirmationDialog(
            getString(R.string.delete_quote),
            getString(R.string.delete_quote_message),
            onConfirm = {

                _viewModel.deleteQuote(
                    requireContext(),
                    quote.id
                )

            }
        )
    }

    private fun handleQuoteAnimation(
        quotes: ArrayList<SQuotes>
    ) {

        if (_hasAnimatedQuotes) return

        if (quotes.isEmpty()) return

        _hasAnimatedQuotes = true

        _binding.recyclerViewQuotes.animateQuoteEntrance()

    }

    private fun handleFavoriteAnimation(
        favoriteQuote: SQuotes?
    ) {

        val currentFavoriteId = favoriteQuote?.id

        if (_hasLoadedFavorite &&
            _previousFavoriteId != currentFavoriteId
        ) {

            _binding.textViewFavoriteQuote.animateFavoriteQuote()

            _binding.textViewFavoriteAuthor.animateFavoriteQuote(
                80L
            )

        }

        _previousFavoriteId = currentFavoriteId

        _hasLoadedFavorite = true

    }
}