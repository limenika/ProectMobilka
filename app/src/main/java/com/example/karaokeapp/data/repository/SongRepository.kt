package com.example.karaokeapp.data.repository

import com.example.karaokeapp.data.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import android.content.Context
import android.content.SharedPreferences

class SongRepository private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("karaoke_favorites", Context.MODE_PRIVATE)

    private val songs = mutableListOf(

        Song(1, "В лесу родилась ёлочка", "Народная", "Поп", 48,
            listOf(
                "В лесу родилась ёлочка,",
                "В лесу она росла.",
                "Зимой и летом стройная,",
                "Зелёная была.",
                "Метель ей пела песенку:",
                "«Спи, ёлочка, бай-бай!»",
                "Мороз снежком укутывал:",
                "«Смотри, не замерзай!»",
                "Трусишка зайка серенький",
                "Под ёлочкой скакал.",
                "Порою волк, сердитый волк,",
                "Рысцою пробегал."
            ), introDelayMs = 7000L,
            lineIntervalMs = 3500L),

        Song(2, "Катюша", "М. Блантер", "Поп", 73,
            listOf(
                "Расцветали яблони и груши,",
                "Поплыли туманы над рекой.",
                "Выходила на берег Катюша,",
                "На высокий берег на крутой.",
                "Выходила на берег Катюша,",
                "На высокий берег на крутой.",
                "Выходила, песню заводила",
                "Про степного сизого орла,",
                "Про того, которого любила,",
                "Про того, чьи письма берегла.",
                "Про того, которого любила,",
                "Про того, чьи письма берегла.",
                "Ой ты, песня, песенка девичья,",
                "Ты лети за ясным солнцем вслед.",
                "И бойцу на дальнем пограничье",
                "От Катюши передай привет.",
                "И бойцу на дальнем пограничье",
                "От Катюши передай привет."
            ), introDelayMs = 500L,
            lineIntervalMs = 4100L),

        Song(3, "Группа крови", "КИНО", "Рок", 72,
            listOf(
                "Тёплое место, но улицы ждут",
                "Отпечатков наших ног",
                "Звёздная пыль на сапогах",
                "Мягкое кресло, клетчатый плед",
                "Не нажатый вовремя курок",
                "Солнечный день в ослепительных снах",
                "Группа крови на рукаве",
                "Мой порядковый номер на рукаве",
                "Пожелай мне удачи в бою",
                "Пожелай мне",
                "Не остаться в этой траве",
                "Не остаться в этой траве",
                "Пожелай мне удачи",
                "Пожелай мне удачи."
            ),
            introDelayMs = 6000L,
            lineIntervalMs = 0L,
            lineIntervalsMs = listOf(
                4700L,
                4000L,
                5000L,
                6800L,
                3300L,
                6800L,
                4300L,
                4700L,
                4200L,
                4000L,
                4000L,
                4500L,
                4500L,
                4000L
            )),

        Song(4, "Счастье", "Нервы", "Рок", 26,
            listOf(
                "Счастье моё — быть с тобой вдвоём",
                "Счастье моё — возвращаться домой",
                "Когда вокруг бесконечный бой",
                "В моём сердце мир",
                "В моём сердце покой."
            ), introDelayMs = 2300L,
            lineIntervalMs = 5500L),

        Song(5, "Fly Me to the Moon", "Frank Sinatra", "Джаз", 48,
            listOf(
                "Fly me to the moon,",
                "Let me play among the stars,",
                "Let me see what spring is like",
                "On Jupiter and Mars.",
                "In other words, hold my hand,",
                "In other words, baby, kiss me.",
                "Fill my heart with song",
                "And let me sing forever more,",
                "You are all I long for,",
                "All I worship and adore.",
                "In other words, please be true,",
                "In other words, I love you."
            ), introDelayMs = 0L,
            lineIntervalMs = 4000L),

        Song(6, "What a Wonderful World", "Louis Armstrong", "Джаз", 50,
            listOf(
                "I see trees of green,",
                "Red roses too,",
                "I see them bloom",
                "For me and you.",
                "And I think to myself",
                "What a wonderful world.",
                "I see skies of blue",
                "And clouds of white,",
                "The bright blessed day,",
                "The dark sacred night,",
                "And I think to myself",
                "What a wonderful world."
            ), introDelayMs = 5000L,
            lineIntervalMs = 3600L),

        Song(7, "Für Elise", "Beethoven", "Классика", 119,
            listOf(
                "Инструментальная композиция",
                "«К Элизе», Людвиг ван Бетховен",
                "Наслаждайтесь музыкой без слов",
                "Тема A — лирическая мелодия"
            ), introDelayMs = 0L,
            lineIntervalMs = 8000L),
    )

    private val favoriteIds: MutableSet<Long> =
        prefs.getStringSet("favorites", emptySet())?.map { it.toLong() }?.toMutableSet()
            ?: mutableSetOf()

    private val _favorites = MutableStateFlow<List<Song>>(emptyList())
    val favorites: StateFlow<List<Song>> = _favorites.asStateFlow()

    init {
        _favorites.value = songs.filter { it.id in favoriteIds }
    }

    fun getAllSongs(): List<Song> = songs.toList()

    fun getSongById(id: Long): Song? = songs.find { it.id == id }

    fun toggleFavorite(songId: Long) {
        if (favoriteIds.contains(songId)) {
            favoriteIds.remove(songId)
        } else {
            favoriteIds.add(songId)
        }
        saveFavorites()
        _favorites.value = songs.filter { it.id in favoriteIds }
    }

    private fun saveFavorites() {
        prefs.edit().putStringSet("favorites", favoriteIds.map { it.toString() }.toSet()).apply()
    }

    fun isFavorite(songId: Long): Boolean = favoriteIds.contains(songId)

    fun getFavorites(): List<Song> = songs.filter { it.id in favoriteIds }

    companion object {
        @Volatile
        private var instance: SongRepository? = null

        fun getInstance(context: Context): SongRepository =
            instance ?: synchronized(this) {
                instance ?: SongRepository(context.applicationContext).also { instance = it }
            }
    }
}