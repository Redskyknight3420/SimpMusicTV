package io.github.tvfork.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.maxrave.common.Config
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.SearchViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val SpotifyGreen = Color(0xFF1DB954)
private val SpotifyBlack = Color(0xFF000000)
private val SpotifyBackground = Color(0xFF121212)
private val SpotifySurface = Color(0xFF181818)
private val SpotifySurfaceHover = Color(0xFF282828)
private val SpotifySubtext = Color(0xFFB3B3B3)
private val SpotifyLine = Color(0xFF4D4D4D)
private val CoverShape = RoundedCornerShape(8.dp)

private enum class TvSection {
    Home,
    Search,
    Library,
}

@Composable
fun TvApp(viewModel: SharedViewModel) {
    val handler: MediaPlayerHandler = koinInject()
    val homeViewModel: HomeViewModel = koinViewModel()
    val searchViewModel: SearchViewModel = koinInject()
    val scope = rememberCoroutineScope()

    var section by rememberSaveable { mutableStateOf(TvSection.Home) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }

    val nowPlaying by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val controls by viewModel.controllerState.collectAsStateWithLifecycle()
    val timeline by viewModel.timeline.collectAsStateWithLifecycle()
    val queueFlow = remember(viewModel) { viewModel.getQueueDataState() }
    val queue by queueFlow.collectAsStateWithLifecycle()

    val playTrack: (Track) -> Unit = { track ->
        scope.launch {
            handler.reset()
            handler.setQueueData(
                QueueData.Data(
                    listTracks = arrayListOf(track),
                    firstPlayedTrack = track,
                    playlistId = "RDAMVM${track.videoId}",
                    playlistName = track.title,
                    playlistType = PlaylistType.RADIO,
                ),
            )
            handler.loadMediaItem(track, Config.SONG_CLICK)
        }
    }

    val playContent: (Content) -> Unit = { content ->
        if (content.videoId != null) {
            playTrack(content.toTrack())
        } else {
            content.playEndpoint?.let { endpoint ->
                viewModel.playFromEndpoint(endpoint, content.title)
            }
        }
    }

    val send: (PlayerEvent) -> Unit = { event ->
        scope.launch { handler.onPlayerEvent(event) }
    }

    BackHandler(enabled = showNowPlaying) { showNowPlaying = false }
    BackHandler(enabled = !showNowPlaying && section != TvSection.Home) { section = TvSection.Home }

    MaterialTheme(
        colorScheme =
            darkColorScheme(
                primary = SpotifyGreen,
                onPrimary = Color.Black,
                background = SpotifyBackground,
                onBackground = Color.White,
                surface = SpotifySurface,
                onSurface = Color.White,
            ),
    ) {
        Box(Modifier.fillMaxSize().background(SpotifyBackground)) {
            Row(Modifier.fillMaxSize()) {
                TvSidebar(section = section, onSelect = { section = it })
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Box(Modifier.weight(1f)) {
                        when (section) {
                            TvSection.Home ->
                                TvHomeScreen(
                                    viewModel = homeViewModel,
                                    onPlayContent = playContent,
                                    onPlayAll = { item ->
                                        item.playAllEndpoint?.let { endpoint ->
                                            viewModel.playFromEndpoint(endpoint, item.title)
                                        }
                                    },
                                )

                            TvSection.Search ->
                                TvSearchScreen(
                                    viewModel = searchViewModel,
                                    onPlayTrack = playTrack,
                                )

                            TvSection.Library ->
                                TvLibraryScreen(
                                    viewModel = homeViewModel,
                                    onPlayContent = playContent,
                                )
                        }
                    }
                    if (nowPlaying?.isNotEmpty() == true) {
                        TvNowPlayingBar(
                            title = nowPlaying?.mediaItem?.metadata?.title.orEmpty(),
                            artist = nowPlaying?.mediaItem?.metadata?.artist.orEmpty(),
                            artwork = nowPlaying?.mediaItem?.metadata?.artworkUri,
                            isPlaying = controls.isPlaying,
                            current = timeline.current,
                            total = timeline.total,
                            onOpen = { showNowPlaying = true },
                            onPrevious = { send(PlayerEvent.Previous) },
                            onPlayPause = { send(PlayerEvent.PlayPause) },
                            onNext = { send(PlayerEvent.Next) },
                        )
                    }
                }
            }

            if (showNowPlaying) {
                TvNowPlayingScreen(
                    title = nowPlaying?.mediaItem?.metadata?.title.orEmpty(),
                    artist = nowPlaying?.mediaItem?.metadata?.artist.orEmpty(),
                    artwork = nowPlaying?.mediaItem?.metadata?.artworkUri,
                    isPlaying = controls.isPlaying,
                    current = timeline.current,
                    total = timeline.total,
                    queue = queue?.data?.listTracks.orEmpty(),
                    onBack = { showNowPlaying = false },
                    onPrevious = { send(PlayerEvent.Previous) },
                    onPlayPause = { send(PlayerEvent.PlayPause) },
                    onNext = { send(PlayerEvent.Next) },
                    onQueueItem = { index -> handler.playMediaItemInMediaSource(index) },
                )
            }
        }
    }
}

