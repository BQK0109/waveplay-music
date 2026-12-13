package com.waveplay.music.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.waveplay.music.BuildConfig
import com.waveplay.music.data.AppUpdateInfo
import com.waveplay.music.data.CloudLinkHelper
import com.waveplay.music.data.SearchSuggestion
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import com.waveplay.music.ui.theme.ALL_APP_THEMES
import com.waveplay.music.ui.theme.AccentAmber
import com.waveplay.music.ui.theme.AccentViolet
import com.waveplay.music.ui.theme.LocalAppPalette
import com.waveplay.music.ui.theme.paletteFor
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

private val QUICK_ONLINE_TOPICS_ZH = listOf(
    "热门" to "",
    "华语" to "华语流行",
    "抒情" to "抒情歌曲",
    "说唱" to "rap",
    "欧美" to "us uk pop",
    "韩语" to "kpop",
    "轻音乐" to "lofi chill",
    "电音" to "edm"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WavePlayApp(viewModel: MusicViewModel) {
    val state by viewModel.uiState.collectAsState()
    val eqState by viewModel.eqState.collectAsState()
    val p = LocalAppPalette.current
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
    var showPickTracksForPlaylist by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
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

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.saveUserAvatar(uri)
        }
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
        state.userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = p.bg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpotifyStyleTopHeader(
                userInitial = userInitial,
                avatarPath = state.avatarPath,
                selectedTab = selectedTab,
                language = state.language,
                hasSleepTimer = state.sleepTimerRemainingSec != null,
                s = s,
                onAvatarClick = { selectedTab = 4 },
                onQuickTabSelect = { selectedTab = it },
                onOpenEq = { showEqDialog = true },
                onOpenSleepTimer = { showSleepTimerDialog = true },
                onToggleLanguage = {
                    val nextLang = when (state.language) {
                        "vi" -> "en"
                        "en" -> "zh"
                        else -> "vi"
                    }
                    viewModel.setLanguage(nextLang)
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 3 && openPlaylist == null) {
                ExtendedFloatingActionButton(
                    onClick = { showCreatePlaylistDialog = true },
                    containerColor = p.accent,
                    contentColor = p.onAccent,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(s.createPlaylist, fontWeight = FontWeight.Bold) }
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(p.bg)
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
                    containerColor = p.bg,
                    tonalElevation = 0.dp
                ) {
                    val navItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = p.accent,
                        selectedTextColor = p.accent,
                        unselectedIconColor = p.textSecondary,
                        unselectedTextColor = p.textSecondary,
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
                            label = when (state.language) {
                                "en" -> "Music"
                                "zh" -> "音乐"
                                else -> "Nhạc"
                            },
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
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = p.accent) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.audiusQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            focusManager.clearFocus()
                                            viewModel.loadTrendingAudius()
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = s.close, tint = p.textSecondary)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.searchAudius()
                                    }
                                ) {
                                    Text(s.searchBtn, fontWeight = FontWeight.Bold, color = p.accent)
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

                    val topics = when (state.language) {
                        "en" -> QUICK_ONLINE_TOPICS_EN
                        "zh" -> QUICK_ONLINE_TOPICS_ZH
                        else -> QUICK_ONLINE_TOPICS_VI
                    }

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
                                    selectedContainerColor = p.accent,
                                    selectedLabelColor = p.onAccent,
                                    containerColor = p.chipBg,
                                    labelColor = p.textPrimary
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
                                    selectedContainerColor = p.accent,
                                    selectedLabelColor = p.onAccent,
                                    containerColor = p.chipBg,
                                    labelColor = p.textPrimary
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
                                    CircularProgressIndicator(color = p.accent)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = s.loadingOnline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = p.textSecondary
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
                                        color = p.textSecondary,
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
                                            containerColor = p.accent,
                                            contentColor = p.onAccent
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
                                            color = p.accent,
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
                            onAddSongsClick = { showPickTracksForPlaylist = true },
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
                    // ===== TAB 4: USER PROFILE, THEME & LANGUAGE =====
                    ProfileSettingsSection(
                        s = s,
                        userName = state.userName,
                        avatarPath = state.avatarPath,
                        language = state.language,
                        themeId = state.themeId,
                        edgeLightEnabled = state.edgeLightEnabled,
                        edgeLightSpeed = state.edgeLightSpeed,
                        edgeLightThickness = state.edgeLightThickness,
                        localCount = state.localTracks.size,
                        driveCount = state.onlineTracks.size,
                        playlistCount = state.playlists.size,
                        isCheckingUpdate = state.isCheckingUpdate,
                        onPickAvatar = { avatarPickerLauncher.launch("image/*") },
                        onSaveName = { viewModel.updateUserName(it) },
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onSelectTheme = { viewModel.setTheme(it) },
                        onEdgeLightEnabledChange = { viewModel.setEdgeLightEnabled(it) },
                        onEdgeLightSpeedChange = { viewModel.setEdgeLightSpeed(it) },
                        onEdgeLightThicknessChange = { viewModel.setEdgeLightThickness(it) },
                        onCheckUpdate = { viewModel.checkForUpdates(silent = false) }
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

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            language = state.language,
            currentSpeed = state.playbackSpeed,
            onDismiss = { showSpeedDialog = false },
            onSelectSpeed = { viewModel.setPlaybackSpeed(it) }
        )
    }

    state.availableUpdate?.let { update ->
        UpdateAvailableDialog(
            language = state.language,
            update = update,
            isDownloading = state.isDownloadingUpdate,
            progress = state.updateDownloadProgress,
            onDismiss = { viewModel.dismissUpdateDialog() },
            onInstallNow = { viewModel.downloadAndInstallUpdate() }
        )
    }

    if (showPickTracksForPlaylist && openPlaylist != null) {
        val allLibraryTracks = remember(state.onlineTracks, state.localTracks) {
            state.onlineTracks + state.localTracks
        }
        PickTracksForPlaylistDialog(
            language = state.language,
            playlist = openPlaylist,
            availableTracks = allLibraryTracks,
            onDismiss = { showPickTracksForPlaylist = false },
            onToggleTrack = { track, alreadyIn ->
                if (alreadyIn) {
                    viewModel.removeTrackFromPlaylist(openPlaylist.id, track.id)
                } else {
                    viewModel.addTrackToPlaylist(openPlaylist.id, track)
                }
            }
        )
    }

    BackHandler(enabled = showFullPlayer) {
        showFullPlayer = false
    }

    if (showFullPlayer && state.currentTrack != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(p.bg)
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
                onOpenSpeed = { showSpeedDialog = true },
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

    // Single glowing comet beam hugging the outer phone display bezel
    AnimatedMusicEdgeBorder(
        isPlaying = state.isPlaying && state.edgeLightEnabled,
        speedMultiplier = state.edgeLightSpeed,
        thicknessDp = state.edgeLightThickness,
        modifier = Modifier.matchParentSize()
    )
    }
}

