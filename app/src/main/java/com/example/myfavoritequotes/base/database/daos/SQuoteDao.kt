package com.example.myfavoritequotes.base.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myfavoritequotes.base.SQuotes
@Dao
interface SQuoteDao {
    @Insert
    suspend fun insert(quote: SQuotes): Long

    @Query("SELECT * FROM QUOTES ORDER BY id DESC")
    suspend fun getAllQuotes(): List<SQuotes>

    @Query("DELETE FROM QUOTES")
    suspend fun deleteAllQuotes(): Int

    @Query("DELETE FROM QUOTES WHERE id = :id")
    suspend fun deleteQuoteById(id: Long): Int

    @Query("SELECT * FROM QUOTES WHERE id = :id")
    suspend fun getQuoteById(id: Long): SQuotes?

    @Query("SELECT COUNT(*) FROM QUOTES")
    suspend fun getQuotesCount(): Int




}