@Composable
private fun TvSidebar(
    section: TvSection,
    onSelect: (TvSection) -> Unit,
) {
    Column(
        Modifier
            .width(300.dp)
            .fillMaxHeight()
            .background(SpotifyBlack)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "SimpMusic",
            color = SpotifyGreen,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(32.dp))
        TvSidebarItem(
            label = "Home",
            selected = section == TvSection.Home,
            icon = { Icon(SimpIcons.Home, contentDescription = null) },
            onClick = { onSelect(TvSection.Home) },
        )
        TvSidebarItem(
            label = "Search",
            selected = section == TvSection.Search,
            icon = { Icon(SimpIcons.Search, contentDescription = null) },
            onClick = { onSelect(TvSection.Search) },
        )
        TvSidebarItem(
            label = "Your Library",
            selected = section == TvSection.Library,
            icon = { Icon(SimpIcons.LibraryMusic, contentDescription = null) },
            onClick = { onSelect(TvSection.Library) },
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(SpotifySurfaceHover),
                contentAlignment = Alignment.Center,
            ) {
                Icon(SimpIcons.Person, contentDescription = null, tint = SpotifySubtext)
            }
            Text("Guest", color = SpotifySubtext, fontSize = 18.sp)
        }
    }
}

@Composable
private fun TvSidebarItem(
    label: String,
    selected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.04f else 1f, label = "sidebarFocus")
    val color = if (selected || focused) Color.White else SpotifySubtext
    Row(
        Modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(RoundedCornerShape(8.dp))
            .background(if (selected || focused) SpotifySurfaceHover else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides color,
            ) {
                icon()
            }
        }
        Text(
            label,
            color = color,
            fontSize = 20.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TvHomeScreen(
    viewModel: HomeViewModel,
    onPlayContent: (Content) -> Unit,
    onPlayAll: (HomeItem) -> Unit,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val quick =
        homeItems
            .flatMap { it.contents.orEmpty() }
            .mapNotNull { it }
            .distinctBy { it.title }
            .take(6)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 48.dp, top = 40.dp, end = 48.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column {
                Text(
                    "Good evening",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "Your music, ready to play",
                    fontSize = 18.sp,
                    color = SpotifySubtext,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        if (quick.isNotEmpty()) {
            item {
                Text(
                    "Jump back in",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    quick.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            row.forEach { content ->
                                TvQuickCard(
                                    title = content.title,
                                    artwork = content.thumbnails.lastOrNull()?.url,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onPlayContent(content) },
                                )
                            }
                            repeat(3 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        if (loading && homeItems.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }
            }
        }
        if (!loading && homeItems.isEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Nothing to show yet", fontSize = 22.sp, color = SpotifySubtext)
                    Button(onClick = { viewModel.getHomeItemList() }) {
                        Text("Try again")
                    }
                }
            }
        }
        homeItems.forEach { shelf ->
            val contents = shelf.contents.orEmpty().filterNotNull()
            if (contents.isNotEmpty()) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            shelf.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (shelf.playAllEndpoint != null) {
                            Text(
                                "Play all",
                                color = SpotifySubtext,
                                fontSize = 16.sp,
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onPlayAll(shelf) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        items(contents) { content ->
                            TvCard(
                                title = content.title,
                                artwork = content.thumbnails.lastOrNull()?.url,
                                onClick = { onPlayContent(content) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvLibraryScreen(
    viewModel: HomeViewModel,
    onPlayContent: (Content) -> Unit,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val contents =
        homeItems
            .flatMap { it.contents.orEmpty() }
            .mapNotNull { it }
            .distinctBy { it.title }
            .take(30)

    Column(
        Modifier.fillMaxSize().padding(start = 48.dp, top = 40.dp, end = 48.dp),
    ) {
        Text("Your Library", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            "Playlists, albums and artists you keep",
            fontSize = 18.sp,
            color = SpotifySubtext,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
        )
        when {
            loading && contents.isEmpty() ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }

            contents.isEmpty() ->
                Text("Nothing in your library yet", fontSize = 22.sp, color = SpotifySubtext)

            else ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    gridItems(contents) { content ->
                        TvCard(
                            title = content.title,
                            artwork = content.thumbnails.lastOrNull()?.url,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onPlayContent(content) },
                        )
                    }
                }
        }
    }
}

@Composable
private fun TvSearchScreen(
    viewModel: SearchViewModel,
    onPlayTrack: (Track) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val state by viewModel.searchScreenState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    fun runSearch() {
        val text = query.trim()
        if (text.isNotEmpty()) {
            viewModel.searchSongs(text)
            focusManager.clearFocus()
        }
    }

    Column(
        Modifier.fillMaxSize().padding(start = 48.dp, top = 40.dp, end = 48.dp),
    ) {
        Text("Search", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(
            Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SpotifySurface)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text("Songs, albums or artists", color = SpotifySubtext, fontSize = 20.sp)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 22.sp),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            TvIconButton(onClick = { runSearch() }) {
                Icon(SimpIcons.Search, contentDescription = "Search")
            }
        }
        if (state.searchSongsResult.isEmpty()) {
            Text("Search YouTube Music", color = SpotifySubtext, fontSize = 20.sp)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(state.searchSongsResult) { result: SongsResult ->
                    val track = result.toTrack()
                    TvTrackRow(
                        title = track.title,
                        artist = track.artists?.joinToString { it.name }.orEmpty(),
                        artwork = track.thumbnails?.lastOrNull()?.url,
                        onClick = { onPlayTrack(track) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TvCard(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(210.dp),
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.07f else 1f, label = "cardFocus")
    Column(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(CoverShape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Color.White else Color.Transparent,
                shape = CoverShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(4.dp)),
        )
        Text(
            title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun TvQuickCard(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.03f else 1f, label = "quickFocus")
    Row(
        modifier
            .height(92.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(CoverShape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(4.dp)),
        )
        Text(
            title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TvTrackRow(
    title: String,
    artist: String,
    artwork: String?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (focused) SpotifySurfaceHover else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(4.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                artist,
                color = SpotifySubtext,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TvNowPlayingBar(
    title: String,
    artist: String,
    artwork: Any?,
    isPlaying: Boolean,
    current: Long,
    total: Long,
    onOpen: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(SpotifyBlack)) {
        TvProgress(current = current, total = total, modifier = Modifier.fillMaxWidth())
        Row(
            Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clickable(onClick = onOpen)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(4.dp)),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    artist,
                    color = SpotifySubtext,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                formatTime(current),
                color = SpotifySubtext,
                fontSize = 14.sp,
            )
            TvControlButton(onClick = onPrevious) {
                Icon(SimpIcons.SkipPrevious, contentDescription = "Previous")
            }
            TvControlButton(onClick = onPlayPause) {
                Icon(
                    if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                )
            }
            TvControlButton(onClick = onNext) {
                Icon(SimpIcons.SkipNext, contentDescription = "Next")
            }
        }
    }
}

@Composable
private fun TvNowPlayingScreen(
    title: String,
    artist: String,
    artwork: Any?,
    isPlaying: Boolean,
    current: Long,
    total: Long,
    queue: List<Track>,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onQueueItem: (Int) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B3A2A), Color(0xFF090909)),
                ),
            ).padding(horizontal = 40.dp, vertical = 28.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvControlButton(onClick = onBack) {
                    Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
                }
                Text("Now playing", color = SpotifySubtext, fontSize = 20.sp)
            }
            Row(
                Modifier.fillMaxSize().padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
            ) {
                Column(Modifier.width(430.dp)) {
                    AsyncImage(
                        model = artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(300.dp).clip(CoverShape),
                    )
                    Text(
                        title,
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                    Text(
                        artist,
                        color = SpotifySubtext,
                        fontSize = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Text(
                        "Playing",
                        color = SpotifySubtext,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        TvControlButton(onClick = onPrevious) {
                            Icon(SimpIcons.SkipPrevious, contentDescription = "Previous")
                        }
                        TvControlButton(onClick = onPlayPause, size = 72.dp) {
                            Icon(
                                if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                            )
                        }
                        TvControlButton(onClick = onNext) {
                            Icon(SimpIcons.SkipNext, contentDescription = "Next")
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${formatTime(current)} / ${formatTime(total)}",
                            color = SpotifySubtext,
                            fontSize = 15.sp,
                        )
                    }
                    Box(Modifier.fillMaxWidth().padding(top = 20.dp)) {
                        TvProgress(current = current, total = total, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        "Next in queue",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (queue.isEmpty()) {
                        Text("Your queue is empty", color = SpotifySubtext, fontSize = 18.sp)
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            itemsIndexed(queue) { index, track ->
                                TvQueueRow(
                                    title = track.title,
                                    artist = track.artists?.joinToString { it.name }.orEmpty(),
                                    artwork = track.thumbnails?.lastOrNull()?.url,
                                    onClick = { onQueueItem(index) },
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
private fun TvQueueRow(
    title: String,
    artist: String,
    artwork: String?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (focused) SpotifySurfaceHover else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(4.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                artist,
                color = SpotifySubtext,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TvControlButton(
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 52.dp,
    content: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "controlFocus")
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(CircleShape)
            .background(if (focused) SpotifySurfaceHover else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides Color.White,
        ) {
            content()
        }
    }
}

@Composable
private fun TvIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides Color.White,
        ) {
            content()
        }
    }
}

@Composable
private fun TvProgress(
    current: Long,
    total: Long,
    modifier: Modifier = Modifier,
) {
    val fraction =
        if (total > 0L) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Box(modifier.height(4.dp).background(SpotifyLine)) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color.White))
    }
}

private fun formatTime(milliseconds: Long): String {
    if (milliseconds <= 0L) return "0:00"
    val seconds = milliseconds / 1000L
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
