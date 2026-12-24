package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.myfavoritequotes.databinding.FragmentSettingsBinding
import androidx.fragment.app.activityViewModels
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.extensions.showQuoteDialog
import com.example.myfavoritequotes.base.extensions.showToast
import com.example.myfavoritequotes.landing.viewmodels.SettingsViewModel
import com.example.myfavoritequotes.base.extensions.showConfirmationDialog
import com.example.myfavoritequotes.base.DataStoreManager
class SettingsFragment : BaseFragment() {

    private lateinit var _binding: FragmentSettingsBinding
    private val _viewModel: SettingsViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentSettingsBinding.inflate(
            inflater, container, false
        )

        return _binding.root
    }

    override fun onStart() {
        super.onStart()

        _viewModel.getQuotesCount(requireContext())
        _viewModel.getFavoriteQuote(requireContext())


        setlistener()
        setview()
        handleback(_binding.imageButtonBack)
        setObserves()
    }

    private fun setview() {

        updateClearButton()

    }

    private fun setlistener() {

        _binding.cardViewFavorite.setOnClickListener {

            _viewModel.liveFavoriteQuote().value?.let { favoriteQuote ->

                showQuoteDialog(
                    favoriteQuote.quote,
                    favoriteQuote.author
                )

            }
        }

        _binding.buttonLightMode.setOnClickListener {

            _viewModel.setThemeMode(
                requireContext(),
                DataStoreManager.THEME_LIGHT
            )

        }

        _binding.buttonDarkMode.setOnClickListener {

            _viewModel.setThemeMode(
                requireContext(),
                DataStoreManager.THEME_DARK
            )

        }

        _binding.buttonSystemMode.setOnClickListener {

            _viewModel.setThemeMode(
                requireContext(),
                DataStoreManager.THEME_SYSTEM
            )

        }

        _binding.buttonClearAllQuotes.setOnClickListener {

            showConfirmationDialog(
                getString(R.string.delete_all_quotes),
                getString(R.string.delete_all_quotes_message),
                onConfirm = {

                    _viewModel.clearAllQuotes(requireContext())

                    updateClearButton()

                }
            )
        }
    }
    private fun setObserves() {

        _viewModel.liveQuotesCount().removeObservers(viewLifecycleOwner)

        _viewModel.liveQuotesCount().observe(viewLifecycleOwner) { count ->

            handleQuotesCount(count)

            updateClearButton()

        }

        _viewModel.liveFavoriteQuote().removeObservers(viewLifecycleOwner)

        _viewModel.liveFavoriteQuote().observe(viewLifecycleOwner) { favoriteQuote ->

            handleFavoriteQuote(favoriteQuote)

        }

        _viewModel.liveError().removeObservers(viewLifecycleOwner)

        _viewModel.liveError().observe(viewLifecycleOwner) { error ->

            error?.let {

                showToast(getString(it))

                _viewModel.clearError()

            }
        }

        _viewModel.liveQuotesCleared().removeObservers(viewLifecycleOwner)

        _viewModel.liveQuotesCleared().observe(viewLifecycleOwner) { isCleared ->

            if (!_viewModel.consumeClearResult()) return@observe

            updateClearButton()

            if (isCleared) {

                if (_viewModel.favoriteCleanupFailed()) {

                    showToast(
                        getString(R.string.quotes_cleared_cleanup_failed)
                    )

                } else {

                    showToast(
                        getString(R.string.quotes_cleared_successfully)
                    )

                }

            } else {

                showToast(
                    getString(R.string.quotes_clear_failed)
                )

            }
        }


        _viewModel.liveThemeMode().removeObservers(viewLifecycleOwner)

        _viewModel.liveThemeMode().observe(viewLifecycleOwner) { themeMode ->

            handleThemeMode(themeMode)

        }

        _viewModel.liveThemeBusy().removeObservers(viewLifecycleOwner)

        _viewModel.liveThemeBusy().observe(viewLifecycleOwner) { isBusy ->

            handleThemeBusy(isBusy)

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
                getString(R.string.settings_favorite_hint)

        }
    }
    private fun handleQuotesCount(count: Int?) {

        if (count != null) {

            _binding.textViewQuotesCount.text =
                count.toString()

        } else {

            _binding.textViewQuotesCount.text = "—"

        }
    }

    private fun updateClearButton() {

        val count = _viewModel.liveQuotesCount().value

        val isClearing = _viewModel.isClearing()

        _binding.buttonClearAllQuotes.isEnabled =
            (count ?: 0) > 0 && !isClearing

    }

    private fun handleThemeMode(themeMode: Int) {

        when (themeMode) {

            DataStoreManager.THEME_LIGHT -> {

                _binding.toggleGroupTheme.check(
                    R.id.buttonLightMode
                )

            }

            DataStoreManager.THEME_DARK -> {

                _binding.toggleGroupTheme.check(
                    R.id.buttonDarkMode
                )

            }

            else -> {

                _binding.toggleGroupTheme.check(
                    R.id.buttonSystemMode
                )

            }
        }
    }
    private fun handleThemeBusy(isBusy: Boolean) {

        _binding.buttonLightMode.isEnabled = !isBusy

        _binding.buttonDarkMode.isEnabled = !isBusy

        _binding.buttonSystemMode.isEnabled = !isBusy

    }
}