@Composable
private fun AnimatedMusicEdgeBorder(
    isPlaying: Boolean,
    speedMultiplier: Float,
    thicknessDp: Float,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    val alpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "edgeBorderAlpha"
    )
    if (alpha <= 0.01f) return

    val durationMs = (3600f / speedMultiplier.coerceIn(0.5f, 2.5f)).toInt().coerceIn(900, 8000)

    key(durationMs) {
        val infiniteTransition = rememberInfiniteTransition(label = "edgeBorderSpin")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "edgeBorderAngle"
        )

        val beamColors = remember(p.id) {
            intArrayOf(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb(),
                p.accent.copy(alpha = 0.25f).toArgb(),
                p.accent.toArgb(),
                p.accentSecondary.toArgb(),
                Color.Transparent.toArgb()
            )
        }
        val beamStops = remember {
            floatArrayOf(0f, 0.72f, 0.84f, 0.94f, 0.985f, 1f)
        }

        Canvas(modifier = modifier) {
            val strokeOuter = thicknessDp.coerceIn(2f, 8f).dp.toPx()
            val strokeGlow = (thicknessDp.coerceIn(2f, 8f) * 2.4f).dp.toPx()
            val radius = 36.dp.toPx()

            val shader = android.graphics.SweepGradient(center.x, center.y, beamColors, beamStops).apply {
                val matrix = android.graphics.Matrix()
                matrix.setRotate(angle, center.x, center.y)
                setLocalMatrix(matrix)
            }
            val brush = ShaderBrush(shader)

            drawRoundRect(
                brush = brush,
                topLeft = Offset(strokeGlow / 2f, strokeGlow / 2f),
                size = Size(size.width - strokeGlow, size.height - strokeGlow),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = strokeGlow),
                alpha = alpha * 0.35f
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(strokeOuter / 2f, strokeOuter / 2f),
                size = Size(size.width - strokeOuter, size.height - strokeOuter),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = strokeOuter),
                alpha = alpha * 0.95f
            )
        }
    }
}

