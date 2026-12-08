package com.waveplay.music.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.waveplay.music.data.SearchSuggestion
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import com.waveplay.music.ui.theme.BrandAccent
import com.waveplay.music.ui.theme.BrandBlue
import com.waveplay.music.ui.theme.BrandBlueLight
import com.waveplay.music.ui.theme.DeepNavyBg
import com.waveplay.music.viewmodel.MusicViewModel
import com.waveplay.music.viewmodel.PlayerUiState
import java.util.Locale

private val QUICK_ONLINE_TOPICS = listOf(
    "Thịnh hành" to "",
    "Nhạc Việt" to "nhạc việt",
    "Ballad Việt" to "ballad việt",
    "Rap Việt" to "rap việt",
    "US-UK" to "us uk pop",
    "K-Pop" to "kpop",
    "Lofi Chill" to "lofi chill",
    "EDM" to "edm"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WavePlayApp(viewModel: MusicViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }

    var showAddOnlineDialog by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var playlistToRename by remember { mutableStateOf<Playlist?>(null) }
    var trackToAddToPlaylist by remember { mutableStateOf<Track?>(null) }
    var showFullPlayer by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasAudioPermission = results[audioPermission] == true ||
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPermission) {
            viewModel.refreshLocalTracks()
        }
    }

    LaunchedEffect(Unit) {
        val toRequest = mutableListOf<String>()
        if (!hasAudioPermission) {
            toRequest.add(audioPermission)
        } else {
            viewModel.refreshLocalTracks()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notifGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!notifGranted) {
                toRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (toRequest.isNotEmpty()) {
            permissionsLauncher.launch(toRequest.toTypedArray())
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearInfoMessage()
        }
    }

    val openPlaylist = remember(state.playlists, selectedPlaylistId) {
        state.playlists.firstOrNull { it.id == selectedPlaylistId }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = BrandAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Starmusic",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    if (selectedTab == 0 && hasAudioPermission) {
                        IconButton(onClick = { viewModel.refreshLocalTracks() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Quét lại nhạc",
                                tint = Color.White
                            )
                        }
                    } else if (selectedTab == 1) {
                        IconButton(onClick = { showAddOnlineDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = "Thêm link MP3 thủ công",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                if (state.audiusQuery.isBlank()) {
                                    viewModel.loadTrendingAudius()
                                } else {
                                    viewModel.searchAudius()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Tải lại kho nhạc",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (selectedTab == 2 && openPlaylist == null) {
                ExtendedFloatingActionButton(
                    onClick = { showCreatePlaylistDialog = true },
                    containerColor = BrandBlue,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Tạo playlist") }
                )
            }
        },
        bottomBar = {
            state.currentTrack?.let { current ->
                MiniPlayerBar(
                    track = current,
                    state = state,
                    onOpenFullPlayer = { showFullPlayer = true },
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSkipPrevious = { viewModel.skipPrevious() },
                    onSkipNext = { viewModel.skipNext() },
                    onCycleRepeat = { viewModel.cycleRepeatMode() }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = BrandBlue,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        height = 3.dp,
                        color = BrandAccent
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    selectedContentColor = Color.White,
                    unselectedContentColor = Color.White.copy(alpha = 0.65f),
                    text = { Text("Trong máy", maxLines = 1) },
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    selectedContentColor = Color.White,
                    unselectedContentColor = Color.White.copy(alpha = 0.65f),
                    text = { Text("Khám phá", maxLines = 1) },
                    icon = { Icon(Icons.Default.CloudQueue, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    selectedContentColor = Color.White,
                    unselectedContentColor = Color.White.copy(alpha = 0.65f),
                    text = { Text("Playlist (${state.playlists.size})", maxLines = 1) },
                    icon = { Icon(Icons.Default.QueueMusic, contentDescription = null) }
                )
            }

            when (selectedTab) {
                0 -> {
                    // ===== TAB 0: OFFLINE MUSIC =====
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        placeholder = { Text("Lọc bài hát trong máy (${state.localTracks.size})...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Xóa")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    val query = state.searchQuery.trim().lowercase(Locale.getDefault())
                    val filteredLocal = remember(state.localTracks, query) {
                        if (query.isEmpty()) {
                            state.localTracks
                        } else {
                            state.localTracks.filter {
                                it.title.lowercase(Locale.getDefault()).contains(query) ||
                                    it.artist.lowercase(Locale.getDefault()).contains(query)
                            }
                        }
                    }

                    if (!hasAudioPermission) {
                        PermissionRequestCard(
                            onGrantClick = {
                                val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                                permissionsLauncher.launch(perms)
                            }
                        )
                    } else if (state.isLoadingLocal) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandAccent)
                        }
                    } else if (filteredLocal.isEmpty()) {
                        EmptyLibraryMessage(
                            isOnlineTab = false,
                            hasSearch = query.isNotEmpty()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                        ) {
                            itemsIndexed(
                                items = filteredLocal,
                                key = { _, track -> track.id }
                            ) { index, track ->
                                TrackRow(
                                    track = track,
                                    isCurrent = state.currentTrack?.id == track.id,
                                    isPlaying = state.currentTrack?.id == track.id && state.isPlaying,
                                    onClick = { viewModel.playFromList(filteredLocal, index) },
                                    onAddToPlaylist = { trackToAddToPlaylist = track },
                                    onDelete = null
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // ===== TAB 1: ONLINE MUSIC (VN + INTERNATIONAL + LIVE SUGGESTIONS) =====
                    OutlinedTextField(
                        value = state.audiusQuery,
                        onValueChange = { viewModel.updateAudiusQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        placeholder = { Text("Tìm bài hát, ca sĩ Việt & Quốc tế...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.audiusQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            viewModel.loadTrendingAudius()
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.searchAudius()
                                    }
                                ) {
                                    Text("Tìm", fontWeight = FontWeight.Bold, color = BrandAccent)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                viewModel.searchAudius()
                            }
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Live autocomplete suggestions dropdown (like Spotify / ZingMP3)
                    if (state.searchSuggestions.isNotEmpty()) {
                        SearchSuggestionsCard(
                            suggestions = state.searchSuggestions,
                            onSelect = { suggestion ->
                                focusManager.clearFocus()
                                viewModel.searchAudius(suggestion.queryText)
                            },
                            onDismiss = { viewModel.clearSuggestions() }
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(QUICK_ONLINE_TOPICS) { (label, keyword) ->
                            val selected = if (keyword.isEmpty()) {
                                state.isShowingTrending
                            } else {
                                !state.isShowingTrending && state.audiusQuery.equals(keyword, ignoreCase = true)
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    focusManager.clearFocus()
                                    if (keyword.isEmpty()) {
                                        viewModel.loadTrendingAudius()
                                    } else {
                                        viewModel.searchAudius(keyword)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlue,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text(label) }
                            )
                        }
                    }

                    when {
                        state.isLoadingAudius -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = BrandAccent)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Đang tìm kiếm nhạc Việt & Quốc tế...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        state.audiusError != null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = state.audiusError ?: "Lỗi kết nối mạng",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            if (state.audiusQuery.isBlank()) {
                                                viewModel.loadTrendingAudius()
                                            } else {
                                                viewModel.searchAudius()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                                    ) {
                                        Text("Thử lại", color = Color.White)
                                    }
                                }
                            }
                        }

                        state.audiusTracks.isEmpty() -> {
                            EmptyLibraryMessage(
                                isOnlineTab = true,
                                hasSearch = !state.isShowingTrending
                            )
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                            ) {
                                item {
                                    Text(
                                        text = if (state.isShowingTrending) {
                                            "Gợi ý thịnh hành (Việt Nam & Quốc tế)"
                                        } else {
                                            "Kết quả cho \"${state.audiusQuery}\" (${state.audiusTracks.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandAccent,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                    )
                                }

                                itemsIndexed(
                                    items = state.audiusTracks,
                                    key = { _, track -> track.id }
                                ) { index, track ->
                                    TrackRow(
                                        track = track,
                                        isCurrent = state.currentTrack?.id == track.id,
                                        isPlaying = state.currentTrack?.id == track.id && state.isPlaying,
                                        onClick = { viewModel.playFromList(state.audiusTracks, index) },
                                        onAddToPlaylist = { trackToAddToPlaylist = track },
                                        onDelete = null
                                    )
                                }

                                if (state.onlineTracks.isNotEmpty() && state.isShowingTrending) {
                                    item {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "Link nhạc cá nhân đã lưu (${state.onlineTracks.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                        )
                                    }
                                    itemsIndexed(
                                        items = state.onlineTracks,
                                        key = { _, track -> track.id }
                                    ) { index, track ->
                                        TrackRow(
                                            track = track,
                                            isCurrent = state.currentTrack?.id == track.id,
                                            isPlaying = state.currentTrack?.id == track.id && state.isPlaying,
                                            onClick = { viewModel.playFromList(state.onlineTracks, index) },
                                            onAddToPlaylist = { trackToAddToPlaylist = track },
                                            onDelete = { viewModel.removeOnlineTrack(track.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // ===== TAB 2: PLAYLISTS =====
                    if (openPlaylist != null) {
                        PlaylistDetailSection(
                            playlist = openPlaylist,
                            currentTrackId = state.currentTrack?.id,
                            isPlaying = state.isPlaying,
                            onBack = { selectedPlaylistId = null },
                            onPlayAll = {
                                if (openPlaylist.tracks.isNotEmpty()) {
                                    viewModel.playFromList(openPlaylist.tracks, 0)
                                }
                            },
                            onShufflePlay = {
                                if (openPlaylist.tracks.isNotEmpty()) {
                                    if (!state.shuffleEnabled) viewModel.toggleShuffle()
                                    viewModel.playFromList(openPlaylist.tracks, 0)
                                }
                            },
                            onTrackClick = { index ->
                                viewModel.playFromList(openPlaylist.tracks, index)
                            },
                            onRemoveTrack = { trackId ->
                                viewModel.removeTrackFromPlaylist(openPlaylist.id, trackId)
                            }
                        )
                    } else {
                        PlaylistListSection(
                            playlists = state.playlists,
                            onOpenPlaylist = { selectedPlaylistId = it.id },
                            onPlayPlaylist = { pl ->
                                if (pl.tracks.isNotEmpty()) {
                                    viewModel.playFromList(pl.tracks, 0)
                                }
                            },
                            onRenamePlaylist = { playlistToRename = it },
                            onDeletePlaylist = { viewModel.deletePlaylist(it.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddOnlineDialog) {
        AddOnlineTrackDialog(
            onDismiss = { showAddOnlineDialog = false },
            onAdd = { title, artist, url ->
                viewModel.addOnlineTrack(title, artist, url)
                showAddOnlineDialog = false
            }
        )
    }

    if (showCreatePlaylistDialog) {
        PlaylistNameDialog(
            title = "Tạo Playlist mới",
            confirmText = "Tạo",
            initialName = "",
            onDismiss = { showCreatePlaylistDialog = false },
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                showCreatePlaylistDialog = false
            }
        )
    }

    playlistToRename?.let { pl ->
        PlaylistNameDialog(
            title = "Đổi tên Playlist",
            confirmText = "Lưu",
            initialName = pl.name,
            onDismiss = { playlistToRename = null },
            onConfirm = { newName ->
                viewModel.renamePlaylist(pl.id, newName)
                playlistToRename = null
            }
        )
    }

    trackToAddToPlaylist?.let { track ->
        AddToPlaylistDialog(
            track = track,
            playlists = state.playlists,
            onDismiss = { trackToAddToPlaylist = null },
            onSelectPlaylist = { playlistId ->
                viewModel.addTrackToPlaylist(playlistId, track)
                trackToAddToPlaylist = null
            },
            onCreateAndAdd = { newName ->
                val created = viewModel.createPlaylist(newName)
                if (created != null) {
                    viewModel.addTrackToPlaylist(created.id, track)
                }
                trackToAddToPlaylist = null
            }
        )
    }

    if (showFullPlayer && state.currentTrack != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFullPlayer = false },
            sheetState = sheetState,
            containerColor = DeepNavyBg,
            dragHandle = null
        ) {
            FullPlayerContent(
                state = state,
                isFavorite = state.currentTrack?.let { viewModel.isTrackFavorite(it.id) } == true,
                onCollapse = { showFullPlayer = false },
                onToggleFavorite = { state.currentTrack?.let { viewModel.toggleFavorite(it) } },
                onAddCurrentToPlaylist = { state.currentTrack?.let { trackToAddToPlaylist = it } },
                onReloadLyrics = { viewModel.reloadCurrentLyrics() },
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onSkipNext = { viewModel.skipNext() },
                onSkipPrevious = { viewModel.skipPrevious() },
                onSeekTo = { viewModel.seekTo(it) },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeat = { viewModel.cycleRepeatMode() }
            )
        }
    }
}

@Composable
private fun SearchSuggestionsCard(
    suggestions: List<SearchSuggestion>,
    onSelect: (SearchSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Gợi ý bài hát & ca sĩ",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandAccent
                )
                Text(
                    text = "Đóng",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            suggestions.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(item) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.isArtist) Icons.Default.Person else Icons.Default.Search,
                        contentDescription = null,
                        tint = if (item.isArtist) BrandAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.displayText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.subtitle.isNotBlank()) {
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.NorthWest,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistListSection(
    playlists: List<Playlist>,
    onOpenPlaylist: (Playlist) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onRenamePlaylist: (Playlist) -> Unit,
    onDeletePlaylist: (Playlist) -> Unit
) {
    if (playlists.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.QueueMusic,
                    contentDescription = null,
                    tint = BrandAccent,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Chưa có playlist nào.\nBấm \"+ Tạo playlist\" ở góc dưới để bắt đầu!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(playlists, key = { it.id }) { playlist ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPlaylist(playlist) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(BrandBlue, BrandBlueLight))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QueueMusic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playlist.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${playlist.tracks.size} bài hát",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (playlist.tracks.isNotEmpty()) {
                        IconButton(onClick = { onPlayPlaylist(playlist) }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Phát playlist",
                                tint = BrandAccent
                            )
                        }
                    }

                    IconButton(onClick = { onRenamePlaylist(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Đổi tên",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = { onDeletePlaylist(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Xóa playlist",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailSection(
    playlist: Playlist,
    currentTrackId: String?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onTrackClick: (Int) -> Unit,
    onRemoveTrack: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.tracks.size} bài hát",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (playlist.tracks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Phát tất cả", color = Color.White)
                }
                OutlinedButton(
                    onClick = onShufflePlay,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = BrandAccent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Trộn bài", color = BrandAccent)
                }
            }
        }

        if (playlist.tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Playlist này chưa có bài hát nào.\nHãy bấm biểu tượng thêm playlist ở cạnh bài hát trong tab Trong máy hoặc Khám phá để thêm vào!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                itemsIndexed(
                    items = playlist.tracks,
                    key = { _, track -> "${playlist.id}_${track.id}" }
                ) { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = currentTrackId == track.id,
                        isPlaying = currentTrackId == track.id && isPlaying,
                        onClick = { onTrackClick(index) },
                        onAddToPlaylist = null,
                        onDelete = { onRemoveTrack(track.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onAddToPlaylist: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val bgColor = if (isCurrent) {
        BrandBlue.copy(alpha = 0.42f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackArtwork(
            artworkUri = track.artworkUri,
            isOnline = track.isOnline,
            modifier = Modifier.size(50.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent) BrandAccent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (track.sourceLabel.isNotBlank()) {
                    val isFull = track.sourceLabel.equals("Full", ignoreCase = true)
                    Surface(
                        color = if (isFull) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = track.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isFull) BrandAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isCurrent && isPlaying) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "Đang phát",
                tint = BrandAccent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (track.durationMs > 0L) {
            Text(
                text = formatDuration(track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (onAddToPlaylist != null) {
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = "Thêm vào playlist",
                    tint = BrandAccent
                )
            }
        }

        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Xóa bài",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TrackArtwork(
    artworkUri: String?,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val gradient = if (isOnline) {
        Brush.linearGradient(listOf(BrandBlue, Color(0xFF2B6CB0)))
    } else {
        Brush.linearGradient(listOf(BrandBlue, Color(0xFF0F2B4C)))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Default.CloudQueue else Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(26.dp)
        )
        if (!artworkUri.isNullOrBlank()) {
            AsyncImage(
                model = artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MiniPlayerBar(
    track: Track,
    state: PlayerUiState,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    Surface(
        color = BrandBlue,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .clickable(onClick = onOpenFullPlayer)
    ) {
        Column {
            val progress = if (state.durationMs > 0L) {
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = BrandAccent,
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackArtwork(
                    artworkUri = track.artworkUri,
                    isOnline = track.isOnline,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onSkipPrevious, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Bài trước",
                        tint = Color.White
                    )
                }

                if (state.isBuffering) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Phát / Tạm dừng",
                            tint = Color.White
                        )
                    }
                }

                IconButton(onClick = onSkipNext, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Bài tiếp theo",
                        tint = Color.White
                    )
                }

                IconButton(onClick = onCycleRepeat, modifier = Modifier.size(38.dp)) {
                    val repeatIcon = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Default.RepeatOne
                    } else {
                        Icons.Default.Repeat
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Lặp lại",
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) {
                            BrandAccent
                        } else {
                            Color.White.copy(alpha = 0.6f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FullPlayerContent(
    state: PlayerUiState,
    isFavorite: Boolean,
    onCollapse: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddCurrentToPlaylist: () -> Unit,
    onReloadLyrics: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    val track = state.currentTrack ?: return
    var sliderDragPosition by remember(track.id) { mutableStateOf<Float?>(null) }
    var playerTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Đang phát, 1 = Lời bài hát

    val bgGradient = Brush.verticalGradient(
        colors = listOf(BrandBlue, Color(0xFF0E294B), DeepNavyBg)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.92f)
            .background(bgGradient)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top header with Spotify/ZingMP3 style switcher: Đang phát | Lời bài hát
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = "Thu gọn",
                    tint = Color.White
                )
            }

            Surface(
                color = Color.Black.copy(alpha = 0.25f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    PlayerPagePill(
                        label = "Đang phát",
                        selected = playerTab == 0,
                        onClick = { playerTab = 0 }
                    )
                    PlayerPagePill(
                        label = "Lời bài hát",
                        selected = playerTab == 1,
                        onClick = { playerTab = 1 }
                    )
                }
            }

            IconButton(onClick = onAddCurrentToPlaylist) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = "Thêm vào playlist",
                    tint = BrandAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (playerTab == 0) {
            // ===== PAGE 0: NOW PLAYING ARTWORK =====
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                TrackArtwork(
                    artworkUri = track.artworkUri,
                    isOnline = track.isOnline,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Yêu thích",
                            tint = if (isFavorite) Color(0xFFFF5C8A) else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        } else {
            // ===== PAGE 1: SYNCED KARAOKE LYRICS (SPOTIFY / ZINGMP3 STYLE) =====
            LyricsPageContent(
                track = track,
                state = state,
                onSeekTo = onSeekTo,
                onReloadLyrics = onReloadLyrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }

        // ===== BOTTOM CONTROLS (SHARED ACROSS BOTH PAGES) =====
        val durationFloat = state.durationMs.coerceAtLeast(1L).toFloat()
        val displayPosition = sliderDragPosition ?: state.positionMs.toFloat().coerceIn(0f, durationFloat)

        Slider(
            value = displayPosition,
            onValueChange = { sliderDragPosition = it },
            onValueChangeFinished = {
                sliderDragPosition?.let { onSeekTo(it.toLong()) }
                sliderDragPosition = null
            },
            valueRange = 0f..durationFloat,
            colors = SliderDefaults.colors(
                thumbColor = BrandAccent,
                activeTrackColor = BrandAccent,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(displayPosition.toLong()),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.75f)
            )
            Text(
                text = formatDuration(state.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.75f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Trộn bài",
                    tint = if (state.shuffleEnabled) BrandAccent else Color.White.copy(alpha = 0.65f)
                )
            }

            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Bài trước",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(64.dp)
            ) {
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.fillMaxSize()) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            color = BrandBlue,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Phát / Tạm dừng",
                            tint = BrandBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onSkipNext, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Bài tiếp theo",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            IconButton(onClick = onCycleRepeat) {
                val repeatIcon = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Default.RepeatOne
                } else {
                    Icons.Default.Repeat
                }
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Lặp lại",
                    tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) {
                        BrandAccent
                    } else {
                        Color.White.copy(alpha = 0.65f)
                    }
                )
            }
        }

        if (playerTab == 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val repeatLabel = when (state.repeatMode) {
                    Player.REPEAT_MODE_ALL -> "Lặp: Danh sách"
                    Player.REPEAT_MODE_ONE -> "Lặp: 1 bài"
                    else -> "Lặp: Tắt"
                }
                FilterChip(
                    selected = state.shuffleEnabled,
                    onClick = onToggleShuffle,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlueLight,
                        selectedLabelColor = Color.White
                    ),
                    label = { Text(if (state.shuffleEnabled) "Trộn bài: Bật" else "Trộn bài: Tắt") }
                )
                FilterChip(
                    selected = state.repeatMode != Player.REPEAT_MODE_OFF,
                    onClick = onCycleRepeat,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlueLight,
                        selectedLabelColor = Color.White
                    ),
                    label = { Text(repeatLabel) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PlayerPagePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) BrandBlueLight else Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun LyricsPageContent(
    track: Track,
    state: PlayerUiState,
    onSeekTo: (Long) -> Unit,
    onReloadLyrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackArtwork(
                artworkUri = track.artworkUri,
                isOnline = track.isOnline,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onReloadLyrics) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Tải lại lời",
                    tint = BrandAccent
                )
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

        when {
            state.isLoadingLyrics -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = BrandAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Đang tìm lời bài hát...",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            state.lyricsResult.syncedLines.isNotEmpty() -> {
                val lines = state.lyricsResult.syncedLines
                val listState = rememberLazyListState()
                val activeIndex = remember(lines, state.positionMs) {
                    lines.indexOfLast { it.timeMs <= state.positionMs + 250L }
                }

                LaunchedEffect(activeIndex) {
                    if (activeIndex >= 0) {
                        listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(lines) { index, line ->
                        val isCurrent = index == activeIndex
                        val isPast = index < activeIndex
                        Text(
                            text = line.text,
                            fontSize = if (isCurrent) 21.sp else 16.sp,
                            lineHeight = if (isCurrent) 28.sp else 23.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isCurrent -> BrandAccent
                                isPast -> Color.White.copy(alpha = 0.45f)
                                else -> Color.White.copy(alpha = 0.82f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSeekTo(line.timeMs) }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            state.lyricsResult.plainLyrics.isNotBlank() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp)
                ) {
                    Text(
                        text = state.lyricsResult.plainLyrics,
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Chưa tìm thấy lời cho bài hát này.\nHãy đảm bảo tên bài hát đúng chuẩn hoặc kiểm tra mạng.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(onClick = onReloadLyrics) {
                            Text("Tìm lại lời", color = BrandAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistNameDialog(
    title: String,
    confirmText: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Tên playlist") },
                placeholder = { Text("VD: Nhạc Chill, Tập Gym...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text(confirmText, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    track: Track,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (String) -> Unit,
    onCreateAndAdd: (String) -> Unit
) {
    var newPlaylistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm vào Playlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (playlists.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        playlists.forEach { pl ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPlaylist(pl.id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = pl.name,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${pl.tracks.size} bài",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text("Hoặc tạo playlist mới") },
                    placeholder = { Text("Nhập tên playlist...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            if (newPlaylistName.trim().isNotEmpty()) {
                Button(
                    onClick = { onCreateAndAdd(newPlaylistName) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Tạo & Thêm", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}

@Composable
private fun PermissionRequestCard(onGrantClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.LibraryMusic,
                contentDescription = null,
                tint = BrandAccent,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Cần quyền đọc nhạc trên máy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Cho phép Starmusic truy cập thư viện âm thanh để quét các file MP3, FLAC, WAV trên điện thoại.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onGrantClick,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Cấp quyền ngay", color = Color.White)
            }
        }
    }
}

@Composable
private fun EmptyLibraryMessage(isOnlineTab: Boolean, hasSearch: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (isOnlineTab) Icons.Default.CloudQueue else Icons.Default.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when {
                    hasSearch -> "Không tìm thấy bài hát phù hợp. Hãy thử từ khóa khác!"
                    isOnlineTab -> "Không có bài hát nào để hiển thị."
                    else -> "Chưa tìm thấy file nhạc trong máy. Hãy copy file MP3 vào thư mục Music."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AddOnlineTrackDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, artist: String, url: String) -> Unit
) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm link MP3 / Stream") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Đường dẫn âm thanh (URL)*") },
                    placeholder = { Text("https://.../song.mp3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên bài hát (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Ca sĩ / Nguồn (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, artist, url) },
                enabled = url.trim().startsWith("http://") || url.trim().startsWith("https://"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Thêm", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

private fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}
