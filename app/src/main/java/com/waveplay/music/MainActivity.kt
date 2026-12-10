package com.waveplay.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.waveplay.music.ui.WavePlayApp
import com.waveplay.music.ui.theme.WavePlayTheme
import com.waveplay.music.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val musicViewModel: MusicViewModel = viewModel()
            val state by musicViewModel.uiState.collectAsState()
            WavePlayTheme(themeId = state.themeId) {
                WavePlayApp(viewModel = musicViewModel)
            }
        }
    }
}