@Composable
private fun SpotifyStyleTopHeader(
    userInitial: String,
    avatarPath: String,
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
    val p = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(p.bg)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(p.accentSecondary)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userInitial,
                color = if (p.isLight) Color.White else Color.Black,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
            if (avatarPath.isNotBlank() && File(avatarPath).exists()) {
                AsyncImage(
                    model = File(avatarPath),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
                    color = p.chipBg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable(onClick = onToggleLanguage)
                ) {
                    Text(
                        text = when (language) {
                            "en" -> "EN"
                            "zh" -> "中文"
                            else -> "VN"
                        },
                        color = p.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        IconButton(onClick = onOpenEq, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Equalizer, contentDescription = "EQ", tint = p.accent)
        }
        IconButton(onClick = onOpenSleepTimer, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Default.Bedtime,
                contentDescription = "Sleep Timer",
                tint = if (hasSleepTimer) p.accentSecondary else p.textSecondary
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
    val p = LocalAppPalette.current
    Surface(
        color = if (selected) p.accent else p.chipBg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) p.onAccent else p.textPrimary,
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
    avatarPath: String,
    language: String,
    themeId: String,
    edgeLightEnabled: Boolean,
    edgeLightSpeed: Float,
    edgeLightThickness: Float,
    localCount: Int,
    driveCount: Int,
    playlistCount: Int,
    isCheckingUpdate: Boolean,
    onPickAvatar: () -> Unit,
    onSaveName: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onEdgeLightEnabledChange: (Boolean) -> Unit,
    onEdgeLightSpeedChange: (Float) -> Unit,
    onEdgeLightThicknessChange: (Float) -> Unit,
    onCheckUpdate: () -> Unit
) {
    val p = LocalAppPalette.current
    var nameInput by remember(userName) { mutableStateOf(userName) }
    val displayName = userName.ifBlank { s.guestName }
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "M"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = p.surface),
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
                        .size(68.dp)
                        .clickable(onClick = onPickAvatar),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(p.accentSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (p.isLight) Color.White else Color.Black
                        )
                        if (avatarPath.isNotBlank() && File(avatarPath).exists()) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = "User Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(p.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Change Avatar",
                            tint = p.onAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${s.greeting},",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Moon Tune v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (language) {
                            "en" -> "Tap avatar to upload photo"
                            "zh" -> "点击头像上传照片"
                            else -> "Chạm vào ảnh để đổi ảnh đại diện"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }
                var showEditNameDialog by remember { mutableStateOf(false) }
                Surface(
                    color = p.accent.copy(alpha = 0.16f),
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    IconButton(onClick = {
                        nameInput = userName
                        showEditNameDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = s.yourNameLabel,
                            tint = p.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (showEditNameDialog) {
                    AlertDialog(
                        onDismissRequest = { showEditNameDialog = false },
                        containerColor = p.elevated,
                        shape = RoundedCornerShape(24.dp),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(p.accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = p.accent)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = s.yourNameLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = p.textPrimary,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        },
                        text = {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                placeholder = { Text(s.yourNameHint) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    onSaveName(nameInput)
                                    showEditNameDialog = false
                                },
                                enabled = nameInput.trim().isNotEmpty(),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                            ) {
                                Text(s.saveName, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showEditNameDialog = false }) {
                                Text(s.cancel, color = p.textSecondary)
                            }
                        }
                    )
                }
            }
        }

        // Check for Updates Card
        OutlinedButton(
            onClick = onCheckUpdate,
            enabled = !isCheckingUpdate,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isCheckingUpdate) {
                CircularProgressIndicator(
                    color = p.accent,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (language) {
                    "en" -> "Check for Updates (v${BuildConfig.VERSION_NAME})"
                    "zh" -> "检查更新 (v${BuildConfig.VERSION_NAME})"
                    else -> "Kiểm tra cập nhật mới (v${BuildConfig.VERSION_NAME})"
                },
                color = p.accent,
                fontWeight = FontWeight.Bold
            )
        }

        // 9-Theme Collapsible Dropdown Selector Card
        var themeDropdownExpanded by remember { mutableStateOf(false) }
        val activeTheme = paletteFor(themeId)
        Card(
            colors = CardDefaults.cardColors(containerColor = p.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = p.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.themeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary
                        )
                    }
                    Surface(
                        color = p.chipBg,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${ALL_APP_THEMES.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Compact dropdown trigger showing only the active theme
                Surface(
                    color = p.accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { themeDropdownExpanded = !themeDropdownExpanded }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(activeTheme.bg)
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(activeTheme.accent)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (language) {
                                    "en" -> activeTheme.nameEn
                                    "zh" -> activeTheme.nameZh
                                    else -> activeTheme.nameVi
                                },
                                fontWeight = FontWeight.Bold,
                                color = p.accent,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = when (language) {
                                    "en" -> activeTheme.descEn
                                    "zh" -> activeTheme.descZh
                                    else -> activeTheme.descVi
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary
                            )
                        }
                        Icon(
                            imageVector = if (themeDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = p.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                if (themeDropdownExpanded) {
                    HorizontalDivider(color = p.textSecondary.copy(alpha = 0.16f))
                    ALL_APP_THEMES.forEach { theme ->
                        val selected = theme.id == themeId
                        Surface(
                            color = if (selected) p.accent.copy(alpha = 0.16f) else p.elevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectTheme(theme.id)
                                    themeDropdownExpanded = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(theme.bg)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(theme.accent)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (language) {
                                            "en" -> theme.nameEn
                                            "zh" -> theme.nameZh
                                            else -> theme.nameVi
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) p.accent else p.textPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = when (language) {
                                            "en" -> theme.descEn
                                            "zh" -> theme.descZh
                                            else -> theme.descVi
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = p.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Comet Edge Light Customization Card
        Card(
            colors = CardDefaults.cardColors(containerColor = p.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = p.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                "en" -> "Comet Edge Light"
                                "zh" -> "流星边框光效"
                                else -> "Viền ánh sáng sao băng"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary
                        )
                    }
                    Switch(
                        checked = edgeLightEnabled,
                        onCheckedChange = onEdgeLightEnabledChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = p.accent)
                    )
                }

                if (edgeLightEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (language) {
                                "en" -> "Speed"
                                "zh" -> "运行速度"
                                else -> "Tốc độ chạy"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textSecondary
                        )
                        Text(
                            text = String.format(Locale.US, "%.1fx", edgeLightSpeed),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = p.accent
                        )
                    }
                    DotSlider(
                        value = edgeLightSpeed,
                        onValueChange = onEdgeLightSpeedChange,
                        valueRange = 0.5f..2.5f,
                        accentColor = p.accent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == "en") "Thickness" else if (language == "zh") "光条粗细" else "Độ mỏng / dày viền",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textSecondary
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f dp", edgeLightThickness),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = p.accentSecondary
                        )
                    }
                    DotSlider(
                        value = edgeLightThickness,
                        onValueChange = onEdgeLightThicknessChange,
                        valueRange = 2f..8f,
                        accentColor = p.accentSecondary
                    )
                }
            }
        }

        // Language Switcher Card (Tiếng Việt / English / 中文)
        Card(
            colors = CardDefaults.cardColors(containerColor = p.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = p.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.languageTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    LanguageOptionButton(
                        label = "中文",
                        selected = language == "zh",
                        onClick = { onSelectLanguage("zh") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Feedback Email Card
        FeedbackEmailCard(
            language = language,
            userName = displayName
        )

        // Library Stats
        Text(
            text = s.libraryStatsTitle,
            style = MaterialTheme.typography.titleSmall,
            color = p.textSecondary,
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
    val p = LocalAppPalette.current
    Surface(
        color = if (selected) p.accent else p.chipBg,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) p.onAccent else p.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatCard(title: String, count: Int, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Card(
        colors = CardDefaults.cardColors(containerColor = p.surface),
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
                color = p.accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeedbackEmailCard(
    language: String,
    userName: String
) {
    val p = LocalAppPalette.current
    val context = LocalContext.current
    var feedbackText by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = p.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Email, contentDescription = null, tint = p.accent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        "en" -> "Feedback & Suggestions"
                        "zh" -> "反馈与建议"
                        else -> "Góp ý & Báo lỗi"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when (language) {
                    "en" -> "Send your feedback directly to starsky.twostepfromhell@gmail.com"
                    "zh" -> "直接发送反馈至邮箱：starsky.twostepfromhell@gmail.com"
                    else -> "Gửi góp ý trực tiếp về email: starsky.twostepfromhell@gmail.com"
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = feedbackText,
                onValueChange = { feedbackText = it },
                placeholder = {
                    Text(
                        when (language) {
                            "en" -> "Write your suggestion here..."
                            "zh" -> "请输入您的建议或反馈..."
                            else -> "Nhập nội dung góp ý của bạn..."
                        }
                    )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val subject = "[Moon Tune v${BuildConfig.VERSION_NAME}] Góp ý từ $userName"
                    val body = buildString {
                        append(feedbackText.trim())
                        append("\n\n---\nMoon Tune v${BuildConfig.VERSION_NAME} (Android)")
                    }
                    val mailUri = Uri.parse(
                        "mailto:starsky.twostepfromhell@gmail.com?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
                    )
                    val intent = Intent(Intent.ACTION_SENDTO, mailUri)
                    runCatching { context.startActivity(intent) }
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (language) {
                        "en" -> "Send Feedback Email"
                        "zh" -> "发送反馈邮件"
                        else -> "Gửi Email góp ý"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun UpdateAvailableDialog(
    language: String,
    update: AppUpdateInfo,
    isDownloading: Boolean,
    progress: Int,
    onDismiss: () -> Unit,
    onInstallNow: () -> Unit
) {
    val p = LocalAppPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = when (language) {
                    "en" -> "New Update: Moon Tune v${update.latestVersion}"
                    "zh" -> "发现新版本：Moon Tune v${update.latestVersion}"
                    else -> "Bản cập nhật mới: Moon Tune v${update.latestVersion}"
                },
                fontWeight = FontWeight.Bold,
                color = p.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = when (language) {
                        "en" -> "A new version is available. Please update for a better experience!"
                        "zh" -> "发现新版本，请立即更新以获得更好的体验！"
                        else -> "Đã có phiên bản cập nhật mới, hãy nâng cấp để có trải nghiệm tốt hơn!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary
                )
                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = p.accent
                    )
                    Text(
                        text = when (language) {
                            "en" -> "Downloading... $progress%"
                            "zh" -> "正在下载更新... $progress%"
                            else -> "Đang tải bản cập nhật... $progress%"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onInstallNow,
                enabled = !isDownloading,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(
                    text = when (language) {
                        "en" -> "Update Now"
                        "zh" -> "立即更新"
                        else -> "Cập nhật ngay"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = when (language) {
                            "en" -> "Later"
                            "zh" -> "稍后"
                            else -> "Để sau"
                        },
                        color = p.textSecondary
                    )
                }
            }
        }
    )
}

@Composable
private fun WelcomeNameDialog(
    s: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val p = LocalAppPalette.current
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = { Text(s.welcomeTitle, fontWeight = FontWeight.Bold, color = p.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.welcomeDesc, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.yourNameLabel) },
                    placeholder = { Text(s.yourNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                enabled = name.trim().isNotEmpty(),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.getStarted, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = p.textSecondary)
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
    val p = LocalAppPalette.current
    Card(
        colors = CardDefaults.cardColors(containerColor = p.elevated),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.suggestionsTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = p.accent
                )
                Text(
                    text = s.close,
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textSecondary,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            HorizontalDivider(color = p.textSecondary.copy(alpha = 0.16f))
            suggestions.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(item) }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.isArtist) Icons.Default.Person else Icons.Default.Search,
                        contentDescription = null,
                        tint = if (item.isArtist) p.accent else p.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.displayText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = p.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.subtitle.isNotBlank()) {
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.NorthWest,
                        contentDescription = null,
                        tint = p.textSecondary.copy(alpha = 0.65f),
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
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = p.surface),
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
                            tint = p.accent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.driveCardTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = p.textPrimary
                        )
                    }
                    if (savedFolderUrl.isNotBlank()) {
                        IconButton(onClick = onQuickSyncFolder, enabled = !isImporting) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = s.syncFolderNow,
                                tint = p.accent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.driveCardDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenScanFolder,
                        enabled = !isImporting,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = p.accent,
                            contentColor = p.onAccent
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(
                                color = p.onAccent,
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
                        Icon(Icons.Default.Add, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.addDriveLink, color = p.accent, maxLines = 1)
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
    onAddSongsClick: () -> Unit,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onTrackClick: (Int) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onRemoveTrack: (String) -> Unit
) {
    val p = LocalAppPalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = p.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.tracks.size} ${s.songsCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
            }
            Button(
                onClick = onAddSongsClick,
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    when (s.navProfile) {
                        "Profile" -> "Add Songs"
                        "我的" -> "添加歌曲"
                        else -> "Thêm bài"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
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
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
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
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = p.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.shuffle, color = p.accent)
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
            val density = LocalDensity.current
            val rowHeightPx = remember(density) { with(density) { 70.dp.toPx() } }
            var draggingTrackId by remember(playlist.id) { mutableStateOf<String?>(null) }
            var dragOffsetY by remember(playlist.id) { mutableStateOf(0f) }

            Text(
                text = when (s.navProfile) {
                    "Profile" -> "Hold ≡ on the right and drag up/down to reorder"
                    "我的" -> "按住右侧 ≡ 图标上下拖动以调整顺序"
                    else -> "Giữ biểu tượng ≡ ở bên phải và kéo lên/xuống để sắp xếp thứ tự"
                },
                style = MaterialTheme.typography.labelSmall,
                color = p.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(
                    items = playlist.tracks,
                    key = { _, track -> "${playlist.id}_${track.id}" }
                ) { index, track ->
                    val isDragging = draggingTrackId == track.id
                    Box(
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                                shadowElevation = if (isDragging) 12f else 0f
                            }
                            .background(
                                if (isDragging) SpotifySurfaceElevated else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTrackClick(index) }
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
                                    fontWeight = if (currentTrackId == track.id) FontWeight.Bold else FontWeight.Medium,
                                    color = if (currentTrackId == track.id) SpotifyGreen else Color.White,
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

                            IconButton(onClick = { onRemoveTrack(track.id) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    tint = SpotifyTextMuted
                                )
                            }

                            // Drag handle (≡) for smooth drag-and-drop reordering
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .pointerInput(track.id, playlist.tracks.size) {
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingTrackId = track.id
                                                dragOffsetY = 0f
                                            },
                                            onDragEnd = {
                                                draggingTrackId = null
                                                dragOffsetY = 0f
                                            },
                                            onDragCancel = {
                                                draggingTrackId = null
                                                dragOffsetY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetY += dragAmount.y
                                                val currentIndex = playlist.tracks.indexOfFirst { it.id == track.id }
                                                if (currentIndex >= 0) {
                                                    if (dragOffsetY > rowHeightPx * 0.65f && currentIndex < playlist.tracks.lastIndex) {
                                                        onMoveTrack(currentIndex, currentIndex + 1)
                                                        dragOffsetY -= rowHeightPx
                                                    } else if (dragOffsetY < -rowHeightPx * 0.65f && currentIndex > 0) {
                                                        onMoveTrack(currentIndex, currentIndex - 1)
                                                        dragOffsetY += rowHeightPx
                                                    }
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = "Kéo để sắp xếp",
                                    tint = if (isDragging) AccentAmber else AccentViolet
                                )
                            }
                        }
                    }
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
    val p = LocalAppPalette.current
    val bgColor = if (isCurrent) {
        p.accent.copy(alpha = 0.14f)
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
                color = if (isCurrent) p.accent else p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (track.sourceLabel.isNotBlank()) {
                    val isFull = track.sourceLabel.equals("Full", ignoreCase = true) ||
                        track.sourceLabel.equals("Drive", ignoreCase = true)
                    Surface(
                        color = if (isFull) p.accent.copy(alpha = 0.18f) else p.chipBg,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = track.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFull) p.accent else p.textSecondary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isCurrent && isPlaying) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = p.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else if (track.durationMs > 0L) {
            Text(
                text = formatDuration(track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = p.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (onAddToPlaylist != null) {
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = null,
                    tint = p.accent
                )
            }
        }

        if (onMoveUp != null) {
            IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Di chuyển lên",
                    tint = p.accent
                )
            }
        }

        if (onMoveDown != null) {
            IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Di chuyển xuống",
                    tint = p.accent
                )
            }
        }

        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = p.textSecondary
                )
            }
        }
    }
}

@Composable
private fun TrackArtwork(
    artworkUri: String?,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val p = LocalAppPalette.current
    val gradient = Brush.linearGradient(
        listOf(p.accent.copy(alpha = 0.35f), p.surface, p.bg)
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (isLarge) 20.dp else 10.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = p.accent.copy(alpha = 0.8f),
            modifier = Modifier.size(if (isLarge) 64.dp else 24.dp)
        )
        if (!artworkUri.isNullOrBlank()) {
            AsyncImage(
                model = artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Small sleek Cloud badge at bottom-right corner for Drive / Online tracks
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(if (isLarge) 10.dp else 3.dp)
                    .size(if (isLarge) 30.dp else 17.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "Google Drive / Online",
                    tint = p.accent,
                    modifier = Modifier.size(if (isLarge) 17.dp else 11.dp)
                )
            }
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
    val p = LocalAppPalette.current
    Surface(
        color = p.surface,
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
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onSkipPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = p.textPrimary)
                }

                if (state.isBuffering) {
                    CircularProgressIndicator(
                        color = p.accent,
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
                            tint = p.textPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = null, tint = p.textPrimary)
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
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) p.accent else p.textSecondary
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
                color = p.accent,
                trackColor = p.textSecondary.copy(alpha = 0.2f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    onOpenSpeed: () -> Unit,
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
    val p = LocalAppPalette.current
    val track = state.currentTrack ?: return
    var sliderDragPosition by remember(track.id) { mutableStateOf<Float?>(null) }
    var quickFeedbackBanner by remember { mutableStateOf<String?>(null) }
    var showVolumeSlider by remember { mutableStateOf(false) }
    var volumeInteractTick by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(quickFeedbackBanner) {
        if (quickFeedbackBanner != null) {
            delay(3000)
            quickFeedbackBanner = null
        }
    }

    LaunchedEffect(showVolumeSlider, volumeInteractTick) {
        if (showVolumeSlider) {
            delay(3000)
            showVolumeSlider = false
        }
    }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(p.playerGradientTop, p.playerGradientMid, p.bg)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        // Organic breathing & drifting ambient music aura ("loang loang theo nhạc")
        AmbientMusicAuraCanvas(
            isPlaying = state.isPlaying,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = p.textPrimary)
            }

            Surface(
                color = p.surface.copy(alpha = 0.75f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    PlayerPagePill(
                        label = s.nowPlayingTab,
                        selected = pagerState.currentPage == 0,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(0) } }
                    )
                    PlayerPagePill(
                        label = s.lyricsTab,
                        selected = pagerState.currentPage == 1,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(1) } }
                    )
                    PlayerPagePill(
                        label = when (state.language) {
                            "en" -> "Queue"
                            "zh" -> "播放列表"
                            else -> "Hàng đợi"
                        },
                        selected = pagerState.currentPage == 2,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(2) } }
                    )
                }
            }

            IconButton(onClick = onAddCurrentToPlaylist, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.PlaylistAdd,
                    contentDescription = s.addToPlaylist,
                    tint = p.accent,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Compact Volume icon at top-left (red-boxed area): expands floating slider on tap & auto-hides after 3s
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (showVolumeSlider) p.accent.copy(alpha = 0.22f) else p.surface.copy(alpha = 0.55f),
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                IconButton(
                    onClick = {
                        showVolumeSlider = !showVolumeSlider
                        volumeInteractTick++
                    }
                ) {
                    Icon(
                        imageVector = if (state.appVolume <= 0.01f) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Volume",
                        tint = if (state.appVolume <= 0.01f) p.textSecondary else p.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (showVolumeSlider) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = p.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotSlider(
                            value = state.appVolume,
                            onValueChange = {
                                onVolumeChange(it)
                                volumeInteractTick++
                            },
                            valueRange = 0f..1f,
                            accentColor = p.accent,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(state.appVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // Swipeable HorizontalPager: 0 = Playing, 1 = Lyrics, 2 = Queue
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        TrackArtwork(
                            artworkUri = track.artworkUri,
                            isOnline = track.isOnline,
                            isLarge = true,
                            modifier = Modifier
                                .fillMaxWidth(0.74f)
                                .aspectRatio(1f)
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
                                    color = p.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Playback Speed button (0.5x - 2.0x) right in the action icon row
                            Surface(
                                color = if (kotlin.math.abs(state.playbackSpeed - 1.0f) > 0.02f) {
                                    p.accent.copy(alpha = 0.22f)
                                } else {
                                    Color.Transparent
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable(onClick = onOpenSpeed)
                            ) {
                                Text(
                                    text = "${state.playbackSpeed}x",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (kotlin.math.abs(state.playbackSpeed - 1.0f) > 0.02f) p.accent else p.textSecondary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                )
                            }
                            IconButton(onClick = onOpenEq, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.Default.Equalizer, contentDescription = "EQ", tint = p.accent)
                            }
                            IconButton(onClick = onOpenSleepTimer, modifier = Modifier.size(38.dp)) {
                                Icon(
                                    Icons.Default.Bedtime,
                                    contentDescription = "Sleep Timer",
                                    tint = if (state.sleepTimerRemainingSec != null) p.accentSecondary else p.textSecondary
                                )
                            }
                            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(38.dp)) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) p.accent else p.textPrimary,
                                    modifier = Modifier.size(25.dp)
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
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    QueuePageContent(
                        language = state.language,
                        queueTracks = state.queueTracks,
                        currentTrackId = track.id,
                        onSelectIndex = onSelectQueueIndex,
                        isActivePage = pagerState.currentPage == 2,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 3-dot page indicator below pager
        Row(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { dotIndex ->
                val isSelected = pagerState.currentPage == dotIndex
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(if (isSelected) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) p.accent else p.textSecondary.copy(alpha = 0.4f))
                        .clickable { coroutineScope.launch { pagerState.animateScrollToPage(dotIndex) } }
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
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(p.accent)
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(4.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = p.accent,
                        inactiveTrackColor = p.textSecondary.copy(alpha = 0.25f)
                    ),
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp
                )
            },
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
            IconButton(
                onClick = {
                    val nextShuffle = !state.shuffleEnabled
                    onToggleShuffle()
                    quickFeedbackBanner = if (nextShuffle) s.shuffleOn else s.shuffleOff
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = null,
                    tint = if (state.shuffleEnabled) p.accent else p.textSecondary
                )
            }

            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = null,
                    tint = p.textPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = p.accent,
                modifier = Modifier.size(64.dp)
            ) {
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.fillMaxSize()) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            color = p.onAccent,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = p.onAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onSkipNext, modifier = Modifier.size(52.dp)) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null,
                    tint = p.textPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }

            IconButton(
                onClick = {
                    val nextRepeat = when (state.repeatMode) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                    onCycleRepeat()
                    quickFeedbackBanner = when (nextRepeat) {
                        Player.REPEAT_MODE_ALL -> s.repeatAll
                        Player.REPEAT_MODE_ONE -> s.repeatOne
                        else -> s.repeatOff
                    }
                }
            ) {
                val repeatIcon = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Default.RepeatOne
                } else {
                    Icons.Default.Repeat
                }
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = null,
                    tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) p.accent else p.textSecondary
                )
            }
        }

        // Auto-dismissing 3-second confirmation badge (replaces static bottom Shuffle/Repeat pills)
        Box(
            modifier = Modifier
                .height(34.dp)
                .padding(top = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            quickFeedbackBanner?.let { banner ->
                Surface(
                    color = p.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = banner,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = p.accent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun AmbientMusicAuraCanvas(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val p = LocalAppPalette.current
    val alpha by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "auraAlpha"
    )
    if (alpha <= 0.01f) return

    val infinite = rememberInfiniteTransition(label = "ambientAura")
    val phase1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auraPhase1"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraPulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx1 = w * 0.5f + kotlin.math.cos(phase1.toDouble()).toFloat() * (w * 0.24f)
        val cy1 = h * 0.34f + kotlin.math.sin(phase1.toDouble()).toFloat() * (h * 0.09f)
        val r1 = w * 0.62f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.accent.copy(alpha = 0.34f * alpha),
                    p.accent.copy(alpha = 0.12f * alpha),
                    Color.Transparent
                ),
                center = Offset(cx1, cy1),
                radius = r1
            ),
            radius = r1,
            center = Offset(cx1, cy1)
        )

        val cx2 = w * 0.5f - kotlin.math.sin(phase1.toDouble()).toFloat() * (w * 0.26f)
        val cy2 = h * 0.42f + kotlin.math.cos(phase1.toDouble()).toFloat() * (h * 0.08f)
        val r2 = w * 0.54f * (2.05f - pulse)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    p.accentSecondary.copy(alpha = 0.26f * alpha),
                    p.accentSecondary.copy(alpha = 0.08f * alpha),
                    Color.Transparent
                ),
                center = Offset(cx2, cy2),
                radius = r2
            ),
            radius = r2,
            center = Offset(cx2, cy2)
        )
    }
}

