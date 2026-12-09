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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LibraryMusic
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
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.waveplay.music.data.CloudLinkHelper
import com.waveplay.music.data.SearchSuggestion
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import com.waveplay.music.ui.theme.AccentAmber
import com.waveplay.music.ui.theme.AccentViolet
import com.waveplay.music.ui.theme.MidnightSurface
import com.waveplay.music.ui.theme.SpotifyAvatarBlue
import com.waveplay.music.ui.theme.SpotifyBlack
import com.waveplay.music.ui.theme.SpotifyChipBg
import com.waveplay.music.ui.theme.SpotifyGreen
import com.waveplay.music.ui.theme.SpotifyGreenDark
import com.waveplay.music.ui.theme.SpotifySurface
import com.waveplay.music.ui.theme.SpotifySurfaceElevated
import com.waveplay.music.ui.theme.SpotifyTextMuted
import com.waveplay.music.viewmodel.MusicViewModel
import com.waveplay.music.viewmodel.PlayerUiState
import java.util.Locale

private val QUICK_ONLINE_TOPICS_VI = listOf(
    "Thịnh hành" to "",
    "Nhạc Việt" to "nhạc việt",
    "Ballad" to "ballad việt",
    "Rap Việt" to "rap việt",
    "US-UK" to "us uk pop",
    "K-Pop" to "kpop",
    "Lofi" to "lofi chill",
    "EDM" to "edm"
)

