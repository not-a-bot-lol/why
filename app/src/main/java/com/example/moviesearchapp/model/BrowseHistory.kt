package com.example.moviesearchapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "browse_history")
data class BrowseHistory(
    @PrimaryKey
    val imdbID: String,
    val title: String,
    val year: String,
    val poster: String,
    val browseTime: Long = System.currentTimeMillis(),
    val browseCount: Int = 1
)