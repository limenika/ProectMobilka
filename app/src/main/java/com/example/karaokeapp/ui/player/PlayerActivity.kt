package com.example.karaokeapp.ui.player

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.karaokeapp.R
import com.example.karaokeapp.data.repository.SongRepository
import com.example.karaokeapp.databinding.ActivityPlayerBinding

class PlayerActivity : AppCompatActivity() {

    private var _binding: ActivityPlayerBinding? = null
    private val binding get() = _binding!!

    private var isPlaying = false
    private var currentLineIndex = 0
    private var songId: Long = 0
    private var lineIntervalMs: Long = 3000L
    private var lineIntervals: List<Long> = emptyList()
    private var introDelayMs: Long = 0L
    private var isIntroPlaying = false
    private val SPEED_FACTOR = 0.3f
    private val MAX_LINE_INTERVAL_MS = 3000L
    private val MIN_LINE_INTERVAL_MS = 1500L

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var repository: SongRepository
    private var mediaPlayer: MediaPlayer? = null
    private val songAudioMap = mapOf(
        1L to R.raw.song_yolka,
        2L to R.raw.song_katyusha,
        3L to R.raw.song_kino,
        4L to R.raw.song_nervi,
        5L to R.raw.song_flyme,
        6L to R.raw.song_wonderful,
        7L to R.raw.song_furelise
    )

    private val karaokeRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying) return
            if (currentLineIndex >= binding.layoutLyrics.childCount) {
                finishLyrics()
                return
            }
            applyHighlight()
            currentLineIndex++

            val nextInterval = getIntervalForLine(currentLineIndex)
            handler.postDelayed(this, nextInterval)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = SongRepository.getInstance(this)

        songId = intent.getLongExtra("SONG_ID", 0)
        val song = repository.getSongById(songId)

        binding.tvPlayerTitle.text = song?.title ?: ""
        binding.tvArtistName.text = song?.artist ?: ""
        song?.let { displayLyrics(it.lyrics) }

        if (song != null && song.lyrics.isNotEmpty()) {
            lineIntervals = song.lineIntervalsMs
            lineIntervalMs = if (song.lineIntervalMs > 0) {
                song.lineIntervalMs
            } else {
                val baseInterval = (song.duration * 1000L) / song.lyrics.size
                (baseInterval * SPEED_FACTOR).toLong()
                    .coerceAtMost(MAX_LINE_INTERVAL_MS)
                    .coerceAtLeast(MIN_LINE_INTERVAL_MS)
            }
            introDelayMs = song.introDelayMs
        }

        setupButtons()
        updateFavoriteIcon()
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { stopEverything(); finish() }
        binding.btnPlayPause.setOnClickListener { togglePlayPause() }
        binding.btnFavoritePlayer.setOnClickListener {
            repository.toggleFavorite(songId)
            updateFavoriteIcon()
        }
    }

    private fun displayLyrics(lines: List<String>) {
        binding.layoutLyrics.removeAllViews()
        lines.forEach { line ->
            val tv = TextView(this).apply {
                text = line
                textSize = 18f
                setPadding(16, 24, 16, 24)
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(this@PlayerActivity, R.color.karaoke_normal))
            }
            binding.layoutLyrics.addView(tv)
        }
    }

    private fun applyHighlight() {
        for (i in 0 until binding.layoutLyrics.childCount) {
            val tv = binding.layoutLyrics.getChildAt(i) as TextView
            when {
                i < currentLineIndex -> {
                    tv.setTextColor(ContextCompat.getColor(this, R.color.karaoke_normal))
                    tv.textSize = 18f
                }
                i == currentLineIndex -> {
                    tv.setTextColor(ContextCompat.getColor(this, R.color.karaoke_highlight))
                    tv.textSize = 22f
                    scrollToCurrentLine(tv)
                }
                else -> {
                    tv.setTextColor(ContextCompat.getColor(this, R.color.karaoke_normal))
                    tv.textSize = 18f
                }
            }
        }
    }

    private fun finishLyrics() {
        for (i in 0 until binding.layoutLyrics.childCount) {
            val tv = binding.layoutLyrics.getChildAt(i) as TextView
            tv.setTextColor(ContextCompat.getColor(this, R.color.karaoke_normal))
            tv.textSize = 18f
        }
    }

    private fun scrollToCurrentLine(currentTextView: TextView) {
        val scrollView = binding.scrollViewLyrics
        val yOffset = currentTextView.top - (scrollView.height / 2) + (currentTextView.height / 2)
        scrollView.smoothScrollTo(0, yOffset.coerceAtLeast(0))
    }

    private fun getIntervalForLine(lineIndex: Int): Long {
        return if (lineIntervals.isNotEmpty() && lineIndex < lineIntervals.size) {
            lineIntervals[lineIndex]
        } else {
            lineIntervalMs
        }
    }

    private fun initMediaPlayer(): Boolean {
        val resId = songAudioMap[songId] ?: return false
        releaseMediaPlayer()
        mediaPlayer = MediaPlayer.create(this, resId)
        if (mediaPlayer == null) return false
        mediaPlayer?.setOnCompletionListener {
            isPlaying = false
            handler.removeCallbacks(karaokeRunnable)
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
        }
        return true
    }

    private fun togglePlayPause() {
        if (mediaPlayer == null) {
            if (!initMediaPlayer()) {
                // Fallback: подсветка без звука, если mp3 нет
                isPlaying = !isPlaying
                if (isPlaying) {
                    binding.btnPlayPause.setImageResource(R.drawable.ic_pause)
                    handler.post(karaokeRunnable)
                } else {
                    binding.btnPlayPause.setImageResource(R.drawable.ic_play)
                    handler.removeCallbacks(karaokeRunnable)
                }
                return
            }
        }

        isPlaying = !isPlaying
        if (isPlaying) {
            if (currentLineIndex >= binding.layoutLyrics.childCount) {
                currentLineIndex = 0
            }
            mediaPlayer?.start()
            binding.btnPlayPause.setImageResource(R.drawable.ic_pause)

            if (introDelayMs > 0 && currentLineIndex == 0) {
                isIntroPlaying = true
                handler.postDelayed({
                    isIntroPlaying = false
                    handler.post(karaokeRunnable)
                }, introDelayMs)
            } else {
                handler.post(karaokeRunnable)
            }
        } else {
            mediaPlayer?.pause()
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
            handler.removeCallbacks(karaokeRunnable)
            isIntroPlaying = false
        }
    }

    private fun stopEverything() {
        isPlaying = false
        handler.removeCallbacks(karaokeRunnable)
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    private fun updateFavoriteIcon() {
        val icon = if (repository.isFavorite(songId))
            R.drawable.ic_favorite else R.drawable.ic_favorite_border
        binding.btnFavoritePlayer.setImageResource(icon)
    }

    override fun onPause() {
        super.onPause()
        if (isPlaying) {
            mediaPlayer?.pause()
            handler.removeCallbacks(karaokeRunnable)
            isPlaying = false
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopEverything()
        _binding = null
    }
}