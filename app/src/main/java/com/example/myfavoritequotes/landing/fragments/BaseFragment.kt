package com.example.myfavoritequotes.landing.fragments

import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

open class BaseFragment : Fragment() {

    protected fun handleback(button: View) {

        button.setOnClickListener {

            findNavController().popBackStack()

        }
    }
}