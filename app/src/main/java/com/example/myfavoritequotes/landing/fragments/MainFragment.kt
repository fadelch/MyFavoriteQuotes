package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myfavoritequotes.databinding.FragmentMainBinding
import com.example.myfavoritequotes.landing.viewmodels.MainViewModel
import androidx.navigation.fragment.findNavController
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.IClicklister
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.landing.adapters.QuoteAdapter
import com.example.myfavoritequotes.base.extensions.showQuoteDialog
class MainFragment: BaseFragment(), IClicklister {
    private lateinit var  _binding: FragmentMainBinding
    private  val _viewModel: MainViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(
            inflater,container,false
        )
        return _binding.root
    }

    override fun onStart() {
        super.onStart()

        _viewModel.getQuotes(requireContext())


        setlistener()
        setview()
        handleback()
        setObserves()


    }
    private fun setview() {

    }

    private fun setlistener() {
        _binding.buttonAddQuote.setOnClickListener {
            findNavController().navigate(
                R.id.action_mainFragment_to_addQuoteFragment
            )
        }
    }

    private fun handleback() {

    }

    private fun setObserves() {
     _viewModel.liveQuotes().removeObservers(viewLifecycleOwner)
     _viewModel.liveQuotes().observe(viewLifecycleOwner){quotes ->
         _binding.textViewQuotesCount.text= getString(R.string.quotes_saved,quotes.size)

         _binding.recyclerViewQuotes.adapter = QuoteAdapter(quotes).apply {
             inter = this@MainFragment
         }
     }
    }

    override fun onFavoriteClicked(quote: SQuotes) {

        _viewModel.quote = quote

        Log.d("MainFragment", "Favorite clicked: ${quote.id}")

    }

    override fun onItemClick(quote: SQuotes) {

        _viewModel.quote = quote

        showQuoteDialog(
            quote.quote,
            quote.author
        )

    }

    override fun onItemLongClick(quote: SQuotes) {

        _viewModel.quote = quote

        Log.d("MainFragment", "Long click: ${quote.id}")

    }
}