package com.example.myfavoritequotes.landing.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.myfavoritequotes.databinding.FragmentMainBinding
import com.example.myfavoritequotes.landing.viewmodels.MainViewModel
import androidx.navigation.fragment.findNavController
import com.example.myfavoritequotes.R
class MainFragment: BaseFragment() {
    private lateinit var  _binding: FragmentMainBinding
    private  val _viewModel: MainViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMainBinding.inflate(
            inflater,container,false
        )
        return _binding.root
    }

    override fun onStart() {
        super.onStart()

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

    }
}