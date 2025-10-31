package com.example.moviesearchapp.screens

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.moviesearchapp.databinding.ActivityMainBinding
import com.example.moviesearchapp.adapter.MovieAdapter
import com.example.moviesearchapp.R
import com.example.moviesearchapp.viewmodel.MovieViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MovieViewModel by viewModels()
    private lateinit var movieAdapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        setupObservers()

        showEmptyState()
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter(
            onItemClick = { movie ->
                val intent = Intent(this, MovieDetailActivity::class.java).apply {
                    putExtra("imdbId", movie.imdbID)
                }
                startActivity(intent)
            },
            onLoadMore = {
                viewModel.loadNextPage()
            }
        )

        binding.moviesRecyclerView.apply {
            adapter = movieAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            // 添加这个来改善滚动性能
            setHasFixedSize(false)
        }
    }

    private fun setupClickListeners() {
        binding.searchButton.setOnClickListener {
            performSearch()
        }

        // 在 setupClickListeners() 方法中添加：
        binding.historyButton.setOnClickListener {
            val intent = Intent(this, BrowseHistoryActivity::class.java)
            startActivity(intent)
        }

        binding.searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val query = binding.searchEditText.text.toString().trim()
        if (query.isNotEmpty()) {
            // 隐藏键盘
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(binding.searchEditText.windowToken, 0)

            // 重置适配器状态
            movieAdapter.clearData()
            viewModel.searchMovies(query)
        }
    }

    private fun setupObservers() {
        lifecycleScope.launchWhenStarted {
            viewModel.searchResults.collectLatest { movies ->
                movieAdapter.updateMovies(movies)
                if (movies.isNotEmpty()) {
                    showResults()
                } else {
                    // 只有在不是加载状态时才显示空状态
                    if (!viewModel.isLoading.value) {
                        showEmptyResults()
                    }
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.progressBar.isVisible = isLoading
                if (isLoading) {
                    hideAllStates()
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.isLoadingNextPage.collectLatest { isLoadingNextPage ->
                // 使用 post 延迟更新，避免布局冲突
                binding.moviesRecyclerView.post {
                    movieAdapter.setLoadingState(
                        loading = isLoadingNextPage,
                        hasMoreData = viewModel.hasNextPage.value
                    )
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.hasNextPage.collectLatest { hasNextPage ->
                // 使用 post 延迟更新，避免布局冲突
                binding.moviesRecyclerView.post {
                    movieAdapter.setLoadingState(
                        loading = viewModel.isLoadingNextPage.value,
                        hasMoreData = hasNextPage
                    )
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collectLatest { error ->
                error?.let {
                    showError(it)
                    // 错误发生时重置加载状态
                    binding.moviesRecyclerView.post {
                        movieAdapter.setLoadingState(
                            loading = false,
                            hasMoreData = viewModel.hasNextPage.value
                        )
                    }
                }
            }
        }
    }

    private fun showEmptyState() {
        hideAllStates()
        binding.emptyTextView.isVisible = true
        binding.emptyTextView.text = getString(R.string.search_empty)
    }

    private fun showResults() {
        hideAllStates()
        binding.moviesRecyclerView.isVisible = true
    }

    private fun showError(message: String) {
        hideAllStates()
        binding.errorTextView.text = message
        binding.errorTextView.isVisible = true
    }

    private fun showEmptyResults() {
        hideAllStates()
        binding.emptyTextView.isVisible = true
        binding.emptyTextView.text = getString(R.string.search_no_results)
    }

    private fun hideAllStates() {
        binding.progressBar.isVisible = false
        binding.errorTextView.isVisible = false
        binding.emptyTextView.isVisible = false
        binding.moviesRecyclerView.isVisible = false
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.resetPagination()
    }
}