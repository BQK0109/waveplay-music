package com.waveplay.music.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.waveplay.music.data.PodcastShow
import com.waveplay.music.model.Track
import com.waveplay.music.service.AudioEffectsManager
import com.waveplay.music.service.EqState
import com.waveplay.music.ui.theme.AccentAmber
import com.waveplay.music.ui.theme.AccentViolet
import com.waveplay.music.ui.theme.AccentVioletDark
import com.waveplay.music.ui.theme.LocalAppPalette
import com.waveplay.music.ui.theme.MidnightChipBg
import com.waveplay.music.ui.theme.MidnightElevated
import com.waveplay.music.ui.theme.MidnightSurface
import com.waveplay.music.ui.theme.TextPrimary
import com.waveplay.music.ui.theme.TextSecondary

private val RADIO_CATEGORIES_VI = listOf(
    "vn" to "Radio Việt Nam",
    "lofi" to "Lo-fi Đêm",
    "chill" to "Chillout",
    "jazz" to "Jazz Đêm",
    "acoustic" to "Acoustic",
    "pop" to "US-UK Pop"
)

private val RADIO_CATEGORIES_EN = listOf(
    "vn" to "Vietnam Radio",
    "lofi" to "Night Lo-fi",
    "chill" to "Chillout",
    "jazz" to "Night Jazz",
    "acoustic" to "Acoustic",
    "pop" to "Global Pop"
)

private val RADIO_CATEGORIES_ZH = listOf(
    "vn" to "热门电台",
    "lofi" to "深夜轻音",
    "chill" to "舒缓放松",
    "jazz" to "夜间爵士",
    "acoustic" to "原声吉他",
    "pop" to "全球流行"
)

private val PODCAST_TOPICS_VI = listOf(
    "Podcast Việt" to "podcast việt nam",
    "Chữa lành" to "chữa lành tâm hồn",
    "Đêm khuya" to "kể chuyện đêm khuya",
    "Kinh doanh" to "kinh doanh khởi nghiệp",
    "Tiếng Anh" to "learn english podcast"
)

private val PODCAST_TOPICS_EN = listOf(
    "Vietnam" to "podcast việt nam",
    "Mindfulness" to "mindfulness chill",
    "Stories" to "bedtime stories",
    "Tech" to "technology podcast",
    "English" to "learn english podcast"
)

private val PODCAST_TOPICS_ZH = listOf(
    "华语播客" to "中文播客",
    "治愈放松" to "治愈 冥想",
    "睡前故事" to "睡前故事",
    "科技资讯" to "科技 播客",
    "学英语" to "learn english podcast"
)

