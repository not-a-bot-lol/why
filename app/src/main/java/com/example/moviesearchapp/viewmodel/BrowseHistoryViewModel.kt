package com.example.moviesearchapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviesearchapp.model.BrowseHistory
import com.example.moviesearchapp.repository.BrowseHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BrowseHistoryViewModel(private val repository: BrowseHistoryRepository) : ViewModel() {

    private val _browseHistory = MutableStateFlow<List<BrowseHistory>>(emptyList())
    val browseHistory: StateFlow<List<BrowseHistory>> = _browseHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadBrowseHistory()
    }

    fun loadBrowseHistory() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getAllHistory().collect { history ->
                    _browseHistory.value = history
                }
            } catch (e: Exception) {
                _error.value = "加载浏览记录失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteHistory(history: BrowseHistory) {
        viewModelScope.launch {
            try {
                repository.deleteHistory(history)
                // 列表会自动更新，因为我们在collect Flow
            } catch (e: Exception) {
                _error.value = "删除记录失败: ${e.message}"
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            try {
                repository.clearAllHistory()
                // 列表会自动更新
            } catch (e: Exception) {
                _error.value = "清空记录失败: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}