package com.example.karaokeapp.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karaokeapp.data.model.Song
import com.example.karaokeapp.data.repository.SongRepository
import com.example.karaokeapp.databinding.ActivityFavoritesBinding
import com.example.karaokeapp.ui.main.SongAdapter
import com.example.karaokeapp.ui.player.PlayerActivity

class FavoritesActivity : AppCompatActivity() {

    private var _binding: ActivityFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var songAdapter: SongAdapter
    private lateinit var repository: SongRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = SongRepository.getInstance(this)

        songAdapter = SongAdapter(
            onSongClick = { openPlayerActivity(it) },
            onFavoriteClick = { removeFavorite(it) }
        )
        binding.recyclerViewFavorites.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewFavorites.adapter = songAdapter
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        val favorites = repository.getFavorites()
        songAdapter.submitList(favorites)
        if (favorites.isEmpty()) {
            binding.recyclerViewFavorites.visibility = View.GONE
            binding.tvEmptyFavorites.visibility = View.VISIBLE
        } else {
            binding.recyclerViewFavorites.visibility = View.VISIBLE
            binding.tvEmptyFavorites.visibility = View.GONE
        }
    }

    private fun openPlayerActivity(song: Song) {
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("SONG_ID", song.id)
            putExtra("SONG_TITLE", song.title)
            putExtra("SONG_ARTIST", song.artist)
        })
    }

    private fun removeFavorite(song: Song) {
        repository.toggleFavorite(song.id)
        loadFavorites()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}