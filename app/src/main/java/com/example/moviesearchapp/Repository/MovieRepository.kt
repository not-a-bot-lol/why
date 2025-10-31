package com.example.moviesearchapp.repository

import com.example.moviesearchapp.model.MovieDetail
import com.example.moviesearchapp.model.SearchResponse
import com.example.moviesearchapp.network.RetrofitInstance

class MovieRepository {
    private val apiService = RetrofitInstance.apiService

    suspend fun searchMovies(query: String, page: Int = 1): Result<SearchResponse> {
        return try {
            val response = apiService.searchMovies(query, page)
            if (response.response == "True") {
                Result.success(response)
            } else {
                Result.failure(Exception(response.error ?: "Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络请求失败: ${e.message}"))
        }
    }

    suspend fun getMovieDetail(imdbId: String): Result<MovieDetail> {
        return try {
            val response = apiService.getMovieDetail(imdbId)
            if (response.response == "True") {
                Result.success(response)
            } else {
                Result.failure(Exception("Failed to fetch movie details"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络请求失败: ${e.message}"))
        }
    }
}