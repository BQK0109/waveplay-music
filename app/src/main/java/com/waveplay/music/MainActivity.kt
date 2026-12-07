package com.waveplay.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.waveplay.music.ui.WavePlayApp
import com.waveplay.music.ui.theme.WavePlayTheme
import com.waveplay.music.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WavePlayTheme {
                val musicViewModel: MusicViewModel = viewModel()
                WavePlayApp(viewModel = musicViewModel)
            }
        }
    }
}
