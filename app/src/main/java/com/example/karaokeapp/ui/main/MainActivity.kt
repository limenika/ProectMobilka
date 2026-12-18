package com.example.karaokeapp.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karaokeapp.R
import com.example.karaokeapp.data.model.Song
import com.example.karaokeapp.data.repository.SongRepository
import com.example.karaokeapp.databinding.ActivityMainBinding
import com.example.karaokeapp.ui.author.AuthorActivity
import com.example.karaokeapp.ui.favorites.FavoritesActivity
import com.example.karaokeapp.ui.player.PlayerActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: MainViewModel
    private lateinit var songAdapter: SongAdapter
    private lateinit var repository: SongRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = SongRepository.getInstance(this)

        viewModel = MainViewModel(repository)
        binding.tvStudentInfo.text = getString(R.string.student_info)

        setupSearch()
        setupGenreChips()
        setupRecyclerView()
        setupButtons()
        observeData()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupGenreChips() {
        binding.chipAll.setOnClickListener { viewModel.selectGenre("Все песни") }
        binding.chipPop.setOnClickListener { viewModel.selectGenre("Поп") }
        binding.chipRock.setOnClickListener { viewModel.selectGenre("Рок") }
        binding.chipJazz.setOnClickListener { viewModel.selectGenre("Джаз") }
        binding.chipClassical.setOnClickListener { viewModel.selectGenre("Классика") }
    }

    private fun setupRecyclerView() {
        songAdapter = SongAdapter(
            onSongClick = { openPlayerActivity(it) },
            onFavoriteClick = { toggleFavorite(it) }
        )
        binding.recyclerViewSongs.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSongs.adapter = songAdapter
    }

    private fun setupButtons() {
        binding.btnInfo.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        binding.btnFavorites.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
    }

    private fun observeData() {
        lifecycleScope.launch { viewModel.filteredSongs.collect { songAdapter.submitList(it) } }
        lifecycleScope.launch { viewModel.selectedGenre.collect { updateChips(it) } }
    }

    private fun updateChips(genre: String) {
        binding.chipAll.isChecked = genre == "Все песни"
        binding.chipPop.isChecked = genre == "Поп"
        binding.chipRock.isChecked = genre == "Рок"
        binding.chipJazz.isChecked = genre == "Джаз"
        binding.chipClassical.isChecked = genre == "Классика"
    }

    private fun openPlayerActivity(song: Song) {
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("SONG_ID", song.id)
            putExtra("SONG_TITLE", song.title)
            putExtra("SONG_ARTIST", song.artist)
        })
    }

    private fun toggleFavorite(song: Song) {
        repository.toggleFavorite(song.id)
        val msg = if (repository.isFavorite(song.id)) "Добавлено в избранное" else "Удалено из избранного"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateSearchQuery(binding.etSearch.text.toString())
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}