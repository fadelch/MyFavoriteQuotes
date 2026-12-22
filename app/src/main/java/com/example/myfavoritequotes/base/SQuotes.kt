package com.example.myfavoritequotes.base

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "QUOTES")
class SQuotes(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    var quote: String = "",
    var author:  String = ""
    ) {


}