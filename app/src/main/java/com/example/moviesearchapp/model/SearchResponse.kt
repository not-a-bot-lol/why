package com.example.moviesearchapp.model

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("Search") val search: List<Movie>? = emptyList(),
    @SerializedName("totalResults") val totalResults: String? = "0",
    @SerializedName("Response") val response: String = "False",
    @SerializedName("Error") val error: String? = null
) {
    val totalResultsInt: Int
        get() = totalResults?.toIntOrNull() ?: 0
}