@Composable
private fun PlayerPagePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Surface(
        color = if (selected) p.accent else Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) p.onAccent else p.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistNameDialog(
    s: AppStrings,
    title: String,
    confirmText: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val p = LocalAppPalette.current
    var name by remember(initialName) { mutableStateOf(initialName) }
    val quickNames = when (s.navProfile) {
        "Profile" -> listOf("Chill Vibes", "Night Drive", "Workout", "Acoustic", "Favorites")
        "我的" -> listOf("放松时刻", "深夜驾驶", "健身燃脂", "原声吉他", "我喜欢的")
        else -> listOf("Nhạc Chill", "Đêm khuya", "Lái xe", "Tập Gym", "Yêu thích")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(p.accent, p.accentSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.playlistNameLabel) },
                    placeholder = { Text(s.playlistNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickNames) { suggestion ->
                        FilterChip(
                            selected = name.equals(suggestion, ignoreCase = true),
                            onClick = { name = suggestion },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = p.accent,
                                selectedLabelColor = p.onAccent,
                                containerColor = p.surface,
                                labelColor = p.textPrimary
                            ),
                            border = null,
                            shape = RoundedCornerShape(16.dp),
                            label = { Text(suggestion, fontSize = 12.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = p.textSecondary)
            }
        }
    )
}

