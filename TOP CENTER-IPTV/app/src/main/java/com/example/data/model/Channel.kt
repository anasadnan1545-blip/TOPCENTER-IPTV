package com.example.data.model

data class Channel(
    val id: String,
    val name: String,
    val arabicName: String,
    val category: String,
    val number: Int,
    val currentShow: String,
    val currentShowArabic: String,
    val nextShow: String,
    val nextShowArabic: String,
    val showProgress: Float = 0.45f,
    val resolution: String = "4K UHD",
    val fps: Int = 60,
    val bitrate: String = "14.8 Mbps",
    val audioLanguages: List<String> = listOf("العربية (تعليق 1)", "English (Audio 2)"),
    val streamUrl: String = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
    val streamFormat: String = ".m3u8",
    val sourceEndpoint: String = "http://newline.one:8080",
    val logoText: String,
    val isFavorite: Boolean = false,
    val pingMs: Int = 18
)

data class VodEpisode(
    val episodeNumber: Int,
    val title: String,
    val titleArabic: String,
    val duration: String = "45m",
    val streamUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    val streamFormat: String = ".mp4"
)

data class VodItem(
    val id: String,
    val title: String,
    val titleArabic: String,
    val category: String, // "مستودع الأفلام", "المسلسلات المحدثة"
    val genre: String,
    val year: Int,
    val rating: Double,
    val duration: String,
    val quality: String = "4K HDR",
    val description: String,
    val cast: List<String>,
    val bannerColor: Long = 0xFF1E293B,
    val isTrending: Boolean = false,
    val isTurkishSeries: Boolean = false,
    val streamUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    val streamFormat: String = ".mp4",
    val sourceEndpoint: String = "https://archive.org",
    val sourceProvider: String = "قصة عشق Ashq.on",
    val posterDrawableRes: Int? = null,
    val episodes: List<VodEpisode> = emptyList()
)

data class MatchSchedule(
    val id: String,
    val tournament: String,
    val tournamentArabic: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeTeamArabic: String,
    val awayTeamArabic: String,
    val time: String,
    val date: String,
    val channelName: String,
    val commentator: String,
    val isLive: Boolean = false,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val matchMinute: String? = null
)
