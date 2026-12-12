package com.waveplay.music.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.waveplay.music.BuildConfig
import com.waveplay.music.data.AppUpdateInfo
import com.waveplay.music.data.AudiusRepository
import com.waveplay.music.data.CloudLinkHelper
import com.waveplay.music.data.ItunesRepository
import com.waveplay.music.data.LocalAudioRepository
import com.waveplay.music.data.LyricsRepository
import com.waveplay.music.data.OnlineTrackRepository
import com.waveplay.music.data.PlaylistRepository
import com.waveplay.music.data.PodcastRepository
import com.waveplay.music.data.PodcastShow
import com.waveplay.music.data.RadioRepository
import com.waveplay.music.data.SearchSuggestion
import com.waveplay.music.data.UpdateRepository
import com.waveplay.music.data.UserPreferencesRepository
import com.waveplay.music.model.LyricsResult
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import com.waveplay.music.service.AudioEffectsManager
import com.waveplay.music.service.EqState
import com.waveplay.music.service.PlaybackService
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class PlayerUiState(
    val userName: String = "",
    val avatarPath: String = "",
    val language: String = "vi",
    val themeId: String = "midnight",
    val edgeLightEnabled: Boolean = true,
    val edgeLightSpeed: Float = 1.0f,
    val edgeLightThickness: Float = 3.5f,
    val savedDriveFolderUrl: String = "",
    val localTracks: List<Track> = emptyList(),
    val onlineTracks: List<Track> = emptyList(),
    val audiusTracks: List<Track> = emptyList(),
    val radioTracks: List<Track> = emptyList(),
    val radioCategory: String = "vn",
    val isLoadingRadio: Boolean = false,
    val podcastShows: List<PodcastShow> = emptyList(),
    val selectedPodcast: PodcastShow? = null,
    val podcastEpisodes: List<Track> = emptyList(),
    val podcastQuery: String = "",
    val isLoadingPodcasts: Boolean = false,
    val queueTracks: List<Track> = emptyList(),
    val sleepTimerRemainingSec: Int? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val isCheckingUpdate: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val updateDownloadProgress: Int = 0,
    val playlists: List<Playlist> = emptyList(),
    val searchSuggestions: List<SearchSuggestion> = emptyList(),
    val isLoadingSuggestions: Boolean = false,
    val isLoadingLocal: Boolean = false,
    val isLoadingAudius: Boolean = false,
    val isImportingCloud: Boolean = false,
    val onlyFullOnline: Boolean = false,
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
    val appVolume: Float = 1.0f,
    val playbackSpeed: Float = 1.0f,
    val searchQuery: String = "",
    val lyricsResult: LyricsResult = LyricsResult(),
    val isLoadingLyrics: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val localRepo = LocalAudioRepository(application)
    private val onlineRepo = OnlineTrackRepository(application)
    private val audiusRepo = AudiusRepository()
    private val itunesRepo = ItunesRepository()
    private val radioRepo = RadioRepository()
    private val podcastRepo = PodcastRepository()
    private val lyricsRepo = LyricsRepository()
    private val playlistRepo = PlaylistRepository(application)
    private val userPrefsRepo = UserPreferencesRepository(application)
    private val updateRepo = UpdateRepository()

    val eqState: StateFlow<EqState> = AudioEffectsManager.state

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var onlineSearchJob: Job? = null
    private var radioJob: Job? = null
    private var podcastJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var suggestionJob: Job? = null
    private var lyricsJob: Job? = null
    private var lastLyricsTrackId: String? = null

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
        loadUserPrefs()
        loadSavedOnlineTracks()
        loadPlaylists()
        loadTrendingAudius()
        connectToService()
        startProgressUpdater()
        val savedFolder = _uiState.value.savedDriveFolderUrl
        if (savedFolder.isNotBlank()) {
            syncGoogleDriveFolder(savedFolder, silent = true)
        }
        enrichMissingDriveArtwork()
        checkForUpdates(silent = true)
    }

    private fun enrichMissingDriveArtwork() {
        viewModelScope.launch {
            val missing = _uiState.value.onlineTracks.filter { it.artworkUri.isNullOrBlank() }
            if (missing.isEmpty()) return@launch

            var changed = false
            val artworkMap = mutableMapOf<String, String>()
            for (track in missing.take(30)) {
                val art = itunesRepo.findArtworkUrl(track.title, track.artist)
                if (!art.isNullOrBlank()) {
                    artworkMap[track.id] = art
                    changed = true
                }
                delay(120)
            }

            if (changed) {
                val updatedOnline = _uiState.value.onlineTracks.map { t ->
                    artworkMap[t.id]?.let { t.copy(artworkUri = it) } ?: t
                }
                onlineRepo.saveOnlineTracks(updatedOnline)

                val updatedPlaylists = _uiState.value.playlists.map { pl ->
                    pl.copy(tracks = pl.tracks.map { t ->
                        artworkMap[t.id]?.let { t.copy(artworkUri = it) } ?: t
                    })
                }
                playlistRepo.savePlaylists(updatedPlaylists)

                _uiState.update { state ->
                    val curUpdated = state.currentTrack?.let { cur ->
                        artworkMap[cur.id]?.let { cur.copy(artworkUri = it) } ?: cur
                    }
                    state.copy(
                        onlineTracks = updatedOnline,
                        playlists = updatedPlaylists,
                        currentTrack = curUpdated
                    )
                }
            }
        }
    }

    // ===== AUTO UPDATE (GITHUB RELEASES) =====
    fun checkForUpdates(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(isCheckingUpdate = true) }
            val result = updateRepo.checkForUpdate(BuildConfig.VERSION_NAME)
            result.fold(
                onSuccess = { updateInfo ->
                    if (updateInfo != null) {
                        _uiState.update {
                            it.copy(
                                availableUpdate = updateInfo,
                                isCheckingUpdate = false
                            )
                        }
                    } else {
                        val msg = if (silent) {
                            null
                        } else if (_uiState.value.language == "en") {
                            "Moon Tune v${BuildConfig.VERSION_NAME} is up to date!"
                        } else {
                            "Bạn đang dùng phiên bản Moon Tune v${BuildConfig.VERSION_NAME} mới nhất!"
                        }
                        _uiState.update {
                            it.copy(
                                isCheckingUpdate = false,
                                infoMessage = msg ?: it.infoMessage
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            errorMessage = if (silent) it.errorMessage else (err.localizedMessage ?: "Không kiểm tra được bản cập nhật")
                        )
                    }
                }
            )
        }
    }

    fun dismissUpdateDialog() {
        if (!_uiState.value.isDownloadingUpdate) {
            _uiState.update { it.copy(availableUpdate = null) }
        }
    }

    fun downloadAndInstallUpdate() {
        val update = _uiState.value.availableUpdate ?: return
        if (_uiState.value.isDownloadingUpdate) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingUpdate = true, updateDownloadProgress = 0) }
            val context = getApplication<Application>()
            val result = updateRepo.downloadApk(context, update.apkDownloadUrl) { pct ->
                _uiState.update { it.copy(updateDownloadProgress = pct) }
            }
            result.fold(
                onSuccess = { apkFile ->
                    _uiState.update { it.copy(isDownloadingUpdate = false) }
                    runCatching {
                        updateRepo.launchApkInstaller(context, apkFile)
                    }.onFailure { err ->
                        _uiState.update {
                            it.copy(errorMessage = "Không mở được trình cài đặt: ${err.localizedMessage}")
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isDownloadingUpdate = false,
                            errorMessage = err.localizedMessage ?: "Lỗi tải bản cập nhật"
                        )
                    }
                }
            )
        }
    }

    private fun loadUserPrefs() {
        _uiState.update {
            it.copy(
                userName = userPrefsRepo.getUserName(),
                avatarPath = userPrefsRepo.getAvatarPath(),
                language = userPrefsRepo.getLanguage(),
                themeId = userPrefsRepo.getThemeId(),
                edgeLightEnabled = userPrefsRepo.isEdgeLightEnabled(),
                edgeLightSpeed = userPrefsRepo.getEdgeLightSpeed(),
                edgeLightThickness = userPrefsRepo.getEdgeLightThickness(),
                savedDriveFolderUrl = userPrefsRepo.getDriveFolderUrl()
            )
        }
    }

    fun saveUserAvatar(sourceUri: Uri) {
        viewModelScope.launch {
            runCatching {
                val context = getApplication<Application>()
                val targetFile = File(context.filesDir, "user_avatar_${System.currentTimeMillis()}.jpg")
                // Clean up older avatar files
                context.filesDir.listFiles()?.filter { it.name.startsWith("user_avatar_") }?.forEach { it.delete() }
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
                userPrefsRepo.saveAvatarPath(targetFile.absolutePath)
                val msg = when (_uiState.value.language) {
                    "en" -> "Profile picture updated!"
                    "zh" -> "头像已更新！"
                    else -> "Đã cập nhật ảnh đại diện!"
                }
                _uiState.update { it.copy(avatarPath = targetFile.absolutePath, infoMessage = msg) }
            }.onFailure {
                _uiState.update { it.copy(errorMessage = "Không thể lưu ảnh đại diện") }
            }
        }
    }

    fun setEdgeLightEnabled(enabled: Boolean) {
        userPrefsRepo.saveEdgeLightEnabled(enabled)
        _uiState.update { it.copy(edgeLightEnabled = enabled) }
    }

    fun setEdgeLightSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.5f)
        userPrefsRepo.saveEdgeLightSpeed(clamped)
        _uiState.update { it.copy(edgeLightSpeed = clamped) }
    }

    fun setEdgeLightThickness(thicknessDp: Float) {
        val clamped = thicknessDp.coerceIn(2f, 8f)
        userPrefsRepo.saveEdgeLightThickness(clamped)
        _uiState.update { it.copy(edgeLightThickness = clamped) }
    }

    fun setTheme(themeId: String) {
        userPrefsRepo.saveThemeId(themeId)
        val msg = if (_uiState.value.language == "en") "Theme updated!" else "Đã đổi phông màu giao diện!"
        _uiState.update { it.copy(themeId = themeId, infoMessage = msg) }
    }

    fun updateUserName(name: String) {
        val trimmed = name.trim()
        userPrefsRepo.saveUserName(trimmed)
        val msg = if (_uiState.value.language == "en") {
            "Profile name saved!"
        } else {
            "Đã lưu tên của bạn!"
        }
        _uiState.update { it.copy(userName = trimmed, infoMessage = msg) }
    }

    fun setLanguage(lang: String) {
        val safe = when (lang) {
            "en", "zh" -> lang
            else -> "vi"
        }
        userPrefsRepo.saveLanguage(safe)
        val msg = when (safe) {
            "en" -> "Switched to English"
            "zh" -> "已切换为简体中文"
            else -> "Đã chuyển sang Tiếng Việt"
        }
        _uiState.update { it.copy(language = safe, infoMessage = msg) }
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
                    controller.volume = _uiState.value.appVolume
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
        val found = (state.localTracks + state.audiusTracks + state.onlineTracks + state.radioTracks + state.podcastEpisodes + state.queueTracks + playlistTracks)
            .firstOrNull { it.id == mediaId }
            ?: Track(
                id = mediaId,
                title = mediaItem.mediaMetadata.title?.toString() ?: "Đang phát",
                artist = mediaItem.mediaMetadata.artist?.toString() ?: "",
                album = mediaItem.mediaMetadata.albumTitle?.toString() ?: "",
                uri = mediaItem.localConfiguration?.uri?.toString() ?: "",
                artworkUri = mediaItem.mediaMetadata.artworkUri?.toString(),
                isOnline = mediaId.startsWith("online_") || mediaId.startsWith("audius_") || mediaId.startsWith("itunes_") || mediaId.startsWith("drive_") || mediaId.startsWith("radio_") || mediaId.startsWith("pod_")
            )

        val duration = mediaController?.duration?.takeIf { it > 0L } ?: found.durationMs
        _uiState.update {
            it.copy(
                currentTrack = found,
                durationMs = duration,
                errorMessage = null
            )
        }
        loadLyricsForTrack(found, forceReload = false)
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
                delay(300)
            }
        }
    }

    // ===== LYRICS =====
    fun loadLyricsForTrack(track: Track, forceReload: Boolean = false) {
        if (!forceReload && lastLyricsTrackId == track.id && !_uiState.value.lyricsResult.isEmpty) {
            return
        }
        lastLyricsTrackId = track.id
        lyricsJob?.cancel()
        lyricsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLyrics = true, lyricsResult = LyricsResult()) }
            val result = lyricsRepo.fetchLyrics(track.title, track.artist)
            _uiState.update { it.copy(isLoadingLyrics = false, lyricsResult = result) }
        }
    }

    fun reloadCurrentLyrics() {
        _uiState.value.currentTrack?.let { loadLyricsForTrack(it, forceReload = true) }
    }

    // ===== LOCAL TRACKS =====
    fun refreshLocalTracks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocal = true) }
            val tracks = localRepo.loadLocalTracks()
            _uiState.update { it.copy(localTracks = tracks, isLoadingLocal = false) }
        }
    }

    // ===== ONLINE SEARCH + LIVE SUGGESTIONS (VN + INTERNATIONAL) =====
    fun updateAudiusQuery(query: String) {
        _uiState.update { it.copy(audiusQuery = query) }
        suggestionJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(searchSuggestions = emptyList(), isLoadingSuggestions = false) }
            return
        }

        suggestionJob = viewModelScope.launch {
            delay(280)
            _uiState.update { it.copy(isLoadingSuggestions = true) }
            val suggestions = itunesRepo.getSuggestions(trimmed, limit = 7)
            _uiState.update {
                it.copy(
                    searchSuggestions = suggestions,
                    isLoadingSuggestions = false
                )
            }
        }
    }

    fun clearSuggestions() {
        suggestionJob?.cancel()
        _uiState.update { it.copy(searchSuggestions = emptyList(), isLoadingSuggestions = false) }
    }

    fun loadTrendingAudius() {
        onlineSearchJob?.cancel()
        clearSuggestions()
        onlineSearchJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingAudius = true,
                    audiusError = null,
                    isShowingTrending = true,
                    audiusQuery = ""
                )
            }
            val combined = coroutineScope {
                val audiusDeferred = async { audiusRepo.getTrendingTracks(limit = 20) }
                val vnDeferred = async { itunesRepo.searchSongs("nhạc việt hot", limit = 15) }
                val audiusList = audiusDeferred.await().getOrDefault(emptyList())
                val vnList = vnDeferred.await().getOrDefault(emptyList())
                vnList + audiusList
            }

            if (combined.isNotEmpty()) {
                _uiState.update {
                    it.copy(
                        audiusTracks = combined,
                        isLoadingAudius = false,
                        audiusError = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingAudius = false,
                        audiusError = "Không tải được kho nhạc Online. Hãy kiểm tra kết nối mạng!"
                    )
                }
            }
        }
    }

    fun searchAudius(queryOverride: String? = null) {
        val query = (queryOverride ?: _uiState.value.audiusQuery).trim()
        if (query.isEmpty()) {
            loadTrendingAudius()
            return
        }

        onlineSearchJob?.cancel()
        clearSuggestions()
        onlineSearchJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    audiusQuery = query,
                    isLoadingAudius = true,
                    audiusError = null,
                    isShowingTrending = false
                )
            }

            val combined = coroutineScope {
                val itunesDeferred = async { itunesRepo.searchSongs(query, limit = 25) }
                val audiusDeferred = async { audiusRepo.searchTracks(query, limit = 15) }
                val itunesList = itunesDeferred.await().getOrDefault(emptyList())
                val audiusList = audiusDeferred.await().getOrDefault(emptyList())
                // Show full-length Audius matches alongside full VN/International iTunes matches
                itunesList + audiusList
            }

            _uiState.update {
                it.copy(
                    audiusTracks = combined,
                    isLoadingAudius = false,
                    audiusError = null
                )
            }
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

        // If user pasted a Google Drive Folder link, scan the entire folder automatically!
        if (CloudLinkHelper.extractGoogleDriveFolderId(trimmedUrl) != null) {
            syncGoogleDriveFolder(trimmedUrl)
            return
        }

        val normalized = CloudLinkHelper.normalizeAudioUrl(trimmedUrl)
        val finalTitle = title.trim().ifBlank {
            if (normalized.isGoogleDrive) {
                "Nhạc Google Drive"
            } else {
                trimmedUrl.substringAfterLast('/').substringBefore('?').ifBlank { "Nhạc Online" }
            }
        }
        val finalArtist = artist.trim().ifBlank {
            if (normalized.isGoogleDrive) "Google Drive" else "Cloud Stream"
        }

        val newTrack = Track(
            id = if (normalized.isGoogleDrive) "drive_${UUID.randomUUID()}" else "online_${UUID.randomUUID()}",
            title = finalTitle,
            artist = finalArtist,
            album = if (normalized.isGoogleDrive) "Google Drive" else "Cloud",
            uri = normalized.directUrl,
            isOnline = true,
            sourceLabel = normalized.sourceLabel
        )
        val updated = listOf(newTrack) + _uiState.value.onlineTracks
        onlineRepo.saveOnlineTracks(updated)
        _uiState.update {
            it.copy(
                onlineTracks = updated,
                infoMessage = if (normalized.isGoogleDrive) {
                    "Đã thêm nhạc Google Drive: \"$finalTitle\""
                } else {
                    "Đã lưu \"$finalTitle\""
                }
            )
        }
    }

    fun syncGoogleDriveFolder(folderUrl: String, silent: Boolean = false) {
        val trimmed = folderUrl.trim()
        if (trimmed.isBlank()) return
        userPrefsRepo.saveDriveFolderUrl(trimmed)
        _uiState.update { it.copy(savedDriveFolderUrl = trimmed, isImportingCloud = !silent) }

        viewModelScope.launch {
            val result = CloudLinkHelper.scanGoogleDriveFolder(trimmed)
            result.fold(
                onSuccess = { scanned ->
                    val existingUris = _uiState.value.onlineTracks.map { it.uri }.toSet()
                    val fresh = scanned.filterNot { it.uri in existingUris }
                    val merged = fresh + _uiState.value.onlineTracks
                    if (fresh.isNotEmpty()) {
                        onlineRepo.saveOnlineTracks(merged)
                    }
                    val msg = when {
                        silent && fresh.isEmpty() -> null
                        _uiState.value.language == "en" -> "Synced ${scanned.size} songs (${fresh.size} new) from Google Drive!"
                        else -> "Đã tự động cập nhật ${fresh.size} bài mới từ Google Drive (tổng ${scanned.size} bài)!"
                    }
                    _uiState.update {
                        it.copy(
                            onlineTracks = merged,
                            isImportingCloud = false,
                            infoMessage = msg ?: it.infoMessage
                        )
                    }
                    if (fresh.isNotEmpty()) {
                        enrichMissingDriveArtwork()
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isImportingCloud = false,
                            errorMessage = if (silent) it.errorMessage else (err.localizedMessage ?: "Không quét được thư mục Google Drive")
                        )
                    }
                }
            )
        }
    }

    fun importDriveJsonList(url: String) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingCloud = true) }
            val result = CloudLinkHelper.importJsonPlaylistFromUrl(trimmed)
            result.fold(
                onSuccess = { imported ->
                    val existingUris = _uiState.value.onlineTracks.map { it.uri }.toSet()
                    val fresh = imported.filterNot { it.uri in existingUris }
                    val merged = fresh + _uiState.value.onlineTracks
                    onlineRepo.saveOnlineTracks(merged)
                    _uiState.update {
                        it.copy(
                            onlineTracks = merged,
                            isImportingCloud = false,
                            infoMessage = "Đã nhập ${fresh.size} bài nhạc từ Google Drive!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isImportingCloud = false,
                            errorMessage = err.localizedMessage ?: "Không đọc được file danh sách JSON"
                        )
                    }
                }
            )
        }
    }

    fun toggleOnlyFullOnline() {
        _uiState.update { it.copy(onlyFullOnline = !it.onlyFullOnline) }
    }

    fun removeOnlineTrack(trackId: String) {
        val updated = _uiState.value.onlineTracks.filterNot { it.id == trackId }
        onlineRepo.saveOnlineTracks(updated)
        _uiState.update { it.copy(onlineTracks = updated) }
    }

    // ===== PLAYLISTS & FAVORITES =====
    private fun loadPlaylists() {
        val playlists = playlistRepo.loadPlaylists()
        _uiState.update { it.copy(playlists = playlists) }
    }

    fun isTrackFavorite(trackId: String): Boolean {
        val fav = _uiState.value.playlists.firstOrNull {
            it.id == "playlist_favorites" || it.name.equals("Yêu thích", ignoreCase = true)
        }
        return fav?.tracks?.any { it.id == trackId } == true
    }

    fun toggleFavorite(track: Track) {
        val existingFav = _uiState.value.playlists.firstOrNull {
            it.id == "playlist_favorites" || it.name.equals("Yêu thích", ignoreCase = true)
        }
        val favPlaylist = existingFav ?: createPlaylist("Yêu thích") ?: return
        if (favPlaylist.tracks.any { it.id == track.id }) {
            removeTrackFromPlaylist(favPlaylist.id, track.id)
        } else {
            addTrackToPlaylist(favPlaylist.id, track)
        }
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

    fun moveTrackInPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        val updated = _uiState.value.playlists.map { pl ->
            if (pl.id == playlistId && fromIndex in pl.tracks.indices && toIndex in pl.tracks.indices && fromIndex != toIndex) {
                val mutable = pl.tracks.toMutableList()
                val item = mutable.removeAt(fromIndex)
                mutable.add(toIndex, item)
                pl.copy(tracks = mutable)
            } else {
                pl
            }
        }
        playlistRepo.savePlaylists(updated)
        _uiState.update { it.copy(playlists = updated) }
    }

    fun setAppVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        mediaController?.volume = clamped
        _uiState.update { it.copy(appVolume = clamped) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 3.0f)
        mediaController?.setPlaybackSpeed(clamped)
        _uiState.update { it.copy(playbackSpeed = clamped) }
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

    // ===== RADIO 24/7 =====
    fun loadRadio(category: String = _uiState.value.radioCategory) {
        radioJob?.cancel()
        radioJob = viewModelScope.launch {
            _uiState.update { it.copy(radioCategory = category, isLoadingRadio = true) }
            val result = radioRepo.loadStations(category, limit = 25)
            result.fold(
                onSuccess = { stations ->
                    _uiState.update { it.copy(radioTracks = stations, isLoadingRadio = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingRadio = false,
                            errorMessage = err.localizedMessage ?: "Không tải được danh sách Radio"
                        )
                    }
                }
            )
        }
    }

    // ===== PODCASTS =====
    fun updatePodcastQuery(query: String) {
        _uiState.update { it.copy(podcastQuery = query) }
    }

    fun searchPodcasts(queryOverride: String? = null) {
        val query = (queryOverride ?: _uiState.value.podcastQuery).trim().ifBlank { "podcast việt nam" }
        podcastJob?.cancel()
        podcastJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    podcastQuery = if (queryOverride != null) queryOverride else it.podcastQuery,
                    selectedPodcast = null,
                    podcastEpisodes = emptyList(),
                    isLoadingPodcasts = true
                )
            }
            val result = podcastRepo.searchShows(query, limit = 18)
            result.fold(
                onSuccess = { shows ->
                    _uiState.update { it.copy(podcastShows = shows, isLoadingPodcasts = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingPodcasts = false,
                            errorMessage = err.localizedMessage ?: "Không tải được danh sách Podcast"
                        )
                    }
                }
            )
        }
    }

    fun openPodcastShow(show: PodcastShow) {
        podcastJob?.cancel()
        podcastJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedPodcast = show,
                    podcastEpisodes = emptyList(),
                    isLoadingPodcasts = true
                )
            }
            val result = podcastRepo.loadEpisodes(show, limit = 25)
            result.fold(
                onSuccess = { eps ->
                    _uiState.update { it.copy(podcastEpisodes = eps, isLoadingPodcasts = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingPodcasts = false,
                            errorMessage = err.localizedMessage ?: "Không tải được các tập Podcast"
                        )
                    }
                }
            )
        }
    }

    fun closePodcastShow() {
        _uiState.update { it.copy(selectedPodcast = null, podcastEpisodes = emptyList()) }
    }

    // ===== EQUALIZER & SLEEP TIMER =====
    fun setEqEnabled(enabled: Boolean) = AudioEffectsManager.setEnabled(enabled)
    fun applyEqPreset(presetId: String) = AudioEffectsManager.applyPreset(presetId)
    fun setEqBand(bandIndex: Int, levelDb: Int) = AudioEffectsManager.setBandLevel(bandIndex, levelDb)
    fun setBassStrength(strength: Int) = AudioEffectsManager.setBassStrength(strength)

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            val msg = if (_uiState.value.language == "en") "Sleep timer turned off" else "Đã tắt hẹn giờ tắt nhạc"
            _uiState.update { it.copy(sleepTimerRemainingSec = null, infoMessage = msg) }
            return
        }
        val totalSec = minutes * 60
        val msg = if (_uiState.value.language == "en") {
            "Sleep timer set for $minutes min"
        } else {
            "Hẹn giờ tắt nhạc sau $minutes phút"
        }
        _uiState.update { it.copy(sleepTimerRemainingSec = totalSec, infoMessage = msg) }

        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSec
            while (remaining > 0 && isActive) {
                delay(1000)
                remaining -= 1
                _uiState.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (isActive) {
                mediaController?.pause()
                val doneMsg = if (_uiState.value.language == "en") {
                    "Sleep timer finished — playback paused"
                } else {
                    "Hết giờ hẹn — đã tạm dừng nhạc"
                }
                _uiState.update { it.copy(sleepTimerRemainingSec = null, infoMessage = doneMsg) }
            }
        }
    }

    // ===== PLAYBACK CONTROLS =====
    fun playFromList(tracks: List<Track>, startIndex: Int) {
        val controller = mediaController ?: return
        if (tracks.isEmpty() || startIndex !in tracks.indices) return

        val mediaItems = tracks.map { it.toMediaItem() }
        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()

        val selected = tracks[startIndex]
        _uiState.update {
            it.copy(
                currentTrack = selected,
                queueTracks = tracks,
                errorMessage = null
            )
        }
        loadLyricsForTrack(selected, forceReload = false)
    }

    fun playQueueItemAt(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekTo(index, 0L)
            controller.play()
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
        onlineSearchJob?.cancel()
        radioJob?.cancel()
        podcastJob?.cancel()
        sleepTimerJob?.cancel()
        suggestionJob?.cancel()
        lyricsJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
