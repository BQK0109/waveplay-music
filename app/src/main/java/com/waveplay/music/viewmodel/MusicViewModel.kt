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
import com.waveplay.music.data.AudiusRepository
import com.waveplay.music.data.LocalAudioRepository
import com.waveplay.music.data.OnlineTrackRepository
import com.waveplay.music.data.PlaylistRepository
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import com.waveplay.music.service.PlaybackService
import kotlinx.coroutines.Job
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
    val audiusTracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val isLoadingLocal: Boolean = false,
    val isLoadingAudius: Boolean = false,
    val audiusQuery: String = "",
    val audiusError: String? = null,
    val isShowingTrending: Boolean = true,
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepo = LocalAudioRepository(application)
    private val onlineRepo = OnlineTrackRepository(application)
    private val audiusRepo = AudiusRepository()
    private val playlistRepo = PlaylistRepository(application)

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var audiusJob: Job? = null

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
        loadSavedOnlineTracks()
        loadPlaylists()
        loadTrendingAudius()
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
        val state = _uiState.value
        val playlistTracks = state.playlists.flatMap { it.tracks }
        val found = (state.localTracks + state.audiusTracks + state.onlineTracks + playlistTracks)
            .firstOrNull { it.id == mediaId }
            ?: Track(
                id = mediaId,
                title = mediaItem.mediaMetadata.title?.toString() ?: "Đang phát",
                artist = mediaItem.mediaMetadata.artist?.toString() ?: "",
                album = mediaItem.mediaMetadata.albumTitle?.toString() ?: "",
                uri = mediaItem.localConfiguration?.uri?.toString() ?: "",
                artworkUri = mediaItem.mediaMetadata.artworkUri?.toString(),
                isOnline = mediaId.startsWith("online_") || mediaId.startsWith("audius_")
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

    // ===== LOCAL TRACKS =====
    fun refreshLocalTracks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocal = true) }
            val tracks = localRepo.loadLocalTracks()
            _uiState.update { it.copy(localTracks = tracks, isLoadingLocal = false) }
        }
    }

    // ===== AUDIUS ONLINE CATALOG =====
    fun updateAudiusQuery(query: String) {
        _uiState.update { it.copy(audiusQuery = query) }
    }

    fun loadTrendingAudius() {
        audiusJob?.cancel()
        audiusJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingAudius = true,
                    audiusError = null,
                    isShowingTrending = true,
                    audiusQuery = ""
                )
            }
            val result = audiusRepo.getTrendingTracks(limit = 30)
            result.fold(
                onSuccess = { tracks ->
                    _uiState.update {
                        it.copy(
                            audiusTracks = tracks,
                            isLoadingAudius = false,
                            audiusError = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingAudius = false,
                            audiusError = "Không tải được kho nhạc Online: ${err.localizedMessage ?: "Kiểm tra kết nối mạng"}"
                        )
                    }
                }
            )
        }
    }

    fun searchAudius(queryOverride: String? = null) {
        val query = (queryOverride ?: _uiState.value.audiusQuery).trim()
        if (query.isEmpty()) {
            loadTrendingAudius()
            return
        }

        audiusJob?.cancel()
        audiusJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    audiusQuery = query,
                    isLoadingAudius = true,
                    audiusError = null,
                    isShowingTrending = false
                )
            }
            val result = audiusRepo.searchTracks(query = query, limit = 30)
            result.fold(
                onSuccess = { tracks ->
                    _uiState.update {
                        it.copy(
                            audiusTracks = tracks,
                            isLoadingAudius = false,
                            audiusError = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingAudius = false,
                            audiusError = "Lỗi tìm kiếm nhạc Online: ${err.localizedMessage ?: "Kiểm tra kết nối mạng"}"
                        )
                    }
                }
            )
        }
    }

    // ===== CUSTOM ONLINE URLS =====
    private fun loadSavedOnlineTracks() {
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
        _uiState.update { it.copy(onlineTracks = updated, infoMessage = "Đã lưu \"$finalTitle\"") }
    }

    fun removeOnlineTrack(trackId: String) {
        val updated = _uiState.value.onlineTracks.filterNot { it.id == trackId }
        onlineRepo.saveOnlineTracks(updated)
        _uiState.update { it.copy(onlineTracks = updated) }
    }

    // ===== PLAYLISTS =====
    private fun loadPlaylists() {
        val playlists = playlistRepo.loadPlaylists()
        _uiState.update { it.copy(playlists = playlists) }
    }

    fun createPlaylist(name: String): Playlist? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val newPlaylist = Playlist(
            id = "pl_${UUID.randomUUID()}",
            name = trimmed,
            tracks = emptyList()
        )
        val updated = _uiState.value.playlists + newPlaylist
        playlistRepo.savePlaylists(updated)
        _uiState.update {
            it.copy(
                playlists = updated,
                infoMessage = "Đã tạo playlist \"$trimmed\""
            )
        }
        return newPlaylist
    }

    fun renamePlaylist(playlistId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val updated = _uiState.value.playlists.map {
            if (it.id == playlistId) it.copy(name = trimmed) else it
        }
        playlistRepo.savePlaylists(updated)
        _uiState.update {
            it.copy(
                playlists = updated,
                infoMessage = "Đã đổi tên playlist thành \"$trimmed\""
            )
        }
    }

    fun deletePlaylist(playlistId: String) {
        val target = _uiState.value.playlists.firstOrNull { it.id == playlistId }
        val updated = _uiState.value.playlists.filterNot { it.id == playlistId }
        playlistRepo.savePlaylists(updated)
        _uiState.update {
            it.copy(
                playlists = updated,
                infoMessage = target?.let { pl -> "Đã xóa playlist \"${pl.name}\"" }
            )
        }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        var playlistName = ""
        var alreadyExists = false
        val updated = _uiState.value.playlists.map { pl ->
            if (pl.id == playlistId) {
                playlistName = pl.name
                if (pl.tracks.any { it.id == track.id }) {
                    alreadyExists = true
                    pl
                } else {
                    pl.copy(tracks = pl.tracks + track)
                }
            } else {
                pl
            }
        }
        if (!alreadyExists) {
            playlistRepo.savePlaylists(updated)
        }
        _uiState.update {
            it.copy(
                playlists = updated,
                infoMessage = if (alreadyExists) {
                    "Bài hát đã có trong \"$playlistName\""
                } else {
                    "Đã thêm vào playlist \"$playlistName\""
                }
            )
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        val updated = _uiState.value.playlists.map { pl ->
            if (pl.id == playlistId) {
                pl.copy(tracks = pl.tracks.filterNot { it.id == trackId })
            } else {
                pl
            }
        }
        playlistRepo.savePlaylists(updated)
        _uiState.update {
            it.copy(
                playlists = updated,
                infoMessage = "Đã xóa bài khỏi playlist"
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    // ===== PLAYBACK CONTROLS =====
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
        } else if (controller.mediaItemCount > 1) {
            controller.seekTo(0, 0L)
            controller.play()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else if (controller.mediaItemCount > 1) {
            controller.seekTo(controller.mediaItemCount - 1, 0L)
            controller.play()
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
        val next = !controller.shuffleModeEnabled
        controller.shuffleModeEnabled = next
        _uiState.update {
            it.copy(
                shuffleEnabled = next,
                infoMessage = if (next) "Đã bật trộn bài" else "Đã tắt trộn bài"
            )
        }
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val nextMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        controller.repeatMode = nextMode
        val label = when (nextMode) {
            Player.REPEAT_MODE_ALL -> "Lặp lại toàn bộ danh sách"
            Player.REPEAT_MODE_ONE -> "Lặp lại 1 bài hiện tại"
            else -> "Đã tắt lặp lại"
        }
        _uiState.update { it.copy(repeatMode = nextMode, infoMessage = label) }
    }

    override fun onCleared() {
        audiusJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
