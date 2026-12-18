package com.example.karaokeapp.ui.main

import androidx.lifecycle.ViewModel
import com.example.karaokeapp.data.model.Song
import com.example.karaokeapp.data.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(private val repository: SongRepository) : ViewModel() {

    private val _filteredSongs = MutableStateFlow<List<Song>>(emptyList())
    val filteredSongs: StateFlow<List<Song>> = _filteredSongs.asStateFlow()

    private val _selectedGenre = MutableStateFlow("Все песни")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        applyFilters()
    }

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
        applyFilters()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    private fun applyFilters() {
        var result = repository.getAllSongs()

        if (_selectedGenre.value != "Все песни") {
            result = result.filter { it.genre == _selectedGenre.value }
        }

        if (_searchQuery.value.isNotBlank()) {
            result = result.filter {
                it.title.contains(_searchQuery.value, ignoreCase = true) ||
                        it.artist.contains(_searchQuery.value, ignoreCase = true)
            }
        }

        _filteredSongs.value = result
    }
}