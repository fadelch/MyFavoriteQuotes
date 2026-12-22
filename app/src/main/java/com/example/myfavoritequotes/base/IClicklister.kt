package com.example.myfavoritequotes.base

interface IClicklister {

    fun onFavoriteClicked(quote: SQuotes)

    fun onItemClick(quote: SQuotes)

    fun onItemLongClick(quote: SQuotes)

}