@Composable
fun RadioSectionContent(
    language: String,
    activeCategory: String,
    stations: List<Track>,
    isLoading: Boolean,
    currentTrackId: String?,
    isPlaying: Boolean,
    onSelectCategory: (String) -> Unit,
    onPlayStation: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    val categories = when (language) {
        "en" -> RADIO_CATEGORIES_EN
        "zh" -> RADIO_CATEGORIES_ZH
        else -> RADIO_CATEGORIES_VI
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, label) ->
                val selected = activeCategory == key
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(key) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentAmber,
                        selectedLabelColor = Color.Black,
                        containerColor = MidnightChipBg,
                        labelColor = TextPrimary
                    ),
                    border = null,
                    shape = RoundedCornerShape(20.dp),
                    label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) }
                )
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentAmber)
                }
            }

            stations.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Radio, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = when (language) {
                                "en" -> "No radio stations loaded."
                                "zh" -> "暂无可用的电台频道。"
                                else -> "Chưa tải được kênh Radio."
                            },
                            color = TextSecondary
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    itemsIndexed(stations, key = { _, t -> t.id }) { index, station ->
                        val isCurrent = currentTrackId == station.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isCurrent) AccentViolet.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { onPlayStation(index) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(AccentVioletDark, MidnightSurface))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Radio, contentDescription = null, tint = AccentAmber)
                                if (!station.artworkUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = station.artworkUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.title,
                                    color = if (isCurrent) AccentViolet else TextPrimary,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = AccentAmber.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "LIVE",
                                            color = AccentAmber,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = station.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isCurrent && isPlaying) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = AccentAmber)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PodcastSectionContent(
    language: String,
    query: String,
    shows: List<PodcastShow>,
    selectedShow: PodcastShow?,
    episodes: List<Track>,
    isLoading: Boolean,
    currentTrackId: String?,
    isPlaying: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: (String?) -> Unit,
    onOpenShow: (PodcastShow) -> Unit,
    onCloseShow: () -> Unit,
    onPlayEpisode: (Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val topics = when (language) {
        "en" -> PODCAST_TOPICS_EN
        "zh" -> PODCAST_TOPICS_ZH
        else -> PODCAST_TOPICS_VI
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (selectedShow != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightSurface)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCloseShow) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedShow.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedShow.author,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentViolet)
                }
            } else if (episodes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = when (language) {
                            "en" -> "No episodes found in this feed."
                            "zh" -> "未找到任何播客节目。"
                            else -> "Không tìm thấy tập phát nào."
                        },
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
                ) {
                    itemsIndexed(episodes, key = { _, ep -> ep.id }) { index, ep ->
                        val isCurrent = currentTrackId == ep.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isCurrent) AccentViolet.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { onPlayEpisode(index) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MidnightSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Podcasts, contentDescription = null, tint = AccentViolet)
                                if (!ep.artworkUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ep.artworkUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ep.title,
                                    color = if (isCurrent) AccentViolet else TextPrimary,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (ep.durationMs > 0L) {
                                        "${ep.durationMs / 60_000} min · Full Podcast"
                                    } else {
                                        "Full Podcast"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentAmber
                                )
                            }
                            if (isCurrent && isPlaying) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = AccentViolet)
                            }
                        }
                    }
                }
            }
            return
        }

        // Podcast Search Bar + Topics
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            placeholder = {
                Text(
                    when (language) {
                        "en" -> "Search full free podcasts..."
                        "zh" -> "搜索免费播客..."
                        else -> "Tìm kênh Podcast miễn phí..."
                    }
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LocalAppPalette.current.accent) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = null)
                        }
                    }
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            onSearch(null)
                        }
                    ) {
                        Text(
                            when (language) {
                                "en" -> "Go"
                                "zh" -> "搜索"
                                else -> "Tìm"
                            },
                            color = LocalAppPalette.current.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    onSearch(null)
                }
            ),
            shape = RoundedCornerShape(24.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(topics) { (label, kw) ->
                FilterChip(
                    selected = query.equals(kw, ignoreCase = true),
                    onClick = {
                        focusManager.clearFocus()
                        onSearch(kw)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentViolet,
                        selectedLabelColor = Color.White,
                        containerColor = MidnightChipBg,
                        labelColor = TextPrimary
                    ),
                    border = null,
                    shape = RoundedCornerShape(20.dp),
                    label = { Text(label) }
                )
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentViolet)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shows, key = { it.id }) { show ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MidnightSurface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenShow(show) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MidnightChipBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Podcasts, contentDescription = null, tint = AccentViolet)
                                if (!show.artworkUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = show.artworkUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = show.title,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = show.author,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
fun EqualizerDialog(
    language: String,
    eqState: EqState,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (String) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onBassChange: (Int) -> Unit
) {
    val p = LocalAppPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Equalizer, contentDescription = null, tint = p.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            "en" -> "Equalizer & Bass"
                            "zh" -> "均衡器与低音"
                            else -> "Bộ chỉnh âm EQ"
                        },
                        fontWeight = FontWeight.Bold,
                        color = p.textPrimary
                    )
                }
                Switch(
                    checked = eqState.enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(checkedTrackColor = p.accent)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AudioEffectsManager.PRESETS) { preset ->
                        val selected = eqState.activePresetId == preset.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPreset(preset.id) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = p.accent,
                                selectedLabelColor = p.onAccent,
                                containerColor = p.surface,
                                labelColor = p.textPrimary
                            ),
                            border = null,
                            label = {
                                Text(
                                    text = if (language == "en") preset.labelEn else preset.labelVi,
                                    fontSize = 12.sp
                                )
                            }
                        )
                    }
                }

                HorizontalDivider(color = p.textSecondary.copy(alpha = 0.16f))

                AudioEffectsManager.BAND_LABELS.forEachIndexed { idx, freq ->
                    val level = eqState.bandsDb.getOrElse(idx) { 0 }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(freq, style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
                            Text(
                                text = "${if (level > 0) "+" else ""}$level dB",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DotSlider(
                            value = level.toFloat(),
                            onValueChange = { onBandChange(idx, it.toInt()) },
                            valueRange = -10f..10f,
                            enabled = eqState.enabled,
                            accentColor = p.accent
                        )
                    }
                }

                HorizontalDivider(color = p.textSecondary.copy(alpha = 0.16f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (language) {
                            "en" -> "Bass Boost"
                            "zh" -> "低音增强"
                            else -> "Tăng âm trầm (Bass)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = p.textPrimary
                    )
                    Text(
                        text = "${eqState.bassStrength / 10}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.accentSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                DotSlider(
                    value = eqState.bassStrength.toFloat(),
                    onValueChange = { onBassChange(it.toInt()) },
                    valueRange = 0f..1000f,
                    enabled = eqState.enabled,
                    accentColor = p.accentSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        "en" -> "Done"
                        "zh" -> "完成"
                        else -> "Xong"
                    },
                    color = p.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DotSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val p = LocalAppPalette.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        enabled = enabled,
        thumb = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (enabled) accentColor else p.textSecondary)
            )
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(4.dp),
                colors = SliderDefaults.colors(
                    activeTrackColor = accentColor,
                    inactiveTrackColor = p.textSecondary.copy(alpha = 0.25f)
                ),
                drawStopIndicator = null,
                thumbTrackGapSize = 0.dp
            )
        },
        modifier = modifier
    )
}

