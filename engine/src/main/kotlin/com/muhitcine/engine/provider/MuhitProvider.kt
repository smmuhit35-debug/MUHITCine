package com.muhitcine.engine.provider

import com.muhitcine.engine.model.EpisodeItem
import com.muhitcine.engine.model.MediaItem
import com.muhitcine.engine.model.PlaybackInfo

interface MuhitProvider {
    val id: String
    val name: String
    val baseUrl: String

    suspend fun search(query: String): List<MediaItem>
    suspend fun getHomeCatalog(): Map<String, List<MediaItem>>
    suspend fun getDetails(item: MediaItem): MediaItem = item
    suspend fun getEpisodes(item: MediaItem): List<EpisodeItem> = emptyList()
    suspend fun getPlayback(item: MediaItem, episode: EpisodeItem? = null): PlaybackInfo
}
