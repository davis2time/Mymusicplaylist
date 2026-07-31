package com.example.mymusicplaylist.backend

import android.content.Context
import android.provider.MediaStore
import java.util.Locale

object MusicRepository {
    // A sample list of tracks to test playback and playlist functionality (Updated to 5 arguments)
    val sampleSongs = listOf(
        Song(
            id = "1",
            title = "Stay With Me",
            artist = "Sample Artist",
            duration = "3:45",
            audioUrl = "https://soundhelix.com"
        ),
        Song(
            id = "2",
            title = "Midnight Drive",
            artist = "Retro Beats",
            duration = "4:12",
            audioUrl = "https://soundhelix.com"
        )
    )

    // Search function for filtering songs
    fun searchSongs(query: String): List<Song> {
        if (query.isEmpty()) return sampleSongs

        val lowercaseQuery = query.lowercase(Locale.getDefault())
        return sampleSongs.filter { song ->
            song.title.lowercase(Locale.getDefault()).contains(lowercaseQuery) ||
                    song.artist.lowercase(Locale.getDefault()).contains(lowercaseQuery)
        }
    }

    fun fetchLocalAudioFiles(context: Context): List<Song> {
        val localList = mutableListOf<Song>()
        // Define columns to query: ID, Title, Artist, Duration, File Path
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )
        // Query only music files, ordered by title
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        val cursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection, selection, null, "${MediaStore.Audio.Media.TITLE} ASC"
        )

        cursor?.use { c ->
            val idColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (c.moveToNext()) {
                val id = c.getString(idColumn)
                val title = c.getString(titleColumn)
                val artist = c.getString(artistColumn)
                val durationMs = c.getLong(durationColumn)
                val audioUrl = c.getString(dataColumn)

                // Simple duration formatting
                val minutes = (durationMs / 1000) / 60
                val seconds = (durationMs / 1000) % 60
                val duration = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)

                // 🏆 Fixed layout: Removed the extra cover image string argument here to match your model layout
                localList.add(Song(id, title, artist, duration, audioUrl))
            }
        }
        return localList
    }
}
