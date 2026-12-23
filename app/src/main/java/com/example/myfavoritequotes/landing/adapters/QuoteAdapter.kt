package com.example.myfavoritequotes.landing.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myfavoritequotes.base.IClicklister
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.databinding.ViewHolderQuoteBinding
import com.example.myfavoritequotes.landing.viewholders.QuoteViewHolder

class QuoteAdapter(
    private val quotes: ArrayList<SQuotes>
): RecyclerView.Adapter<QuoteViewHolder>()
{
 var inter: IClicklister?=null
    private var _favoriteQuoteId: Long? = null
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int): QuoteViewHolder {
        val binding = ViewHolderQuoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuoteViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: QuoteViewHolder,
        position: Int
    ) {

        val quote = quotes[position]

        holder.bind(quote)

        holder.bindFavorite(quote.id == _favoriteQuoteId)

        holder.binding.imageButtonFavorite.setOnClickListener {

            inter?.onFavoriteClicked(quote)

        }

        holder.binding.root.setOnClickListener {

            inter?.onItemClick(quote)

        }

        holder.binding.root.setOnLongClickListener {

            inter?.onItemLongClick(quote)

            true
        }
    }

    override fun getItemCount(): Int {
        return quotes.size
    }

    fun updateFavorite(favoriteQuoteId: Long?) {

        if (_favoriteQuoteId == favoriteQuoteId) return

        val oldPosition = quotes.indexOfFirst {
            it.id == _favoriteQuoteId
        }

        val newPosition = quotes.indexOfFirst {
            it.id == favoriteQuoteId
        }

        _favoriteQuoteId = favoriteQuoteId

        if (oldPosition != -1) {
            notifyItemChanged(oldPosition)
        }

        if (newPosition != -1) {
            notifyItemChanged(newPosition)
        }
    }
}