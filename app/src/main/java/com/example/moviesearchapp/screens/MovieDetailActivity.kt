package com.example.moviesearchapp.screens

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.moviesearchapp.R
import com.example.moviesearchapp.databinding.ActivityMovieDetailBinding
import com.example.moviesearchapp.repository.BrowseHistoryRepository
import com.example.moviesearchapp.database.AppDatabase
import com.example.moviesearchapp.viewmodel.MovieViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MovieDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMovieDetailBinding
    private val viewModel: MovieViewModel by viewModels()
    private lateinit var browseHistoryRepository: BrowseHistoryRepository

    companion object {
        private const val TAG = "MovieDetailActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovieDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化浏览记录仓库
        val database = AppDatabase.getInstance(this)
        browseHistoryRepository = BrowseHistoryRepository(database)

        val imdbId = intent.getStringExtra("imdbId")

        if (imdbId.isNullOrBlank()) {
            Log.e(TAG, "imdbId is null or blank")
            finish()
            return
        }

        Log.d(TAG, "Loading movie details for: $imdbId")

        setupObservers()
        viewModel.getMovieDetail(imdbId)
    }

    private fun setupObservers() {
        lifecycleScope.launchWhenStarted {
            viewModel.selectedMovie.collectLatest { movie ->
                movie?.let {
                    updateUI(it)
                    // 记录浏览历史
                    recordBrowseHistory(it)
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.isLoading.collectLatest { isLoading ->
                // 可以在这里处理加载状态
                if (isLoading) {
                    binding.detailPlot.text = "加载中..."
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collectLatest { error ->
                error?.let {
                    Log.e(TAG, "Error loading movie: $it")
                    binding.detailPlot.text = "加载失败: $it"
                }
            }
        }
    }

    private fun updateUI(movie: com.example.moviesearchapp.model.MovieDetail) {
        try {
            binding.detailTitle.text = movie.title ?: "未知标题"
            binding.detailYear.text = movie.year ?: "未知年份"
            binding.detailRated.text = "${getString(R.string.movie_rated)}: ${movie.rated ?: "未知"}"
            binding.detailRuntime.text = "${getString(R.string.movie_runtime)}: ${movie.runtime ?: "未知"}"
            binding.detailGenre.text = "${getString(R.string.movie_genre)}: ${movie.genre ?: "未知"}"
            binding.detailPlot.text = movie.plot?.ifEmpty { "暂无剧情简介" } ?: "暂无剧情简介"
            binding.detailDirector.text = "${getString(R.string.movie_director)}: ${movie.director?.ifEmpty { "未知" } ?: "未知"}"
            binding.detailActors.text = "${getString(R.string.movie_actors)}: ${movie.actors?.ifEmpty { "未知" } ?: "未知"}"

            val ratingText = if (!movie.imdbRating.isNullOrEmpty() && movie.imdbRating != "N/A") {
                "${movie.imdbRating}/10"
            } else {
                "暂无评分"
            }
            binding.detailRating.text = "${getString(R.string.movie_rating)}: $ratingText"

            // 加载海报
            binding.detailPoster.load(movie.poster) {
                crossfade(true)
                placeholder(R.drawable.ic_baseline_image_24)
                error(R.drawable.ic_baseline_broken_image_24)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating UI: ${e.message}", e)
            binding.detailPlot.text = "显示数据时出错"
        }
    }

    private fun recordBrowseHistory(movie: com.example.moviesearchapp.model.MovieDetail) {
        lifecycleScope.launch {
            try {
                val simpleMovie = com.example.moviesearchapp.model.Movie(
                    title = movie.title ?: "未知标题",
                    year = movie.year ?: "未知年份",
                    imdbID = movie.imdbID ?: "",
                    type = movie.type ?: "movie",
                    poster = movie.poster ?: ""
                )

                if (simpleMovie.imdbID.isNotBlank()) {
                    browseHistoryRepository.addBrowseHistory(simpleMovie)
                    Log.d(TAG, "Browse history recorded for: ${simpleMovie.title}")
                } else {
                    Log.e(TAG, "Cannot record browse history: imdbID is blank")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error recording browse history: ${e.message}", e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.clearSelectedMovie()
    }
}