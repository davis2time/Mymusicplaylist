package com.example.mymusicplaylist.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplaylist.backend.AudioPlayerManager
import com.example.mymusicplaylist.backend.LocalDatabase
import com.example.mymusicplaylist.backend.MusicRepository
import com.example.mymusicplaylist.backend.UserSession

@Composable
fun MainAppNavigation(db: LocalDatabase, audioPlayer: AudioPlayerManager) {
    var currentScreen by remember { mutableStateOf("login") }
    var searchQuery by remember { mutableStateOf("") }
    var playlistNameInput by remember { mutableStateOf("") }

    val activeUser = UserSession.activeUsername ?: ""
    var playlists by remember { mutableStateOf(db.getPlaylistsForUser(activeUser)) }
    val filteredSongs = remember(searchQuery) { MusicRepository.sampleSongs.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.artist.contains(searchQuery, ignoreCase = true)
    }}

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        if (currentScreen == "login") {
            LoginScreen(db) { currentScreen = "main"; playlists = db.getPlaylistsForUser(UserSession.activeUsername ?: "") }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Welcome, $activeUser 👋", color = Color.White, fontSize = 20.sp)
                    Button(onClick = { UserSession.logout(); currentScreen = "login" }, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) {
                        Text("Logout")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery, onValueChange = { searchQuery = it },
                    label = { Text("Search Songs or Artists...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Tracks", color = Color.Green, fontSize = 18.sp)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredSongs) { song ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { audioPlayer.playSong(song.audioUrl) }.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(song.title, color = Color.White, fontSize = 16.sp)
                                Text(song.artist, color = Color.Gray, fontSize = 14.sp)
                            }
                            Text(song.duration, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("My Playlists", color = Color.Green, fontSize = 18.sp)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = playlistNameInput, onValueChange = { playlistNameInput = it },
                        label = { Text("New Playlist Name") }, modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        if (playlistNameInput.isNotBlank()) {
                            db.createPlaylist(activeUser, playlistNameInput.trim())
                            playlists = db.getPlaylistsForUser(activeUser)
                            playlistNameInput = ""
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Green)) { Text("+", color = Color.Black) }
                }

                LazyColumn(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                    items(playlists) { playlist ->
                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(playlist, color = Color.White, fontSize = 16.sp)
                            IconButton(onClick = {
                                db.deletePlaylist(activeUser, playlist)
                                playlists = db.getPlaylistsForUser(activeUser)
                            }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red) }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(60.dp)) // Space for bottom controls
            }

            // Persistent Player Widget Control Bar
            Card(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { audioPlayer.pauseSong() }) { Text("Pause") }
                    Button(onClick = { audioPlayer.resumeSong() }) { Text("Resume") }
                    Button(onClick = { audioPlayer.stopSong() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Stop") }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(db: LocalDatabase, onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🎵 BeatStream App 🎵", color = Color.White, fontSize = 28.sp)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = {
            if (db.loginUser(username.trim(), password.trim())) {
                UserSession.activeUsername = username.trim()
                onLoginSuccess()
            } else { errorMessage = "Invalid username or password credentials." }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Green)) { Text("Login", color = Color.Black) }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = {
            if (username.isNotBlank() && password.isNotBlank()) {
                if (db.registerUser(username.trim(), password.trim())) { errorMessage = "Registration successful! Click Login." }
                else { errorMessage = "Username already exists." }
            } else { errorMessage = "Fields cannot be blank." }
        }) { Text("Don't have an account? Register Here", color = Color.Gray) }
    }
}