@Composable
private fun PickTracksForPlaylistDialog(
    language: String,
    playlist: Playlist,
    availableTracks: List<Track>,
    onDismiss: () -> Unit,
    onToggleTrack: (Track, Boolean) -> Unit
) {
    val p = LocalAppPalette.current
    var query by remember { mutableStateOf("") }
    val existingIds = remember(playlist.tracks) { playlist.tracks.map { it.id }.toSet() }
    val filtered = remember(availableTracks, query) {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) availableTracks
        else availableTracks.filter {
            it.title.lowercase(Locale.getDefault()).contains(q) ||
                it.artist.lowercase(Locale.getDefault()).contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = when (language) {
                    "en" -> "Add songs to \"${playlist.name}\""
                    "zh" -> "添加歌曲到 \"${playlist.name}\""
                    else -> "Thêm bài vào \"${playlist.name}\""
                },
                fontWeight = FontWeight.Bold,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            when (language) {
                                "en" -> "Search songs..."
                                "zh" -> "搜索歌曲..."
                                else -> "Tìm nhanh bài hát..."
                            }
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = p.accent) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (filtered.isEmpty()) {
                    Text(
                        text = when (language) {
                            "en" -> "No songs available."
                            "zh" -> "暂无可添加的歌曲。"
                            else -> "Chưa có bài hát nào để thêm."
                        },
                        color = p.textSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtered, key = { it.id }) { track ->
                            val isAdded = track.id in existingIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isAdded) p.accent.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable { onToggleTrack(track, isAdded) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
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
                                        color = if (isAdded) p.accent else p.textPrimary,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artist,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = null,
                                    tint = if (isAdded) p.accent else p.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(
                    when (language) {
                        "en" -> "Done"
                        "zh" -> "完成"
                        else -> "Xong"
                    },
                    fontWeight = FontWeight.Bold
                )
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
    val p = LocalAppPalette.current
    var newPlaylistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrackArtwork(
                    artworkUri = track.artworkUri,
                    isOnline = track.isOnline,
                    modifier = Modifier.size(46.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.addToPlaylist,
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (playlists.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        playlists.forEach { pl ->
                            Surface(
                                color = p.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPlaylist(pl.id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.QueueMusic,
                                            contentDescription = null,
                                            tint = p.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = pl.name,
                                            fontWeight = FontWeight.SemiBold,
                                            color = p.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${pl.tracks.size} ${s.songsCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textSecondary
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        color = p.textSecondary.copy(alpha = 0.2f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text(s.orCreateNewPlaylist) },
                    placeholder = { Text(s.playlistNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            if (newPlaylistName.trim().isNotEmpty()) {
                Button(
                    onClick = { onCreateAndAdd(newPlaylistName) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) {
                    Text(s.createAndAdd, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = p.textSecondary)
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
    val p = LocalAppPalette.current
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }

    val detectedDriveId = remember(url) { CloudLinkHelper.extractGoogleDriveFileId(url) }
    val detectedFolderId = remember(url) { CloudLinkHelper.extractGoogleDriveFolderId(url) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.addDriveDialogTitle,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(s.driveUrlLabel) },
                    placeholder = { Text("https://drive.google.com/drive/folders/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (detectedFolderId != null) {
                    Text(
                        text = s.driveFolderDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent
                    )
                } else if (detectedDriveId != null) {
                    Text(
                        text = s.driveDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent
                    )
                }
                if (detectedFolderId == null) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(s.songTitleLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = { Text(s.artistLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title, artist, url) },
                enabled = url.trim().startsWith("http://") || url.trim().startsWith("https://"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.add, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = p.textSecondary)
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
    val p = LocalAppPalette.current
    var folderUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    val validFolder = remember(folderUrl) { CloudLinkHelper.extractGoogleDriveFolderId(folderUrl) != null }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.scanFolderDialogTitle,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.scanFolderDialogDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
                OutlinedTextField(
                    value = folderUrl,
                    onValueChange = { folderUrl = it },
                    label = { Text(s.driveFolderUrlLabel) },
                    placeholder = { Text("https://drive.google.com/drive/folders/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (validFolder) {
                    Text(
                        text = s.driveFolderDetected,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.accent
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onScan(folderUrl) },
                enabled = validFolder,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.scanNow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = p.textSecondary)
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
    val p = LocalAppPalette.current
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.importJsonTitle,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.importJsonDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(s.importJsonUrlLabel) },
                    placeholder = { Text("https://drive.google.com/file/d/.../view") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "JSON: [{\"title\":\"Song\",\"artist\":\"Artist\",\"url\":\"Drive link\"}]",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.accent
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(url) },
                enabled = url.trim().startsWith("http://") || url.trim().startsWith("https://"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.importNow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = p.textSecondary)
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
