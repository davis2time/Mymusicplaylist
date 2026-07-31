package com.example.mymusicplaylist.backend

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri

class AudioPlayerManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun playSong(audioUrl: String) {
        mediaPlayer?.stop()
        mediaPlayer?.release()

        mediaPlayer = MediaPlayer.create(context, Uri.parse(audioUrl)).apply {
            start()
        }
    }

    fun pauseSong() {
        if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
    }

    fun resumeSong() {
        if (mediaPlayer != null && !mediaPlayer!!.isPlaying) mediaPlayer?.start()
    }

    fun stopSong() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}