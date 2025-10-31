package com.example.moviesearchapp.network

import com.example.moviesearchapp.model.MovieDetail
import com.example.moviesearchapp.model.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("/")
    suspend fun searchMovies(
        @Query("s") query: String,
        @Query("page") page: Int = 1, // 添加分页参数
        @Query("apikey") apiKey: String = RetrofitInstance.API_KEY
    ): SearchResponse

    @GET("/")
    suspend fun getMovieDetail(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String = RetrofitInstance.API_KEY
    ): MovieDetail
}