package com.example.moviesearchapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviesearchapp.model.Movie
import com.example.moviesearchapp.model.MovieDetail
import com.example.moviesearchapp.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {
    private val repository = MovieRepository()

    // 分页相关状态
    private val _currentPage = MutableStateFlow(1)
    private val _totalPages = MutableStateFlow(1)
    private val _hasNextPage = MutableStateFlow(false)
    private val _isLoadingNextPage = MutableStateFlow(false)
    private var currentQuery = ""

    private val _searchResults = MutableStateFlow<List<Movie>>(emptyList())
    val searchResults: StateFlow<List<Movie>> = _searchResults.asStateFlow()

    private val _selectedMovie = MutableStateFlow<MovieDetail?>(null)
    val selectedMovie: StateFlow<MovieDetail?> = _selectedMovie.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // 分页状态
    val hasNextPage: StateFlow<Boolean> = _hasNextPage.asStateFlow()
    val isLoadingNextPage: StateFlow<Boolean> = _isLoadingNextPage.asStateFlow()

    fun searchMovies(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _currentPage.value = 1
            _hasNextPage.value = false
            _isLoadingNextPage.value = false
            currentQuery = query

            try {
                val result = repository.searchMovies(query, 1)
                if (result.isSuccess) {
                    val response = result.getOrNull()!!
                    val movies = response.search ?: emptyList()
                    _searchResults.value = movies

                    // 计算总页数
                    val totalResults = response.totalResultsInt
                    _totalPages.value = if (totalResults > 0) {
                        (totalResults + 9) / 10
                    } else {
                        1
                    }
                    _hasNextPage.value = _currentPage.value < _totalPages.value && movies.isNotEmpty()
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "搜索失败"
                    _searchResults.value = emptyList()
                    _hasNextPage.value = false
                }
            } catch (e: Exception) {
                _error.value = "网络错误: ${e.message}"
                _searchResults.value = emptyList()
                _hasNextPage.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNextPage() {
        // 防止重复加载
        if (_isLoadingNextPage.value || !_hasNextPage.value || currentQuery.isBlank()) {
            return
        }

        viewModelScope.launch {
            _isLoadingNextPage.value = true

            try {
                val nextPage = _currentPage.value + 1
                val result = repository.searchMovies(currentQuery, nextPage)
                if (result.isSuccess) {
                    val response = result.getOrNull()!!
                    val newMovies = response.search ?: emptyList()

                    if (newMovies.isNotEmpty()) {
                        // 合并现有结果和新结果
                        val currentMovies = _searchResults.value
                        _searchResults.value = currentMovies + newMovies
                        _currentPage.value = nextPage
                        _hasNextPage.value = nextPage < _totalPages.value
                    } else {
                        // 没有新数据，停止加载更多
                        _hasNextPage.value = false
                    }
                } else {
                    _error.value = "加载更多失败: ${result.exceptionOrNull()?.message}"
                    _hasNextPage.value = false
                }
            } catch (e: Exception) {
                _error.value = "网络错误: ${e.message}"
                _hasNextPage.value = false
            } finally {
                _isLoadingNextPage.value = false
            }
        }
    }

    fun getMovieDetail(imdbId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getMovieDetail(imdbId)
                if (result.isSuccess) {
                    _selectedMovie.value = result.getOrNull()
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "获取详情失败"
                }
            } catch (e: Exception) {
                _error.value = "网络错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSelectedMovie() {
        _selectedMovie.value = null
    }

    // 重置分页状态
    fun resetPagination() {
        _currentPage.value = 1
        _totalPages.value = 1
        _hasNextPage.value = false
        _isLoadingNextPage.value = false
        currentQuery = ""
        _searchResults.value = emptyList()
    }
}