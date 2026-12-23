package com.muhitcine.engine.model

enum class MediaKind { MOVIE, SERIES, ANIME, LIVE, UNKNOWN }

data class MediaItem(
    val id: String,
    val title: String,
    val url: String,
    val kind: MediaKind = MediaKind.UNKNOWN,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val overview: String? = null,
    val year: Int? = null,
    val rating: String? = null,
    val providerId: String,
    val tags: List<String> = emptyList()
)

data class EpisodeItem(
    val id: String,
    val title: String,
    val url: String,
    val season: Int? = null,
    val episode: Int? = null,
    val posterUrl: String? = null,
    val description: String? = null
)

data class StreamSource(
    val url: String,
    val quality: String? = null,
    val mimeType: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val referer: String? = null
)

data class SubtitleSource(
    val url: String,
    val language: String,
    val label: String = language,
    val mimeType: String? = null,
    val headers: Map<String, String> = emptyMap()
)

data class PlaybackInfo(
    val sources: List<StreamSource>,
    val subtitles: List<SubtitleSource> = emptyList(),
    val introStartMs: Long? = null,
    val introEndMs: Long? = null,
    val nextEpisode: EpisodeItem? = null
)
