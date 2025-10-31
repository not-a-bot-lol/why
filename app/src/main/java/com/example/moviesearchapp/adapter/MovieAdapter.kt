package com.example.moviesearchapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.moviesearchapp.R
import com.example.moviesearchapp.model.Movie

class MovieAdapter(
    private var movies: List<Movie> = emptyList(),
    private val onItemClick: (Movie) -> Unit,
    private val onLoadMore: (() -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_ITEM = 0
        private const val TYPE_LOADING = 1
    }

    private var isLoading = false
    private var hasMore = false
    private var loadMoreTriggered = false

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val movieTitle: TextView = itemView.findViewById(R.id.movieTitle)
        private val movieYear: TextView = itemView.findViewById(R.id.movieYear)
        private val movieType: TextView = itemView.findViewById(R.id.movieType)
        private val moviePoster: ImageView = itemView.findViewById(R.id.moviePoster)

        fun bind(movie: Movie) {
            movieTitle.text = movie.title
            movieYear.text = movie.year
            movieType.text = movie.type

            moviePoster.load(movie.poster) {
                crossfade(true)
                placeholder(R.drawable.ic_baseline_image_24)
                error(R.drawable.ic_baseline_broken_image_24)
            }

            itemView.setOnClickListener {
                onItemClick(movie)
            }
        }
    }

    inner class LoadingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun getItemViewType(position: Int): Int {
        return if (position == movies.size && hasMore) TYPE_LOADING else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_ITEM -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_movie, parent, false)
                MovieViewHolder(view)
            }
            TYPE_LOADING -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_loading, parent, false)
                LoadingViewHolder(view)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MovieViewHolder -> {
                if (position < movies.size) {
                    holder.bind(movies[position])
                }
            }
            is LoadingViewHolder -> {
                // 只在未加载且还有更多数据且未触发过时触发加载更多
                if (!isLoading && hasMore && !loadMoreTriggered) {
                    loadMoreTriggered = true
                    isLoading = true
                    // 使用 post 延迟执行，避免在布局过程中触发
                    holder.itemView.post {
                        onLoadMore?.invoke()
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return movies.size + if (hasMore) 1 else 0
    }

    fun updateMovies(newMovies: List<Movie>) {
        val oldSize = movies.size
        movies = newMovies
        // 使用安全的方式通知数据变化
        if (oldSize == 0) {
            notifyDataSetChanged()
        } else {
            // 避免在滚动时更新
            safeNotifyDataSetChanged()
        }
        loadMoreTriggered = false
    }

    fun setLoadingState(loading: Boolean, hasMoreData: Boolean) {
        val oldHasMore = hasMore
        val oldIsLoading = isLoading

        isLoading = loading
        hasMore = hasMoreData

        // 重置触发标志当加载完成时
        if (!loading) {
            loadMoreTriggered = false
        }

        // 只有在状态真正改变时才通知更新
        if (oldHasMore != hasMoreData || oldIsLoading != loading) {
            safeNotifyItemChanged(movies.size)
        }
    }

    private fun safeNotifyDataSetChanged() {
        try {
            notifyDataSetChanged()
        } catch (e: IllegalStateException) {
            // 如果 RecyclerView 正在布局，稍后重试
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                notifyDataSetChanged()
            }
        }
    }

    private fun safeNotifyItemChanged(position: Int) {
        try {
            notifyItemChanged(position)
        } catch (e: IllegalStateException) {
            // 如果 RecyclerView 正在布局，稍后重试
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (position < itemCount) {
                    notifyItemChanged(position)
                }
            }
        }
    }

    fun clearData() {
        movies = emptyList()
        hasMore = false
        isLoading = false
        loadMoreTriggered = false
        safeNotifyDataSetChanged()
    }
}