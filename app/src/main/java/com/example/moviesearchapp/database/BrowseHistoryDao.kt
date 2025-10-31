package com.example.moviesearchapp.database

import androidx.room.*
import com.example.moviesearchapp.model.BrowseHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface BrowseHistoryDao {

    // 插入或更新浏览记录
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(history: BrowseHistory)

    // 获取所有浏览记录，按时间倒序排列
    @Query("SELECT * FROM browse_history ORDER BY browseTime DESC")
    fun getAllHistory(): Flow<List<BrowseHistory>>

    // 根据imdbID获取浏览记录
    @Query("SELECT * FROM browse_history WHERE imdbID = :imdbID")
    suspend fun getHistoryByImdbId(imdbID: String): BrowseHistory?

    // 删除所有浏览记录
    @Query("DELETE FROM browse_history")
    suspend fun deleteAll()

    // 删除单条浏览记录
    @Delete
    suspend fun delete(history: BrowseHistory)

    // 更新浏览次数（使用时间戳）
    @Query("UPDATE browse_history SET browseCount = browseCount + 1, browseTime = :browseTime WHERE imdbID = :imdbID")
    suspend fun updateBrowseCount(imdbID: String, browseTime: Long)  // 改为Long类型
}