package com.example.moviesearchapp.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.moviesearchapp.databinding.ActivityBrowseHistoryBinding
import com.example.moviesearchapp.adapter.BrowseHistoryAdapter
import com.example.moviesearchapp.R
import com.example.moviesearchapp.database.AppDatabase
import com.example.moviesearchapp.repository.BrowseHistoryRepository
import com.example.moviesearchapp.viewmodel.BrowseHistoryViewModel
import com.example.moviesearchapp.viewmodel.BrowseHistoryViewModelFactory
import kotlinx.coroutines.flow.collectLatest

class BrowseHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBrowseHistoryBinding
    private lateinit var browseHistoryAdapter: BrowseHistoryAdapter
    private val viewModel: BrowseHistoryViewModel by viewModels {
        BrowseHistoryViewModelFactory(
            BrowseHistoryRepository(
                AppDatabase.getInstance(this)
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBrowseHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        setupObservers()
    }

    private fun setupToolbar() {
        // 直接设置 Toolbar 的标题和导航按钮，不使用 setSupportActionBar
        binding.toolbar.title = "浏览记录"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 设置导航图标（返回箭头）
        binding.toolbar.setNavigationIcon(R.drawable.ic_baseline_arrow_back_24)
    }

    private fun setupRecyclerView() {
        browseHistoryAdapter = BrowseHistoryAdapter(
            onItemClick = { history ->
                if (history.imdbID.isNotBlank()) {
                    val intent = Intent(this, MovieDetailActivity::class.java).apply {
                        putExtra("imdbId", history.imdbID)
                    }
                    startActivity(intent)
                }
            },
            onItemLongClick = { history ->
                showDeleteConfirmationDialog(history)
            }
        )

        binding.recyclerView.apply {
            adapter = browseHistoryAdapter
            layoutManager = LinearLayoutManager(this@BrowseHistoryActivity)
        }
    }

    private fun setupClickListeners() {
        binding.clearAllButton.setOnClickListener {
            showClearAllConfirmationDialog()
        }
    }

    private fun setupObservers() {
        lifecycleScope.launchWhenStarted {
            viewModel.browseHistory.collectLatest { history ->
                browseHistoryAdapter.updateHistory(history)
                updateEmptyState(history.isEmpty())
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.progressBar.isVisible = isLoading
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collectLatest { error ->
                error?.let {
                    binding.errorTextView.text = it
                    binding.errorTextView.isVisible = true
                    // 自动清除错误消息
                    android.os.Handler(mainLooper).postDelayed({
                        binding.errorTextView.isVisible = false
                    }, 3000)
                }
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyTextView.isVisible = isEmpty
        binding.recyclerView.isVisible = !isEmpty
        binding.clearAllButton.isVisible = !isEmpty
        binding.progressBar.isVisible = false
    }

    private fun showDeleteConfirmationDialog(history: com.example.moviesearchapp.model.BrowseHistory) {
        AlertDialog.Builder(this)
            .setTitle("删除记录")
            .setMessage("确定要删除《${history.title}》的浏览记录吗？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteHistory(history)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showClearAllConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("清空记录")
            .setMessage("确定要清空所有浏览记录吗？")
            .setPositiveButton("清空") { _, _ ->
                viewModel.clearAllHistory()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}