private val QUICK_ONLINE_TOPICS_EN = listOf(
    "Trending" to "",
    "V-Pop" to "nhạc việt",
    "Ballad" to "ballad việt",
    "Rap" to "rap",
    "US-UK" to "us uk pop",
    "K-Pop" to "kpop",
    "Lofi" to "lofi chill",
    "EDM" to "edm"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WavePlayApp(viewModel: MusicViewModel) {
    val state by viewModel.uiState.collectAsState()
    val eqState by viewModel.eqState.collectAsState()
    val s = remember(state.language) { stringsFor(state.language) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var exploreSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Music, 1 = Radio 24/7, 2 = Podcast
    var selectedPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }

    var showAddOnlineDialog by remember { mutableStateOf(false) }
    var showScanFolderDialog by remember { mutableStateOf(false) }
    var showImportJsonDialog by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var playlistToRename by remember { mutableStateOf<Playlist?>(null) }
    var trackToAddToPlaylist by remember { mutableStateOf<Track?>(null) }
    var showFullPlayer by remember { mutableStateOf(false) }
    var welcomeDismissed by rememberSaveable { mutableStateOf(false) }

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

    val userInitial = remember(state.userName) {
        state.userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    }

    Scaffold(
        containerColor = SpotifyBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpotifyStyleTopHeader(
                userInitial = userInitial,
                selectedTab = selectedTab,
                language = state.language,
                hasSleepTimer = state.sleepTimerRemainingSec != null,
                s = s,
                onAvatarClick = { selectedTab = 4 },
                onQuickTabSelect = { selectedTab = it },
                onOpenEq = { showEqDialog = true },
                onOpenSleepTimer = { showSleepTimerDialog = true },
                onToggleLanguage = {
                    viewModel.setLanguage(if (state.language == "vi") "en" else "vi")
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 3 && openPlaylist == null) {
                ExtendedFloatingActionButton(
                    onClick = { showCreatePlaylistDialog = true },
                    containerColor = SpotifyGreen,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(s.createPlaylist, fontWeight = FontWeight.Bold) }
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpotifyBlack)
                    .navigationBarsPadding()
            ) {
                state.currentTrack?.let { current ->
                    FloatingMiniPlayerBar(
                        track = current,
                        state = state,
                        onOpenFullPlayer = { showFullPlayer = true },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipPrevious = { viewModel.skipPrevious() },
                        onSkipNext = { viewModel.skipNext() },
                        onCycleRepeat = { viewModel.cycleRepeatMode() }
                    )
                }

                NavigationBar(
                    containerColor = SpotifyBlack,
                    tonalElevation = 0.dp
                ) {
                    val navItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SpotifyGreen,
                        selectedTextColor = SpotifyGreen,
                        unselectedIconColor = SpotifyTextMuted,
                        unselectedTextColor = SpotifyTextMuted,
                        indicatorColor = Color.Transparent
                    )

                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = s.navLocal) },
                        label = { Text(s.navLocal, maxLines = 1, fontSize = 11.sp) },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Search, contentDescription = s.navExplore) },
                        label = { Text(s.navExplore, maxLines = 1, fontSize = 11.sp) },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.CloudDone, contentDescription = s.navDrive) },
                        label = { Text(s.navDrive, maxLines = 1, fontSize = 11.sp) },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = s.navPlaylist) },
                        label = { Text(s.navPlaylist, maxLines = 1, fontSize = 11.sp) },
                        colors = navItemColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Person, contentDescription = s.navProfile) },
                        label = { Text(s.navProfile, maxLines = 1, fontSize = 11.sp) },
                        colors = navItemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    // ===== TAB 0: LOCAL DEVICE MUSIC =====
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("${s.searchLocalHint} (${state.localTracks.size})") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SpotifyGreen) },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                        Icon(Icons.Default.Close, contentDescription = s.close)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp)
                        )
                        if (hasAudioPermission) {
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(onClick = { viewModel.refreshLocalTracks() }) {
                                Icon(Icons.Default.Refresh, contentDescription = s.retry, tint = SpotifyGreen)
                            }
                        }
                    }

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
                            s = s,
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
                            CircularProgressIndicator(color = SpotifyGreen)
                        }
                    } else if (filteredLocal.isEmpty()) {
                        EmptyLibraryMessage(
                            s = s,
                            isOnlineTab = false,
                            hasSearch = query.isNotEmpty()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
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
                    // ===== TAB 1: EXPLORE (MUSIC | RADIO 24/7 | PODCAST) =====
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeaderPill(
                            label = if (state.language == "en") "Music" else "Nhạc",
                            selected = exploreSubTab == 0,
                            onClick = { exploreSubTab = 0 }
                        )
                        HeaderPill(
                            label = "Radio 24/7",
                            selected = exploreSubTab == 1,
                            onClick = {
                                exploreSubTab = 1
                                if (state.radioTracks.isEmpty()) viewModel.loadRadio()
                            }
                        )
                        HeaderPill(
                            label = "Podcast",
                            selected = exploreSubTab == 2,
                            onClick = {
                                exploreSubTab = 2
                                if (state.podcastShows.isEmpty()) viewModel.searchPodcasts("podcast việt nam")
                            }
                        )
                    }

                    if (exploreSubTab == 1) {
                        RadioSectionContent(
                            language = state.language,
                            activeCategory = state.radioCategory,
                            stations = state.radioTracks,
                            isLoading = state.isLoadingRadio,
                            currentTrackId = state.currentTrack?.id,
                            isPlaying = state.isPlaying,
                            onSelectCategory = { viewModel.loadRadio(it) },
                            onPlayStation = { idx -> viewModel.playFromList(state.radioTracks, idx) },
                            onAddToPlaylist = { track -> trackToAddToPlaylist = track }
                        )
                    } else if (exploreSubTab == 2) {
                        PodcastSectionContent(
                            language = state.language,
                            query = state.podcastQuery,
                            shows = state.podcastShows,
                            selectedShow = state.selectedPodcast,
                            episodes = state.podcastEpisodes,
                            isLoading = state.isLoadingPodcasts,
                            currentTrackId = state.currentTrack?.id,
                            isPlaying = state.isPlaying,
                            onQueryChange = { viewModel.updatePodcastQuery(it) },
                            onSearch = { viewModel.searchPodcasts(it) },
                            onOpenShow = { viewModel.openPodcastShow(it) },
                            onCloseShow = { viewModel.closePodcastShow() },
                            onPlayEpisode = { idx -> viewModel.playFromList(state.podcastEpisodes, idx) }
                        )
                    } else {
                    OutlinedTextField(
                        value = state.audiusQuery,
                        onValueChange = { viewModel.updateAudiusQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text(s.searchOnlineHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SpotifyGreen) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.audiusQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            viewModel.loadTrendingAudius()
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = s.close)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.searchAudius()
                                    }
                                ) {
                                    Text(s.searchBtn, fontWeight = FontWeight.Bold, color = SpotifyGreen)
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
                        shape = RoundedCornerShape(24.dp)
                    )

                    if (state.searchSuggestions.isNotEmpty()) {
                        SearchSuggestionsCard(
                            s = s,
                            suggestions = state.searchSuggestions,
                            onSelect = { suggestion ->
                                focusManager.clearFocus()
                                viewModel.searchAudius(suggestion.queryText)
                            },
                            onDismiss = { viewModel.clearSuggestions() }
                        )
                    }

                    val topics = if (state.language == "en") QUICK_ONLINE_TOPICS_EN else QUICK_ONLINE_TOPICS_VI

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = state.onlyFullOnline,
                                onClick = { viewModel.toggleOnlyFullOnline() },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SpotifyGreen,
                                    selectedLabelColor = Color.Black,
                                    containerColor = SpotifyChipBg,
                                    labelColor = Color.White
                                ),
                                border = null,
                                shape = RoundedCornerShape(20.dp),
                                label = { Text(s.onlyFullChip, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                        items(topics) { (label, keyword) ->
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
                                    selectedContainerColor = SpotifyGreen,
                                    selectedLabelColor = Color.Black,
                                    containerColor = SpotifyChipBg,
                                    labelColor = Color.White
                                ),
                                border = null,
                                shape = RoundedCornerShape(20.dp),
                                label = { Text(label) }
                            )
                        }
                    }

                    when {
                        state.isLoadingAudius -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = SpotifyGreen)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = s.loadingOnline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SpotifyTextMuted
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
                                        text = state.audiusError ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SpotifyTextMuted,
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
                                        shape = RoundedCornerShape(24.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SpotifyGreen,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Text(s.retry, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        else -> {
                            val displayedOnline = remember(state.audiusTracks, state.onlyFullOnline) {
                                if (state.onlyFullOnline) {
                                    state.audiusTracks.filter { it.sourceLabel.equals("Full", ignoreCase = true) }
                                } else {
                                    state.audiusTracks
                                }
                            }
                            if (displayedOnline.isEmpty()) {
                                EmptyLibraryMessage(
                                    s = s,
                                    isOnlineTab = true,
                                    hasSearch = true
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                                ) {
                                    item {
                                        Text(
                                            text = if (state.isShowingTrending) {
                                                "${s.trendingHeader} (${displayedOnline.size})"
                                            } else {
                                                "${s.resultsFor} \"${state.audiusQuery}\" (${displayedOnline.size})"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SpotifyGreen,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                        )
                                    }

                                    itemsIndexed(
                                        items = displayedOnline,
                                        key = { _, track -> track.id }
                                    ) { index, track ->
                                        TrackRow(
                                            track = track,
                                            isCurrent = state.currentTrack?.id == track.id,
                                            isPlaying = state.currentTrack?.id == track.id && state.isPlaying,
                                            onClick = { viewModel.playFromList(displayedOnline, index) },
                                            onAddToPlaylist = { trackToAddToPlaylist = track },
                                            onDelete = null
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                2 -> {
                    // ===== TAB 2: GOOGLE DRIVE FULL STREAM (FOLDER + SINGLE FILE) =====
                    GoogleDriveMusicSection(
                        s = s,
                        tracks = state.onlineTracks,
                        savedFolderUrl = state.savedDriveFolderUrl,
                        isImporting = state.isImportingCloud,
                        currentTrackId = state.currentTrack?.id,
                        isPlaying = state.isPlaying,
                        onOpenScanFolder = { showScanFolderDialog = true },
                        onQuickSyncFolder = {
                            if (state.savedDriveFolderUrl.isNotBlank()) {
                                viewModel.syncGoogleDriveFolder(state.savedDriveFolderUrl)
                            } else {
                                showScanFolderDialog = true
                            }
                        },
                        onAddDriveTrack = { showAddOnlineDialog = true },
                        onPlayTrack = { index -> viewModel.playFromList(state.onlineTracks, index) },
                        onAddToPlaylist = { track -> trackToAddToPlaylist = track },
                        onDeleteTrack = { trackId -> viewModel.removeOnlineTrack(trackId) }
                    )
                }

                3 -> {
                    // ===== TAB 3: PLAYLISTS =====
                    if (openPlaylist != null) {
                        PlaylistDetailSection(
                            s = s,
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
                            onMoveTrack = { fromIdx, toIdx ->
                                viewModel.moveTrackInPlaylist(openPlaylist.id, fromIdx, toIdx)
                            },
                            onRemoveTrack = { trackId ->
                                viewModel.removeTrackFromPlaylist(openPlaylist.id, trackId)
                            }
                        )
                    } else {
                        PlaylistListSection(
                            s = s,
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

                4 -> {
                    // ===== TAB 4: USER PROFILE & LANGUAGE =====
                    ProfileSettingsSection(
                        s = s,
                        userName = state.userName,
                        language = state.language,
                        localCount = state.localTracks.size,
                        driveCount = state.onlineTracks.size,
                        playlistCount = state.playlists.size,
                        onSaveName = { viewModel.updateUserName(it) },
                        onSelectLanguage = { viewModel.setLanguage(it) }
                    )
                }
            }
        }
    }

    // First-open welcome name prompt
    if (state.userName.isBlank() && !welcomeDismissed) {
        WelcomeNameDialog(
            s = s,
            onDismiss = { welcomeDismissed = true },
            onSave = { name ->
                viewModel.updateUserName(name)
                welcomeDismissed = true
            }
        )
    }

    if (showAddOnlineDialog) {
        AddOnlineTrackDialog(
            s = s,
            onDismiss = { showAddOnlineDialog = false },
            onAdd = { title, artist, url ->
                viewModel.addOnlineTrack(title, artist, url)
                showAddOnlineDialog = false
            }
        )
    }

    if (showScanFolderDialog) {
        ScanDriveFolderDialog(
            s = s,
            initialUrl = state.savedDriveFolderUrl,
            onDismiss = { showScanFolderDialog = false },
            onScan = { folderUrl ->
                viewModel.syncGoogleDriveFolder(folderUrl)
                showScanFolderDialog = false
            }
        )
    }

    if (showImportJsonDialog) {
        ImportDriveJsonDialog(
            s = s,
            onDismiss = { showImportJsonDialog = false },
            onImport = { url ->
                viewModel.importDriveJsonList(url)
                showImportJsonDialog = false
            }
        )
    }

    if (showCreatePlaylistDialog) {
        PlaylistNameDialog(
            s = s,
            title = s.createPlaylistTitle,
            confirmText = s.create,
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
            s = s,
            title = s.renamePlaylistTitle,
            confirmText = s.save,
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
            s = s,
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

    if (showEqDialog) {
        EqualizerDialog(
            language = state.language,
            eqState = eqState,
            onDismiss = { showEqDialog = false },
            onToggleEnabled = { viewModel.setEqEnabled(it) },
            onSelectPreset = { viewModel.applyEqPreset(it) },
            onBandChange = { idx, db -> viewModel.setEqBand(idx, db) },
            onBassChange = { viewModel.setBassStrength(it) }
        )
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            language = state.language,
            remainingSec = state.sleepTimerRemainingSec,
            onDismiss = { showSleepTimerDialog = false },
            onSelectMinutes = { viewModel.setSleepTimer(it) }
        )
    }

    if (showFullPlayer && state.currentTrack != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFullPlayer = false },
            sheetState = sheetState,
            containerColor = SpotifyBlack,
            dragHandle = null
        ) {
            FullPlayerContent(
                s = s,
                state = state,
                isFavorite = state.currentTrack?.let { viewModel.isTrackFavorite(it.id) } == true,
                onCollapse = { showFullPlayer = false },
                onToggleFavorite = { state.currentTrack?.let { viewModel.toggleFavorite(it) } },
                onAddCurrentToPlaylist = { state.currentTrack?.let { trackToAddToPlaylist = it } },
                onOpenEq = { showEqDialog = true },
                onOpenSleepTimer = { showSleepTimerDialog = true },
                onSelectQueueIndex = { viewModel.playQueueItemAt(it) },
                onReloadLyrics = { viewModel.reloadCurrentLyrics() },
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onSkipNext = { viewModel.skipNext() },
                onSkipPrevious = { viewModel.skipPrevious() },
                onSeekTo = { viewModel.seekTo(it) },
                onVolumeChange = { viewModel.setAppVolume(it) },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeat = { viewModel.cycleRepeatMode() }
            )
        }
    }
}

@Composable
private fun SpotifyStyleTopHeader(
    userInitial: String,
    selectedTab: Int,
    language: String,
    hasSleepTimer: Boolean,
    s: AppStrings,
    onAvatarClick: () -> Unit,
    onQuickTabSelect: (Int) -> Unit,
    onOpenEq: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SpotifyBlack)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Avatar Circle in Warm Amber #F59E0B
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AccentAmber)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userInitial,
                color = Color.Black,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            item {
                HeaderPill(
                    label = s.allChip,
                    selected = selectedTab == 0,
                    onClick = { onQuickTabSelect(0) }
                )
            }
            item {
                HeaderPill(
                    label = s.navExplore,
                    selected = selectedTab == 1,
                    onClick = { onQuickTabSelect(1) }
                )
            }
            item {
                HeaderPill(
                    label = s.navDrive,
                    selected = selectedTab == 2,
                    onClick = { onQuickTabSelect(2) }
                )
            }
            item {
                HeaderPill(
                    label = s.navPlaylist,
                    selected = selectedTab == 3,
                    onClick = { onQuickTabSelect(3) }
                )
            }
            item {
                Surface(
                    color = SpotifyChipBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable(onClick = onToggleLanguage)
                ) {
                    Text(
                        text = if (language == "vi") "VN/EN" else "EN/VN",
                        color = AccentAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        IconButton(onClick = onOpenEq, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Equalizer, contentDescription = "EQ", tint = AccentViolet)
        }
        IconButton(onClick = onOpenSleepTimer, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Default.Bedtime,
                contentDescription = "Sleep Timer",
                tint = if (hasSleepTimer) AccentAmber else SpotifyTextMuted
            )
        }
    }
}

@Composable
private fun HeaderPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) AccentViolet else SpotifyChipBg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ProfileSettingsSection(
    s: AppStrings,
    userName: String,
    language: String,
    localCount: Int,
    driveCount: Int,
    playlistCount: Int,
    onSaveName: (String) -> Unit,
    onSelectLanguage: (String) -> Unit
) {
    var nameInput by remember(userName) { mutableStateOf(userName) }
    val displayName = userName.ifBlank { s.guestName }
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "S"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SpotifySurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SpotifyAvatarBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "${s.greeting},",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpotifyTextMuted
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Starmusic v2.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpotifyGreen
                    )
                }
            }
        }

        // Display Name Input Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SpotifySurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = SpotifyGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.yourNameLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = { Text(s.yourNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSaveName(nameInput) },
                    enabled = nameInput.trim().isNotEmpty(),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpotifyGreen,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.saveName, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Language Switcher Card (Tiếng Việt / English)
        Card(
            colors = CardDefaults.cardColors(containerColor = SpotifySurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = SpotifyGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.languageTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LanguageOptionButton(
                        label = "Tiếng Việt",
                        selected = language == "vi",
                        onClick = { onSelectLanguage("vi") },
                        modifier = Modifier.weight(1f)
                    )
                    LanguageOptionButton(
                        label = "English",
                        selected = language == "en",
                        onClick = { onSelectLanguage("en") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Library Stats
        Text(
            text = s.libraryStatsTitle,
            style = MaterialTheme.typography.titleSmall,
            color = SpotifyTextMuted,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(title = s.statLocal, count = localCount, modifier = Modifier.weight(1f))
            StatCard(title = s.statDrive, count = driveCount, modifier = Modifier.weight(1f))
            StatCard(title = s.statPlaylists, count = playlistCount, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LanguageOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) SpotifyGreen else SpotifyChipBg,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) Color.Black else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatCard(title: String, count: Int, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SpotifySurface),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = SpotifyGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = SpotifyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WelcomeNameDialog(
    s: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(s.welcomeTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.welcomeDesc, style = MaterialTheme.typography.bodySmall, color = SpotifyTextMuted)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.yourNameLabel) },
                    placeholder = { Text(s.yourNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(s.getStarted, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = SpotifyTextMuted)
            }
        }
    )
}

@Composable
private fun SearchSuggestionsCard(
    s: AppStrings,
    suggestions: List<SearchSuggestion>,
    onSelect: (SearchSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SpotifySurfaceElevated),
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
                    text = s.suggestionsTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SpotifyGreen
                )
                Text(
                    text = s.close,
                    style = MaterialTheme.typography.labelSmall,
                    color = SpotifyTextMuted,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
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
                        tint = if (item.isArtist) SpotifyGreen else SpotifyTextMuted,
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
                                color = SpotifyTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.NorthWest,
                        contentDescription = null,
                        tint = SpotifyTextMuted.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GoogleDriveMusicSection(
    s: AppStrings,
    tracks: List<Track>,
    savedFolderUrl: String,
    isImporting: Boolean,
    currentTrackId: String?,
    isPlaying: Boolean,
    onOpenScanFolder: () -> Unit,
    onQuickSyncFolder: () -> Unit,
    onAddDriveTrack: () -> Unit,
    onPlayTrack: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDeleteTrack: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SpotifySurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = SpotifyGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.driveCardTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (savedFolderUrl.isNotBlank()) {
                        IconButton(onClick = onQuickSyncFolder, enabled = !isImporting) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = s.syncFolderNow,
                                tint = SpotifyGreen
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.driveCardDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyTextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenScanFolder,
                        enabled = !isImporting,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpotifyGreen,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(
                                color = Color.Black,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.scanDriveFolder, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAddDriveTrack,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SpotifyGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.addDriveLink, color = SpotifyGreen, maxLines = 1)
                    }
                }
            }
        }

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = s.emptyDrive,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpotifyTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "${s.yourCloudMusic} (${tracks.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = SpotifyGreen,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                itemsIndexed(
                    items = tracks,
                    key = { _, track -> track.id }
                ) { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = currentTrackId == track.id,
                        isPlaying = currentTrackId == track.id && isPlaying,
                        onClick = { onPlayTrack(index) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        onDelete = { onDeleteTrack(track.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistListSection(
    s: AppStrings,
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
                    tint = SpotifyGreen,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = s.emptyPlaylists,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpotifyTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(playlists, key = { it.id }) { playlist ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SpotifySurface),
                shape = RoundedCornerShape(14.dp),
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(SpotifyGreenDark, Color(0xFF0E2918)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QueueMusic,
                            contentDescription = null,
                            tint = SpotifyGreen,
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
                            text = "${playlist.tracks.size} ${s.songsCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpotifyTextMuted
                        )
                    }

                    if (playlist.tracks.isNotEmpty()) {
                        IconButton(onClick = { onPlayPlaylist(playlist) }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = s.playAll,
                                tint = SpotifyGreen
                            )
                        }
                    }

                    IconButton(onClick = { onRenamePlaylist(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = s.renamePlaylistTitle,
                            tint = SpotifyTextMuted
                        )
                    }

                    IconButton(onClick = { onDeletePlaylist(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = SpotifyTextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetailSection(
    s: AppStrings,
    playlist: Playlist,
    currentTrackId: String?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onTrackClick: (Int) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onRemoveTrack: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpotifySurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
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
                    text = "${playlist.tracks.size} ${s.songsCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyTextMuted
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
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.playAll, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onShufflePlay,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = SpotifyGreen)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.shuffle, color = SpotifyGreen)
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
                    text = s.emptyPlaylistDetail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpotifyTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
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
                        onMoveUp = if (index > 0) ({ onMoveTrack(index, index - 1) }) else null,
                        onMoveDown = if (index < playlist.tracks.lastIndex) ({ onMoveTrack(index, index + 1) }) else null,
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
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    onDelete: (() -> Unit)?
) {
    val bgColor = if (isCurrent) {
        SpotifyGreen.copy(alpha = 0.12f)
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
                color = if (isCurrent) SpotifyGreen else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (track.sourceLabel.isNotBlank()) {
                    val isFull = track.sourceLabel.equals("Full", ignoreCase = true) ||
                        track.sourceLabel.equals("Drive", ignoreCase = true)
                    Surface(
                        color = if (isFull) SpotifyGreen.copy(alpha = 0.2f) else SpotifyChipBg,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = track.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFull) SpotifyGreen else SpotifyTextMuted,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isCurrent && isPlaying) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = SpotifyGreen,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (track.durationMs > 0L) {
            Text(
                text = formatDuration(track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = SpotifyTextMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (onAddToPlaylist != null) {
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = null,
                    tint = SpotifyGreen
                )
            }
        }

        if (onMoveUp != null) {
            IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Di chuyển lên",
                    tint = AccentViolet
                )
            }
        }

        if (onMoveDown != null) {
            IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Di chuyển xuống",
                    tint = AccentViolet
                )
            }
        }

        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = SpotifyTextMuted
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
        Brush.linearGradient(listOf(Color(0xFF1A3A28), Color(0xFF111111)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF262626), Color(0xFF141414)))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Default.CloudQueue else Icons.Default.MusicNote,
            contentDescription = null,
            tint = SpotifyGreen.copy(alpha = 0.85f),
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
private fun FloatingMiniPlayerBar(
    track: Track,
    state: PlayerUiState,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(onClick = onOpenFullPlayer)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackArtwork(
                    artworkUri = track.artworkUri,
                    isOnline = track.isOnline,
                    modifier = Modifier.size(42.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = SpotifyTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onSkipPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = Color.White)
                }

                if (state.isBuffering) {
                    CircularProgressIndicator(
                        color = SpotifyGreen,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.White)
                }

                IconButton(onClick = onCycleRepeat, modifier = Modifier.size(36.dp)) {
                    val repeatIcon = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Default.RepeatOne
                    } else {
                        Icons.Default.Repeat
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = null,
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) SpotifyGreen else SpotifyTextMuted
                    )
                }
            }

            val progress = if (state.durationMs > 0L) {
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = SpotifyGreen,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun FullPlayerContent(
    s: AppStrings,
    state: PlayerUiState,
    isFavorite: Boolean,
    onCollapse: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddCurrentToPlaylist: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onReloadLyrics: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    val track = state.currentTrack ?: return
    var sliderDragPosition by remember(track.id) { mutableStateOf<Float?>(null) }
    var playerTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Playing, 1 = Lyrics, 2 = Queue

    val bgGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B1D54), Color(0xFF1A233A), SpotifyBlack)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.94f)
            .background(bgGradient)
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White)
            }

            Surface(
                color = Color.Black.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    PlayerPagePill(
                        label = s.nowPlayingTab,
                        selected = playerTab == 0,
                        onClick = { playerTab = 0 }
                    )
                    PlayerPagePill(
                        label = s.lyricsTab,
                        selected = playerTab == 1,
                        onClick = { playerTab = 1 }
                    )
                    PlayerPagePill(
                        label = if (state.language == "en") "Queue" else "Hàng đợi",
                        selected = playerTab == 2,
                        onClick = { playerTab = 2 }
                    )
                }
            }

            IconButton(onClick = onAddCurrentToPlaylist) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = s.addToPlaylist,
                    tint = AccentViolet
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (playerTab) {
            0 -> {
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
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Spacer(modifier = Modifier.height(20.dp))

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
                                color = SpotifyTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onOpenEq) {
                            Icon(Icons.Default.Equalizer, contentDescription = "EQ", tint = AccentViolet)
                        }
                        IconButton(onClick = onOpenSleepTimer) {
                            Icon(
                                Icons.Default.Bedtime,
                                contentDescription = "Sleep Timer",
                                tint = if (state.sleepTimerRemainingSec != null) AccentAmber else SpotifyTextMuted
                            )
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) AccentAmber else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            1 -> {
                LyricsPageContent(
                    s = s,
                    track = track,
                    state = state,
                    onSeekTo = onSeekTo,
                    onReloadLyrics = onReloadLyrics,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }

            else -> {
                QueuePageContent(
                    language = state.language,
                    queueTracks = state.queueTracks,
                    currentTrackId = track.id,
                    onSelectIndex = onSelectQueueIndex,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }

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
                thumbColor = SpotifyGreen,
                activeTrackColor = SpotifyGreen,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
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
                color = SpotifyTextMuted
            )
            Text(
                text = formatDuration(state.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = SpotifyTextMuted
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
                    contentDescription = null,
                    tint = if (state.shuffleEnabled) SpotifyGreen else SpotifyTextMuted
                )
            }

            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = AccentViolet,
                modifier = Modifier.size(64.dp)
            ) {
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.fillMaxSize()) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onSkipNext, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null,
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
                    contentDescription = null,
                    tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) SpotifyGreen else SpotifyTextMuted
                )
            }
        }

        if (playerTab == 0) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onVolumeChange(if (state.appVolume > 0.05f) 0f else 1f) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (state.appVolume <= 0.01f) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Âm lượng",
                        tint = if (state.appVolume <= 0.01f) SpotifyTextMuted else AccentAmber
                    )
                }
                Slider(
                    value = state.appVolume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentAmber,
                        activeTrackColor = AccentAmber,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(state.appVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpotifyTextMuted,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val repeatLabel = when (state.repeatMode) {
                    Player.REPEAT_MODE_ALL -> s.repeatAll
                    Player.REPEAT_MODE_ONE -> s.repeatOne
                    else -> s.repeatOff
                }
                FilterChip(
                    selected = state.shuffleEnabled,
                    onClick = onToggleShuffle,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpotifyGreen,
                        selectedLabelColor = Color.Black,
                        containerColor = SpotifyChipBg,
                        labelColor = Color.White
                    ),
                    border = null,
                    label = { Text(if (state.shuffleEnabled) s.shuffleOn else s.shuffleOff) }
                )
                FilterChip(
                    selected = state.repeatMode != Player.REPEAT_MODE_OFF,
                    onClick = onCycleRepeat,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SpotifyGreen,
                        selectedLabelColor = Color.Black,
                        containerColor = SpotifyChipBg,
                        labelColor = Color.White
                    ),
                    border = null,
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
        color = if (selected) SpotifyGreen else Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun LyricsPageContent(
    s: AppStrings,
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
                    color = SpotifyTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onReloadLyrics) {
                Icon(Icons.Default.Refresh, contentDescription = s.reloadLyrics, tint = SpotifyGreen)
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

        when {
            state.isLoadingLyrics -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SpotifyGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = s.loadingLyrics, color = SpotifyTextMuted)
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
                                isCurrent -> SpotifyGreen
                                isPast -> Color.White.copy(alpha = 0.4f)
                                else -> Color.White.copy(alpha = 0.85f)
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
                            text = s.noLyricsFound,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpotifyTextMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(onClick = onReloadLyrics) {
                            Text(s.reloadLyrics, color = SpotifyGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistNameDialog(
    s: AppStrings,
    title: String,
    confirmText: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(s.playlistNameLabel) },
                placeholder = { Text(s.playlistNameHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = SpotifyTextMuted)
            }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    s: AppStrings,
    track: Track,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (String) -> Unit,
    onCreateAndAdd: (String) -> Unit
) {
    var newPlaylistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(s.addToPlaylist) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyGreen,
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
                                color = SpotifyChipBg,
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
                                        text = "${pl.tracks.size} ${s.songsCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SpotifyTextMuted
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
                    label = { Text(s.orCreateNewPlaylist) },
                    placeholder = { Text(s.playlistNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            if (newPlaylistName.trim().isNotEmpty()) {
                Button(
                    onClick = { onCreateAndAdd(newPlaylistName) },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
                ) {
                    Text(s.createAndAdd, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = SpotifyTextMuted)
            }
        }
    )
}

@Composable
private fun PermissionRequestCard(s: AppStrings, onGrantClick: () -> Unit) {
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
                tint = SpotifyGreen,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = s.permissionTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.permissionDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = SpotifyTextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onGrantClick,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(s.grantPermission, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyLibraryMessage(s: AppStrings, isOnlineTab: Boolean, hasSearch: Boolean) {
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
                tint = SpotifyTextMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when {
                    hasSearch -> s.emptySearch
                    isOnlineTab -> s.emptyOnline
                    else -> s.emptyLocal
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SpotifyTextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AddOnlineTrackDialog(
    s: AppStrings,
    onDismiss: () -> Unit,
    onAdd: (title: String, artist: String, url: String) -> Unit
) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }

    val detectedDriveId = remember(url) { CloudLinkHelper.extractGoogleDriveFileId(url) }
    val detectedFolderId = remember(url) { CloudLinkHelper.extractGoogleDriveFolderId(url) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(s.addDriveDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(s.driveUrlLabel) },
                    placeholder = { Text("https://drive.google.com/drive/folders/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (detectedFolderId != null) {
                    Text(
                        text = s.driveFolderDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = SpotifyGreen
                    )
                } else if (detectedDriveId != null) {
                    Text(
                        text = s.driveDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = SpotifyGreen
                    )
                }
                if (detectedFolderId == null) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(s.songTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = { Text(s.artistLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, artist, url) },
                enabled = url.trim().startsWith("http://") || url.trim().startsWith("https://"),
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(s.add, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = SpotifyTextMuted)
            }
        }
    )
}

@Composable
private fun ScanDriveFolderDialog(
    s: AppStrings,
    initialUrl: String,
    onDismiss: () -> Unit,
    onScan: (String) -> Unit
) {
    var folderUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    val validFolder = remember(folderUrl) { CloudLinkHelper.extractGoogleDriveFolderId(folderUrl) != null }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(s.scanFolderDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.scanFolderDialogDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyTextMuted
                )
                OutlinedTextField(
                    value = folderUrl,
                    onValueChange = { folderUrl = it },
                    label = { Text(s.driveFolderUrlLabel) },
                    placeholder = { Text("https://drive.google.com/drive/folders/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (validFolder) {
                    Text(
                        text = s.driveFolderDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = SpotifyGreen
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onScan(folderUrl) },
                enabled = validFolder,
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(s.scanNow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = SpotifyTextMuted)
            }
        }
    )
}

@Composable
private fun ImportDriveJsonDialog(
    s: AppStrings,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SpotifySurfaceElevated,
        title = { Text(s.importJsonTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.importJsonDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyTextMuted
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(s.importJsonUrlLabel) },
                    placeholder = { Text("https://drive.google.com/file/d/.../view") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "JSON: [{\"title\":\"Song\",\"artist\":\"Artist\",\"url\":\"Drive link\"}]",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpotifyGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(url) },
                enabled = url.trim().startsWith("http://") || url.trim().startsWith("https://"),
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black)
            ) {
                Text(s.importNow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = SpotifyTextMuted)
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