private val SYMMETRIC_SPEED_STEPS = listOf(
    -3.0f to 0.50f,
    -2.5f to 0.58f,
    -2.0f to 0.67f,
    -1.5f to 0.75f,
    -1.0f to 0.83f,
    -0.5f to 0.92f,
    0.0f to 1.00f,
    0.5f to 1.25f,
    1.0f to 1.50f,
    1.5f to 1.75f,
    2.0f to 2.00f,
    2.5f to 2.50f,
    3.0f to 3.00f
)

@Composable
fun PlaybackSpeedDialog(
    language: String,
    currentSpeed: Float,
    onDismiss: () -> Unit,
    onSelectSpeed: (Float) -> Unit
) {
    val p = LocalAppPalette.current
    val currentStepIndex = SYMMETRIC_SPEED_STEPS.indices.minByOrNull { idx ->
        kotlin.math.abs(SYMMETRIC_SPEED_STEPS[idx].second - currentSpeed)
    } ?: 6
    val (activeLevel, activeRealSpeed) = SYMMETRIC_SPEED_STEPS[currentStepIndex]

    val activeLevelLabel = when {
        activeLevel == 0f -> "0"
        activeLevel > 0f -> "+${"%.1f".format(java.util.Locale.US, activeLevel)}"
        else -> "${"%.1f".format(java.util.Locale.US, activeLevel)}"
    }
    val realSpeedText = "${"%.2f".format(java.util.Locale.US, activeRealSpeed).trimEnd('0').trimEnd('.')}x"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = p.accent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        "en" -> "Playback Speed"
                        "zh" -> "播放倍速"
                        else -> "Tốc độ phát bài hát"
                    },
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Current level badge
                Surface(
                    color = p.accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = activeLevelLabel,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = p.accent
                        )
                        Text(
                            text = when {
                                activeLevel == 0f && language == "en" -> "• Normal ($realSpeedText)"
                                activeLevel == 0f && language == "zh" -> "• 正常 ($realSpeedText)"
                                activeLevel == 0f -> "• Bình thường ($realSpeedText)"
                                activeLevel < 0f && language == "en" -> "• Slower ($realSpeedText)"
                                activeLevel < 0f && language == "zh" -> "• 放慢 ($realSpeedText)"
                                activeLevel < 0f -> "• Chậm hơn ($realSpeedText)"
                                language == "en" -> "• Faster ($realSpeedText)"
                                language == "zh" -> "• 加快 ($realSpeedText)"
                                else -> "• Nhanh hơn ($realSpeedText)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textPrimary
                        )
                    }
                }

                // Direction labels: Slow <- 0 -> Fast
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (language) {
                            "en" -> "← Slower"
                            "zh" -> "← 慢速"
                            else -> "← Chậm dần"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = p.accent
                    )
                    Text(
                        text = when (language) {
                            "en" -> "Faster →"
                            "zh" -> "快速 →"
                            else -> "Nhanh dần →"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = p.textSecondary
                    )
                }

                // Smooth symmetric DotSlider across the 13 steps (index 0..12)
                DotSlider(
                    value = currentStepIndex.toFloat(),
                    onValueChange = { raw ->
                        val snapped = kotlin.math.round(raw).toInt().coerceIn(0, SYMMETRIC_SPEED_STEPS.lastIndex)
                        onSelectSpeed(SYMMETRIC_SPEED_STEPS[snapped].second)
                    },
                    valueRange = 0f..SYMMETRIC_SPEED_STEPS.lastIndex.toFloat(),
                    accentColor = p.accent,
                    modifier = Modifier.fillMaxWidth()
                )

                // Symmetric clickable tick bar: 3.0 2.5 2.0 1.5 1.0 0.5 [0] 0.5 1.0 1.5 2.0 2.5 3.0
                val tickListState = rememberLazyListState(
                    initialFirstVisibleItemIndex = (currentStepIndex - 2).coerceIn(0, SYMMETRIC_SPEED_STEPS.lastIndex)
                )
                LaunchedEffect(currentStepIndex) {
                    tickListState.animateScrollToItem(
                        index = (currentStepIndex - 2).coerceIn(0, SYMMETRIC_SPEED_STEPS.lastIndex)
                    )
                }

                LazyRow(
                    state = tickListState,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(SYMMETRIC_SPEED_STEPS) { idx, (level, realSpeed) ->
                        val selected = idx == currentStepIndex
                        val tickLabel = if (level == 0f) "0" else "%.1f".format(java.util.Locale.US, kotlin.math.abs(level))
                        Surface(
                            color = if (selected) p.accent else p.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(44.dp)
                                .clickable { onSelectSpeed(realSpeed) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = tickLabel,
                                    color = if (selected) p.onAccent else if (level == 0f) p.accent else p.textPrimary,
                                    fontWeight = if (selected || level == 0f) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = when (language) {
                        "en" -> "Done"
                        "zh" -> "完成"
                        else -> "Xong"
                    },
                    color = p.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            if (activeLevel != 0f) {
                TextButton(onClick = { onSelectSpeed(1.0f) }) {
                    Text(
                        text = when (language) {
                            "en" -> "Reset 0"
                            "zh" -> "重置为 0"
                            else -> "Về 0 (1.0x)"
                        },
                        color = p.textSecondary
                    )
                }
            }
        }
    )
}

@Composable
fun SleepTimerDialog(
    language: String,
    remainingSec: Int?,
    onDismiss: () -> Unit,
    onSelectMinutes: (Int) -> Unit
) {
    val p = LocalAppPalette.current
    val options = listOf(0, 10, 15, 30, 45, 60)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.elevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bedtime, contentDescription = null, tint = p.accent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        "en" -> "Sleep Timer"
                        "zh" -> "睡眠定时"
                        else -> "Hẹn giờ tắt nhạc"
                    },
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (remainingSec != null && remainingSec > 0) {
                    val m = remainingSec / 60
                    val s = remainingSec % 60
                    Text(
                        text = when (language) {
                            "en" -> "Stopping in %d:%02d".format(m, s)
                            "zh" -> "将在 %d:%02d 后暂停".format(m, s)
                            else -> "Sẽ tạm dừng sau %d:%02d".format(m, s)
                        },
                        color = p.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                options.forEach { min ->
                    val label = when {
                        min == 0 -> when (language) {
                            "en" -> "Turn Off Timer"
                            "zh" -> "关闭定时"
                            else -> "Tắt hẹn giờ"
                        }
                        else -> when (language) {
                            "en" -> "$min minutes"
                            "zh" -> "$min 分钟"
                            else -> "$min phút"
                        }
                    }
                    Surface(
                        color = p.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectMinutes(min)
                                onDismiss()
                            }
                    ) {
                        Text(
                            text = label,
                            color = if (min == 0) p.textSecondary else p.textPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        "en" -> "Close"
                        "zh" -> "关闭"
                        else -> "Đóng"
                    },
                    color = p.textSecondary
                )
            }
        }
    )
}

