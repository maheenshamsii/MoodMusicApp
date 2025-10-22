package com.example.moodmusicapp

import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moodmusicapp.ui.theme.MoodMusicAppTheme
import java.util.Locale

class PlayerActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra("title") ?: "Unknown Title"
        val artist = intent.getStringExtra("artist") ?: "Unknown Artist"
        val previewUrl = intent.getStringExtra("previewUrl") ?: ""

        setContent {
            MoodMusicAppTheme {
                var isPlaying by remember { mutableStateOf(false) }
                var currentPosition by remember { mutableIntStateOf(0) }
                var totalDuration by remember { mutableIntStateOf(0) }

                // Update progress every second while playing
                LaunchedEffect(isPlaying) {
                    while (isPlaying) {
                        currentPosition = mediaPlayer?.currentPosition ?: 0
                        totalDuration = mediaPlayer?.duration ?: 0
                        kotlinx.coroutines.delay(1000)
                    }
                }

                LaunchedEffect(previewUrl) {
                    if (previewUrl.isNotEmpty()) {
                        try {
                            mediaPlayer = MediaPlayer().apply {
                                setDataSource(previewUrl)
                                prepareAsync()
                                setOnPreparedListener { player ->
                                    player.start()
                                    isPlaying = true
                                    totalDuration = player.duration
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(this@PlayerActivity, "Error playing track", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@PlayerActivity, "No preview available", Toast.LENGTH_SHORT).show()
                    }
                }

                PlayerScreen(
                    title = title,
                    artist = artist,
                    isPlaying = isPlaying,
                    currentPosition = currentPosition,
                    totalDuration = totalDuration,
                    onPlayPauseToggle = {
                        isPlaying = if (isPlaying) {
                            mediaPlayer?.pause()
                            false
                        } else {
                            mediaPlayer?.start()
                            true
                        }
                    },
                    onSeekTo = { newPos ->
                        mediaPlayer?.seekTo(newPos)
                        currentPosition = newPos
                    }
                )
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

@Composable
fun PlayerScreen(
    title: String,
    artist: String,
    isPlaying: Boolean,
    currentPosition: Int,
    totalDuration: Int,
    onPlayPauseToggle: () -> Unit,
    onSeekTo: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2193b0), Color(0xFF6dd5ed)))
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, fontSize = 28.sp, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = artist, fontSize = 20.sp, color = Color.White)
            Spacer(modifier = Modifier.height(24.dp))

            IconButton(onClick = onPlayPauseToggle) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.MoreVert else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Seek Bar and Timing
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Slider(
                    value = if (totalDuration > 0) currentPosition.toFloat() else 0f,
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..(totalDuration.toFloat()),
                    modifier = Modifier.fillMaxWidth(0.9f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatMillis(currentPosition), color = Color.White, fontSize = 12.sp)
                    Text(text = formatMillis(totalDuration), color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}


fun formatMillis(millis: Int): String {
    val minutes = (millis / 1000) / 60
    val seconds = (millis / 1000) % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
