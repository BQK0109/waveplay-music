package com.waveplay.music.viewmodel

import android.app.Application
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.waveplay.music.data.LocalAudioRepository
import com.waveplay.music.data.OnlineTrackRepository
import com.waveplay.music.model.Track
import com.waveplay.music.service.PlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class PlayerUiState(
    val localTracks: List<Track> = emptyList(),
    val onlineTracks: List<Track> = emptyList(),
    val isLoadingLocal: Boolean = false,
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepo = LocalAudioRepository(application)
    private val onlineRepo = OnlineTrackRepository(application)

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val duration = mediaController?.duration?.takeIf { it > 0L } ?: _uiState.value.durationMs
            _uiState.update { it.copy(isBuffering = buffering, durationMs = duration) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncCurrentTrack(mediaItem)
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _uiState.update { it.copy(repeatMode = repeatMode) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "Không phát được bài này: ${error.localizedMessage ?: "Lỗi kết nối hoặc định dạng"}"
                )
            }
        }
    }

    init {
        loadOnlineTracks()
        connectToService()
        startProgressUpdater()
    }

    private fun connectToService() {
        val context = getApplication<Application>()
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    syncFromController(controller)
                } catch (_: Exception) {
                    // Service connection failed
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    private fun syncFromController(controller: MediaController) {
        syncCurrentTrack(controller.currentMediaItem)
        _uiState.update {
            it.copy(
                isPlaying = controller.isPlaying,
                isBuffering = controller.playbackState == Player.STATE_BUFFERING,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = controller.duration.coerceAtLeast(0L),
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = controller.repeatMode
            )
        }
    }

    private fun syncCurrentTrack(mediaItem: MediaItem?) {
        if (mediaItem == null) {
            _uiState.update { it.copy(currentTrack = null) }
            return
        }
        val mediaId = mediaItem.mediaId
        val found = (_uiState.value.localTracks + _uiState.value.onlineTracks)
            .firstOrNull { it.id == mediaId }
            ?: Track(
                id = mediaId,
                title = mediaItem.mediaMetadata.title?.toString() ?: "Đang phát",
                artist = mediaItem.mediaMetadata.artist?.toString() ?: "",
                album = mediaItem.mediaMetadata.albumTitle?.toString() ?: "",
                uri = mediaItem.localConfiguration?.uri?.toString() ?: "",
                artworkUri = mediaItem.mediaMetadata.artworkUri?.toString(),
                isOnline = mediaId.startsWith("online_")
            )

        val duration = mediaController?.duration?.takeIf { it > 0L } ?: found.durationMs
        _uiState.update {
            it.copy(
                currentTrack = found,
                durationMs = duration,
                errorMessage = null
            )
        }
    }

    private fun startProgressUpdater() {
        viewModelScope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.mediaItemCount > 0) {
                        val pos = controller.currentPosition.coerceAtLeast(0L)
                        val dur = controller.duration.takeIf { it > 0L } ?: _uiState.value.durationMs
                        _uiState.update { it.copy(positionMs = pos, durationMs = dur) }
                    }
                }
                delay(500)
            }
        }
    }

    fun refreshLocalTracks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocal = true) }
            val tracks = localRepo.loadLocalTracks()
            _uiState.update { it.copy(localTracks = tracks, isLoadingLocal = false) }
        }
    }

    private fun loadOnlineTracks() {
        val tracks = onlineRepo.loadOnlineTracks()
        _uiState.update { it.copy(onlineTracks = tracks) }
    }

    fun addOnlineTrack(title: String, artist: String, url: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isBlank()) return

        val finalTitle = title.trim().ifBlank {
            trimmedUrl.substringAfterLast('/').substringBefore('?').ifBlank { "Nhạc Online" }
        }
        val finalArtist = artist.trim().ifBlank { "Stream Online" }

        val newTrack = Track(
            id = "online_${UUID.randomUUID()}",
            title = finalTitle,
            artist = finalArtist,
            album = "Online",
            uri = trimmedUrl,
            isOnline = true
        )
        val updated = listOf(newTrack) + _uiState.value.onlineTracks
        onlineRepo.saveOnlineTracks(updated)
        _uiState.update { it.copy(onlineTracks = updated) }
    }

    fun removeOnlineTrack(trackId: String) {
        val updated = _uiState.value.onlineTracks.filterNot { it.id == trackId }
        onlineRepo.saveOnlineTracks(updated)
        _uiState.update { it.copy(onlineTracks = updated) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun playFromList(tracks: List<Track>, startIndex: Int) {
        val controller = mediaController ?: return
        if (tracks.isEmpty() || startIndex !in tracks.indices) return

        val mediaItems = tracks.map { it.toMediaItem() }
        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()

        _uiState.update {
            it.copy(
                currentTrack = tracks[startIndex],
                errorMessage = null
            )
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            controller.play()
        }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _uiState.update { it.copy(positionMs = positionMs) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    override fun onCleared() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