@Composable
fun QueuePageContent(
    language: String,
    queueTracks: List<Track>,
    currentTrackId: String?,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isActivePage: Boolean = true
) {
    val p = LocalAppPalette.current
    if (queueTracks.isEmpty()) {
        Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                text = when (language) {
                    "en" -> "Queue is empty."
                    "zh" -> "播放列表为空。"
                    else -> "Hàng đợi phát đang trống."
                },
                color = p.textSecondary,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val currentIndex = queueTracks.indexOfFirst { it.id == currentTrackId }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (currentIndex - 3).coerceAtLeast(0)
    )

    LaunchedEffect(isActivePage, currentIndex, queueTracks.size) {
        if (isActivePage && currentIndex >= 0) {
            val viewportH = listState.layoutInfo.viewportSize.height
            if (viewportH > 200) {
                listState.animateScrollToItem(
                    index = currentIndex,
                    scrollOffset = -(viewportH / 2 - 80)
                )
            } else {
                listState.animateScrollToItem((currentIndex - 3).coerceAtLeast(0))
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(queueTracks, key = { idx, t -> "${idx}_${t.id}" }) { index, track ->
            val isCurrent = track.id == currentTrackId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isCurrent) p.accent.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelectIndex(index) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}",
                    color = if (isCurrent) p.accent else p.textSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(26.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = if (isCurrent) p.accent else p.textPrimary,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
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
                if (isCurrent) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = p.accent)
                }
            }
        }
    }
}
