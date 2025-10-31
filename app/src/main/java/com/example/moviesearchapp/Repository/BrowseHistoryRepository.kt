package com.example.moviesearchapp.repository

import com.example.moviesearchapp.database.AppDatabase
import com.example.moviesearchapp.model.BrowseHistory
import kotlinx.coroutines.flow.Flow

class BrowseHistoryRepository(private val database: AppDatabase) {

    // 添加浏览记录
    suspend fun addBrowseHistory(movie: com.example.moviesearchapp.model.Movie) {
        val existingHistory = database.browseHistoryDao().getHistoryByImdbId(movie.imdbID)

        if (existingHistory != null) {
            // 如果已存在，更新浏览次数和时间
            database.browseHistoryDao().updateBrowseCount(movie.imdbID, System.currentTimeMillis())
        } else {
            // 如果不存在，插入新记录
            val history = BrowseHistory(
                imdbID = movie.imdbID,
                title = movie.title,
                year = movie.year,
                poster = movie.poster
            )
            database.browseHistoryDao().insertOrUpdate(history)
        }
    }

    // 获取所有浏览记录
    fun getAllHistory(): Flow<List<BrowseHistory>> {
        return database.browseHistoryDao().getAllHistory()
    }

    // 删除浏览记录
    suspend fun deleteHistory(history: BrowseHistory) {
        database.browseHistoryDao().delete(history)
    }

    // 清空所有浏览记录
    suspend fun clearAllHistory() {
        database.browseHistoryDao().deleteAll()
    }
}