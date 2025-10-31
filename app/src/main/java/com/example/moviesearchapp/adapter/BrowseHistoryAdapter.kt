package com.example.moviesearchapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.moviesearchapp.R
//import com.example.moviesearchapp.model.BrowseHistory
import java.text.SimpleDateFormat
import java.util.*

class BrowseHistoryAdapter(
    private var historyList: List<BrowseHistory> = emptyList(),
    private val onItemClick: (BrowseHistory) -> Unit,
    private val onItemLongClick: (BrowseHistory) -> Unit
) : RecyclerView.Adapter<BrowseHistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val moviePoster: ImageView = itemView.findViewById(R.id.historyPoster)
        private val movieTitle: TextView = itemView.findViewById(R.id.historyTitle)
        private val movieYear: TextView = itemView.findViewById(R.id.historyYear)
        private val browseTime: TextView = itemView.findViewById(R.id.historyTime)
        private val browseCount: TextView = itemView.findViewById(R.id.historyCount)

        fun bind(history: BrowseHistory) {
            movieTitle.text = history.title ?: "未知标题"
            movieYear.text = history.year ?: "未知年份"

            // 格式化时间显示（从时间戳转换）
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val date = Date(history.browseTime)
            browseTime.text = "浏览时间: ${dateFormat.format(date)}"

            browseCount.text = "浏览次数: ${history.browseCount}"

            moviePoster.load(history.poster) {
                crossfade(true)
                placeholder(R.drawable.ic_baseline_image_24)
                error(R.drawable.ic_baseline_broken_image_24)
            }

            itemView.setOnClickListener {
                onItemClick(history)
            }

            itemView.setOnLongClickListener {
                onItemLongClick(history)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_browse_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        if (position < historyList.size) {
            holder.bind(historyList[position])
        }
    }

    override fun getItemCount(): Int = historyList.size

    fun updateHistory(newHistory: List<BrowseHistory>) {
        historyList = newHistory
        notifyDataSetChanged()
    }
}