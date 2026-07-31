package com.example.mymusicplaylist.backend

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
    val audioUrl: String
)
