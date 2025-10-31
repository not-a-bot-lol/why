package com.example.moviesearchapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.moviesearchapp.model.BrowseHistory

@Database(
    entities = [BrowseHistory::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)  // 添加这行
abstract class AppDatabase : RoomDatabase() {
    abstract fun browseHistoryDao(): BrowseHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "movie_search_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}