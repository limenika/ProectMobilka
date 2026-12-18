package com.example.karaokeapp.data.model

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val genre: String,
    val duration: Int,
    val lyrics: List<String>,
    val introDelayMs: Long = 0L,
    val lineIntervalMs: Long = 0L,
    val lineIntervalsMs: List<Long> = emptyList()
)