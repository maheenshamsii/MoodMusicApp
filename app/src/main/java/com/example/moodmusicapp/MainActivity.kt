package com.example.moodmusicapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import org.w3c.dom.Text


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("logged_in", false)
        if (!isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContent {
            MoodMusicApp()
        }
    }
}


@Composable
fun MoodMusicApp() {
    val context = LocalContext.current

    // 🧠 Get username from SharedPreferences
    val sharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    val username = remember {
        mutableStateOf(
            sharedPreferences.getString("current_user", "User") ?: "User"
        )
    }


    var selectedMood by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9A48F3),
                        Color(0xFF498EF8)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            // 👤 Username shown at the top
            Text(
                text = "Welcome, ${username.value}!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Select Your Mood",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Yellow
            )

            Spacer(Modifier.height(24.dp))

            // Mood buttons two per row
            val moods = listOf("Happy", "Sad", "Excited", "Neutral")
            Column {
                for (i in moods.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val mood1 = moods[i]
                        val isSelected1 = mood1 == selectedMood
                        Button(
                            onClick = {
                                selectedMood = mood1
                                fetchTracksFromJamendo(mood1) { fetchedTracks ->
                                    tracks = fetchedTracks
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected1) Color.White else Color(0xFF8e99f3),
                                contentColor = if (isSelected1) Color(0xFF2575fc) else Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = mood1, fontWeight = FontWeight.SemiBold)
                        }

                        if (i + 1 < moods.size) {
                            val mood2 = moods[i + 1]
                            val isSelected2 = mood2 == selectedMood
                            Button(
                                onClick = {
                                    selectedMood = mood2
                                    fetchTracksFromJamendo(mood2) { fetchedTracks ->
                                        tracks = fetchedTracks
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected2) Color.White else Color(0xFF8e99f3),
                                    contentColor = if (isSelected2) Color(0xFF2575fc) else Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = mood2, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Track list with weight to fill available space
            if (tracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedMood.isEmpty()) "Please select a mood" else "Loading tracks...",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(tracks) { track ->
                        TrackItem(track = track) {
                            val intent = Intent(context, PlayerActivity::class.java).apply {
                                putExtra("title", track.title)
                                putExtra("artist", track.artist)
                                putExtra("albumArt", track.albumArt)
                                putExtra("previewUrl", track.previewUrl)
                            }
                            context.startActivity(intent)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Logout button fixed at bottom
            Button(
                onClick = {
                    val sharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                    sharedPreferences.edit().remove("remembered_user").putBoolean("logged_in", false).apply()
                    context.startActivity(Intent(context, LoginActivity::class.java))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}



@Composable
fun TrackItem(track: Track, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF7B1FA2))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                track.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                track.artist,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}



fun fetchTracksFromJamendo(mood: String, callback: (List<Track>) -> Unit) {
    val clientId = "24e6152b" // Replace with your actual Jamendo client ID

    val moodTag = when (mood.lowercase()) {
        "happy" -> "happy"
        "sad" -> "sad"
        "excited" -> "energetic"
        "neutral" -> "calm"
        else -> "pop"
    }

    CoroutineScope(Dispatchers.IO).launch {
        try {
            val apiUrl =
                "https://api.jamendo.com/v3.0/tracks/?client_id=$clientId&format=json&limit=10&fuzzytags=$moodTag&audioformat=mp31"
            val response = URL(apiUrl).readText()
            val results = JSONObject(response).getJSONArray("results")

            val tracks = (0 until results.length()).map { i ->
                val item = results.getJSONObject(i)
                Track(
                    title = item.getString("name"),
                    artist = item.getString("artist_name"),
                    albumArt = item.getString("album_image"),
                    previewUrl = item.getString("audio") // Full mp3 stream
                )
            }

            withContext(Dispatchers.Main) {
                callback(tracks)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                callback(emptyList())
            }
        }
    }
}

data class Track(val title: String, val artist: String, val albumArt: String, val previewUrl: String)
