package com.example.myfavoritequotes.base.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myfavoritequotes.base.SQuotes
import com.example.myfavoritequotes.base.database.daos.SQuoteDao

@Database(
    entities = [SQuotes::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun quoteDao(): SQuoteDao
    companion object{
        @Volatile
        private var INSTACE: AppDatabase?=null

        fun getDatabase(context: Context): AppDatabase{
            return INSTACE?:synchronized(this){
                INSTACE?:Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quotes_database"
                ).build().also {instance->
                    INSTACE= instance
                }
            }

        }
    }
}