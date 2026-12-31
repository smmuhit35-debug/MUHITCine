package com.lagradost.cloudstream3.ui.player

import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.databinding.CineEpisodeRowBinding
import com.lagradost.cloudstream3.ui.result.ResultEpisode
import com.lagradost.cloudstream3.ui.result.VideoWatchState
import com.lagradost.cloudstream3.utils.DataStoreHelper.getViewPos

/** Only visible rows need progress reads. Keys are positions in the original playlist. */
internal class CineEpisodeAdapter(
    private val playing: Int,
    private val seasons: () -> Unit,
    private val onFocusRow: (Int) -> Unit,
    private val pick: (Int) -> Unit
) : RecyclerView.Adapter<CineEpisodeAdapter.Holder>() {
    private var rows = emptyList<IndexedValue<ResultEpisode>>()
    private val progress = mutableMapOf<Int, Int>()
    init { setHasStableIds(true) }
    class Holder(val ui: CineEpisodeRowBinding) : RecyclerView.ViewHolder(ui.root)
    override fun getItemCount() = rows.size
    override fun getItemId(position: Int) = rows[position].index.toLong()

    fun replace(next: List<IndexedValue<ResultEpisode>>) {
        if (rows === next) return
        val oldSize = rows.size
        rows = next
        notifyItemRangeRemoved(0, oldSize)
        notifyItemRangeInserted(0, next.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): Holder {
        val ui = CineEpisodeRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = Holder(ui)
        ui.root.setOnFocusChangeListener { _, focused ->
            val index = holder.bindingAdapterPosition
            if (focused && index >= 0) onFocusRow(index)
        }
        ui.root.setOnClickListener {
            rows.getOrNull(holder.bindingAdapterPosition)?.let { pick(it.index) }
        }
        ui.root.setOnKeyListener { _, code, event ->
            val pos = holder.bindingAdapterPosition
            when {
                code == KeyEvent.KEYCODE_DPAD_LEFT || (code == KeyEvent.KEYCODE_DPAD_UP && pos == 0) -> {
                    if (event.action == KeyEvent.ACTION_DOWN) seasons()
                    true
                }
                code == KeyEvent.KEYCODE_DPAD_RIGHT -> true
                code == KeyEvent.KEYCODE_DPAD_DOWN && pos == rows.lastIndex -> true
                else -> false
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val (index, episode) = rows[position]
        val percent = progress.getOrPut(index) {
            val saved = getViewPos(episode.id)
            val duration = saved?.duration ?: episode.duration
            val seen = saved?.position ?: episode.position
            when {
                episode.videoWatchState == VideoWatchState.Watched -> 100
                duration > 0 -> (100.0 * seen / duration).toInt().coerceIn(0, 100)
                else -> 0
            }
        }
        with(holder.ui) {
            root.isActivated = index == playing
            cineNumber.text = episode.episode.toString().padStart(2, '0')
            cineEpName.text = episode.name?.takeIf { it.isNotBlank() }
                ?: (root.context.getString(R.string.episode) + " " + episode.episode)
            cineEpProgress.isVisible = percent > 0
            cineEpProgress.progress = percent
            cineEpStatus.text = when {
                index == playing -> "▶"
                percent == 100 -> "✓"
                percent > 0 -> "$percent%"
                else -> episode.runTime?.takeIf { it > 0 }?.let { "$it min" } ?: "›"
            }
        }
    }
}
