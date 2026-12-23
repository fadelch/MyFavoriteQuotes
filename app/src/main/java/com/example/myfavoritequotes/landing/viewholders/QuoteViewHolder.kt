package com.example.myfavoritequotes.landing.viewholders

import androidx.recyclerview.widget.RecyclerView
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.databinding.ViewHolderQuoteBinding

class QuoteViewHolder(
    val binding: ViewHolderQuoteBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(quote: SQuotes) {

        val quoteText = quote.quote.trim()
            .removeSurrounding("“", "”")
            .removeSurrounding("\"")

        binding.textViewQuote.text =
            binding.root.context.getString(
                R.string.quote_format,
                quoteText
            )

        binding.textViewAuthor.text = quote.author

    }
    fun bindFavorite(isFavorite: Boolean) {

        if (isFavorite) {

            binding.imageButtonFavorite.setImageResource(
                R.drawable.ic_heart_filled
            )

        } else {

            binding.imageButtonFavorite.setImageResource(
                R.drawable.ic_heart_outline
            )

        }
    }
}