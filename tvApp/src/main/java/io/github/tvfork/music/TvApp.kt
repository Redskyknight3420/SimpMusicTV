package io.github.tvfork.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.maxrave.common.Config
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.component.LyricsView
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.AutoGraph
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Groups
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.Insights
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.Notifications
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.ReceiptLong
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Sensors
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ListenTogetherDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NotificationDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.RadioBuilderDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.SearchViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val SpotifyGreen = Color(0xFF1ED760)
private val SpotifyBlack = Color(0xFF000000)
private val SpotifyBackground = Color(0xFF121212)
private val SpotifySurface = Color(0xFF232323)
private val SpotifySurfaceHover = Color(0xFF2A2A2A)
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
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var playlistContent by remember { mutableStateOf<Content?>(null) }
    val phoneNavController = rememberNavController()
    var phoneOpen by rememberSaveable { mutableStateOf(false) }
    var phoneStart by remember { mutableStateOf<Any>(SettingsDestination) }
    // Same gates as the phone's tabs: Analytics and Wrapped need local tracking, Mix for you a YouTube sign-in.
    val isLocalTracking by viewModel.getLocalTrackingEnabled().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val isYouTubeLoggedIn by viewModel.getYouTubeLoggedIn().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val showAnalytics = isLocalTracking == TRUE
    val showMixForYou = isYouTubeLoggedIn == TRUE


    val nowPlaying by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val controls by viewModel.controllerState.collectAsStateWithLifecycle()
    val timeline by viewModel.timeline.collectAsStateWithLifecycle()
    val screenData by viewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val queueFlow = remember(viewModel) { viewModel.getQueueDataState() }
    val queue by queueFlow.collectAsStateWithLifecycle()
    val menuFocus = remember { FocusRequester() }
    val playerFocus = remember { FocusRequester() }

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
        showNowPlaying = true
    }

    // Phone pages (album, artist, podcast, settings...) open over the TV shell through the phone's
    // own routes. Mirrors HomeContentCard: a UC id is an artist, MPSP a podcast, another browse id an album.
    val openPhonePage: (Any) -> Unit = { destination ->
        phoneStart = destination
        phoneNavController.navigate(destination)
        phoneOpen = true
    }

    val openContent: (Content) -> Unit = { content ->
        val browseId = content.browseId
        when {
            content.videoId != null -> playTrack(content.toTrack())
            browseId != null && browseId.startsWith("UC") -> openPhonePage(ArtistDestination(channelId = browseId))
            browseId != null && browseId.startsWith("MPSP") -> openPhonePage(PodcastDestination(podcastId = browseId))
            browseId != null && content.playlistId == null -> openPhonePage(AlbumDestination(browseId = browseId))
            else -> playlistContent = content
        }
    }

    val playPlaylist: (List<Track>, Int, String, String?, String?) -> Unit =
        { tracks, index, title, playlistId, continuation ->
            if (tracks.isNotEmpty() && index in tracks.indices) {
                scope.launch {
                    handler.reset()
                    handler.setQueueData(
                        QueueData.Data(
                            listTracks = ArrayList(tracks),
                            firstPlayedTrack = tracks[index],
                            playlistId = playlistId,
                            playlistName = title,
                            playlistType = PlaylistType.PLAYLIST,
                            continuation = continuation,
                        ),
                    )
                    handler.loadMediaItem(tracks[index], Config.PLAYLIST_CLICK, index)
                }
                showNowPlaying = true
            }
        }

    val send: (PlayerEvent) -> Unit = { event ->
        scope.launch { handler.onPlayerEvent(event) }
    }

    BackHandler(enabled = showNowPlaying) {
        showQueue = false
        showLyrics = false
        showNowPlaying = false
    }
    // A phone page sits over everything else; Back closes it before the TV shell's own pages.
    BackHandler(enabled = !showNowPlaying && phoneOpen) {
        if (!phoneNavController.popBackStack()) phoneOpen = false
    }
    BackHandler(enabled = !showNowPlaying && !phoneOpen && playlistContent != null) {
        playlistContent = null
    }
    BackHandler(enabled = !showNowPlaying && playlistContent == null && section != TvSection.Home) {
        section = TvSection.Home
    }

    MaterialTheme(
        colorScheme =
            darkColorScheme(
                primary = SpotifyGreen,
                onPrimary = Color.Black,
                background = SpotifyBlack,
                onBackground = Color.White,
                surface = SpotifySurface,
                onSurface = Color.White,
            ),
    ) {
        Box(Modifier.fillMaxSize().background(SpotifyBlack)) {
            when (section) {
                TvSection.Home ->
                    TvHomeScreen(
                        viewModel = homeViewModel,
                        menuFocus = menuFocus,
                        onOpenContent = openContent,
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
                        onOpenContent = openContent,
                    )
            }

            if (phoneOpen) {
                Box(Modifier.fillMaxSize().background(SpotifyBlack)) {
                    TvPhoneScreens(
                        navController = phoneNavController,
                        startDestination = phoneStart,
                    )
                }
            }

            playlistContent?.let { content ->
                TvPlaylistScreen(
                    content = content,
                    onBack = { playlistContent = null },
                    onPlayTracks = { tracks, index, continuation ->
                        playPlaylist(
                            tracks,
                            index,
                            content.title,
                            content.playEndpoint?.playlistId,
                            continuation,
                        )
                    },
                )
            }

            if (!showNowPlaying && !phoneOpen) {
                TvTopBar(
                    section = section,
                    menuFocus = menuFocus,
                    nowTitle = nowPlaying?.mediaItem?.metadata?.title.orEmpty(),
                    nowArtist = nowPlaying?.mediaItem?.metadata?.artist.orEmpty(),
                    nowArtwork = nowPlaying?.mediaItem?.metadata?.artworkUri,
                    hasNowPlaying = nowPlaying?.isNotEmpty() == true,
                    isPlaying = controls.isPlaying,
                    onSelect = {
                        playlistContent = null
                        section = it
                    },
                    onOpenNowPlaying = { showNowPlaying = true },
                    showAnalytics = showAnalytics,
                    showMixForYou = showMixForYou,
                    onOpenPhonePage = openPhonePage,
                )
            }

            if (showNowPlaying) {
                TvNowPlayingScreen(
                    title = nowPlaying?.mediaItem?.metadata?.title.orEmpty(),
                    artist = nowPlaying?.mediaItem?.metadata?.artist.orEmpty(),
                    artwork = nowPlaying?.mediaItem?.metadata?.artworkUri,
                    isPlaying = controls.isPlaying,
                    isLiked = controls.isLiked,
                    isShuffle = controls.isShuffle,
                    current = timeline.current,
                    total = timeline.total,
                    queue = queue?.data?.listTracks.orEmpty(),
                    lyricsData = screenData.lyricsData,
                    timelineFlow = viewModel.timeline,
                    showQueue = showQueue,
                    showLyrics = showLyrics,
                    playerFocus = playerFocus,
                    onBack = {
                        showQueue = false
                        showLyrics = false
                        showNowPlaying = false
                    },
                    onToggleQueue = {
                        showQueue = !showQueue
                        if (showQueue) showLyrics = false
                    },
                    onToggleLyrics = {
                        showLyrics = !showLyrics
                        if (showLyrics) showQueue = false
                    },
                    onToggleLike = { viewModel.onUIEvent(UIEvent.ToggleLike) },
                    onShuffle = { viewModel.onUIEvent(UIEvent.Shuffle) },
                    onRepeat = { viewModel.onUIEvent(UIEvent.Repeat) },
                    onSeek = { position ->
                        viewModel.onUIEvent(UIEvent.UpdateProgress(position.toFloat()))
                    },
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
private fun TvTopBar(
    section: TvSection,
    menuFocus: FocusRequester,
    nowTitle: String,
    nowArtist: String,
    nowArtwork: Any?,
    hasNowPlaying: Boolean,
    isPlaying: Boolean,
    showAnalytics: Boolean,
    showMixForYou: Boolean,
    onSelect: (TvSection) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenPhonePage: (Any) -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(SpotifyBlack)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(78.dp)
                .padding(horizontal = 40.dp),
        ) {
            if (hasNowPlaying) {
                TvNowPlayingPill(
                    title = nowTitle,
                    artist = nowArtist,
                    artwork = nowArtwork,
                    isPlaying = isPlaying,
                    onClick = onOpenNowPlaying,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
            Row(
                Modifier.align(Alignment.Center).focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvTopNavItem(
                    label = "Home",
                    selected = section == TvSection.Home,
                    modifier = Modifier.focusRequester(menuFocus),
                    icon = { Icon(SimpIcons.Home, contentDescription = null) },
                    onClick = { onSelect(TvSection.Home) },
                )
                TvTopNavItem(
                    label = "Search",
                    selected = section == TvSection.Search,
                    icon = { Icon(SimpIcons.Search, contentDescription = null) },
                    onClick = { onSelect(TvSection.Search) },
                )
                TvTopNavItem(
                    label = "Your Library",
                    selected = section == TvSection.Library,
                    icon = { Icon(SimpIcons.LibraryMusic, contentDescription = null) },
                    onClick = { onSelect(TvSection.Library) },
                )
            }
            TvProfilePill(Modifier.align(Alignment.CenterEnd))
        }
        // The rest of the phone's features, opened over the TV shell through the phone's own routes.
        // Analytics and Wrapped need local tracking; Mix for you needs a YouTube sign-in, as on the phone.
        Row(
            Modifier
                .fillMaxWidth()
                .focusGroup()
                .padding(horizontal = 40.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showMixForYou) {
                TvTopNavItem(
                    label = "Mix for you",
                    selected = false,
                    icon = { Icon(SimpIcons.AutoGraph, contentDescription = null) },
                    onClick = { onOpenPhonePage(MixForYouDestination) },
                )
            }
            if (showAnalytics) {
                TvTopNavItem(
                    label = "Analytics",
                    selected = false,
                    icon = { Icon(SimpIcons.Insights, contentDescription = null) },
                    onClick = { onOpenPhonePage(AnalyticsDestination) },
                )
                TvTopNavItem(
                    label = "Wrapped",
                    selected = false,
                    icon = { Icon(SimpIcons.ReceiptLong, contentDescription = null) },
                    onClick = { onOpenPhonePage(WrappedDestination) },
                )
            }
            TvTopNavItem(
                label = "Radio",
                selected = false,
                icon = { Icon(SimpIcons.Sensors, contentDescription = null) },
                onClick = { onOpenPhonePage(RadioBuilderDestination) },
            )
            TvTopNavItem(
                label = "Listen Together",
                selected = false,
                icon = { Icon(SimpIcons.Groups, contentDescription = null) },
                onClick = { onOpenPhonePage(ListenTogetherDestination) },
            )
            TvTopNavItem(
                label = "Notifications",
                selected = false,
                icon = { Icon(SimpIcons.Notifications, contentDescription = null) },
                onClick = { onOpenPhonePage(NotificationDestination) },
            )
            TvTopNavItem(
                label = "Settings",
                selected = false,
                icon = { Icon(SimpIcons.Settings, contentDescription = null) },
                onClick = { onOpenPhonePage(SettingsDestination) },
            )
        }
    }
}


@Composable
private fun TvNowPlayingPill(
    title: String,
    artist: String,
    artwork: Any?,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
            .width(230.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = if (focused) 0.16f else 0.10f))
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                RoundedCornerShape(8.dp),
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)),
        )
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(
                title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                artist,
                color = SpotifySubtext,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.padding(end = 12.dp).size(20.dp),
        )
    }
}

@Composable
private fun TvProfilePill(modifier: Modifier = Modifier) {
    Row(
        modifier
            .width(190.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(SpotifySurfaceHover),
            contentAlignment = Alignment.Center,
        ) {
            Icon(SimpIcons.Person, contentDescription = null, tint = SpotifySubtext, modifier = Modifier.size(18.dp))
        }
        Text("Welcome Guest", color = Color.White, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
private fun TvTopNavItem(
    label: String,
    selected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val color = if (selected || focused) Color.White else SpotifySubtext
    Row(
        modifier
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (focused) Color.White.copy(alpha = 0.10f) else Color.Transparent)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                RoundedCornerShape(8.dp),
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides color) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { icon() }
        }
        Text(
            label,
            color = color,
            fontSize = 17.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun TvHomeScreen(
    viewModel: HomeViewModel,
    menuFocus: FocusRequester,
    onOpenContent: (Content) -> Unit,
    onPlayAll: (HomeItem) -> Unit,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val heroFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(220)
        runCatching { heroFocus.requestFocus() }
    }
    val quick =
        homeItems
            .flatMap { it.contents.orEmpty() }
            .mapNotNull { it }
            .distinctBy { it.title }
            .take(8)
    val hero = quick.firstOrNull()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item {
            TvHero(
                title = hero?.title.orEmpty(),
                artwork = hero?.thumbnails?.lastOrNull()?.url,
                modifier = Modifier.focusRequester(heroFocus),
                onNavigateUp = { runCatching { menuFocus.requestFocus() } },
                onClick = { hero?.let(onOpenContent) },
            )
        }
        if (quick.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 40.dp, vertical = 18.dp)) {
                    quick.chunked(4).forEach { row ->
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            row.forEach { content ->
                                TvShortcutCard(
                                    title = content.title,
                                    artwork = content.thumbnails.lastOrNull()?.url,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenContent(content) },
                                )
                            }
                            repeat(4 - row.size) {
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
                Column(
                    Modifier.padding(horizontal = 40.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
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
                        Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = 18.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            shelf.title,
                            fontSize = 22.sp,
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
                                fontSize = 14.sp,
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
                        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 4.dp),
                    ) {
                        items(contents) { content ->
                            TvSquareCard(
                                title = content.title,
                                artwork = content.thumbnails.lastOrNull()?.url,
                                onClick = { onOpenContent(content) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvHero(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(SpotifyBackground)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
            ).onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                    onNavigateUp()
                    true
                } else {
                    false
                }
            }.clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(SpotifyBlack.copy(alpha = 0.92f), SpotifyBlack.copy(alpha = 0.15f)),
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, SpotifyBlack.copy(alpha = 0.80f)),
                    ),
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 48.dp, bottom = 26.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier.size(18.dp).clip(CircleShape).background(SpotifyGreen),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(SimpIcons.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                }
                Text("FEATURED", color = SpotifySubtext, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                title,
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun TvShortcutCard(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
            .height(74.dp)
            .clip(CoverShape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                CoverShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(62.dp).clip(RoundedCornerShape(4.dp)),
        )
        Text(
            title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TvSquareCard(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.04f else 1f, label = "squareFocus")
    Box(
        Modifier
            .width(150.dp)
            .height(150.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(CoverShape)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                CoverShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, SpotifyBlack.copy(alpha = 0.85f)),
                    ),
                ),
        )
        Text(
            title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
        )
    }
}

@Composable
private fun TvLibraryScreen(
    viewModel: HomeViewModel,
    onOpenContent: (Content) -> Unit,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    var selectedFilter by rememberSaveable { mutableStateOf("Playlists") }
    val contents =
        homeItems
            .flatMap { it.contents.orEmpty() }
            .mapNotNull { it }
            .distinctBy { it.title }
            .take(30)

    Column(Modifier.fillMaxSize().padding(top = 96.dp, start = 40.dp, end = 40.dp)) {
        Text("Your Library", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            listOf("Playlists", "Albums", "Artists", "Podcasts").forEach { filter ->
                TvFilterChip(
                    label = filter,
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                )
            }
        }
        when {
            loading && contents.isEmpty() ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }

            contents.isEmpty() ->
                Text("Nothing in your library yet", fontSize = 20.sp, color = SpotifySubtext)

            else ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    gridItems(contents) { content ->
                        TvLibraryCard(
                            title = content.title,
                            artwork = content.thumbnails.lastOrNull()?.url,
                            onClick = { onOpenContent(content) },
                        )
                    }
                }
        }
    }
}

@Composable
private fun TvFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(if (selected) Color.White else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                CircleShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun TvLibraryCard(
    title: String,
    artwork: String?,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CoverShape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                CoverShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(4.dp)),
        )
        Text(
            title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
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

    Column(Modifier.fillMaxSize().padding(top = 96.dp, start = 40.dp, end = 40.dp)) {
        Text("Search", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(29.dp))
                    .background(SpotifySurface)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text("What do you want to listen to?", color = SpotifySubtext, fontSize = 18.sp)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 19.sp),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            TvControlButton(onClick = { runSearch() }) {
                Icon(SimpIcons.Search, contentDescription = "Search")
            }
        }
        if (state.searchSongsResult.isEmpty()) {
            Text("Search songs, albums and artists", color = SpotifySubtext, fontSize = 18.sp)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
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
            .height(62.dp)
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
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(4.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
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
private fun TvPlaylistScreen(
    content: Content,
    onBack: () -> Unit,
    onPlayTracks: (List<Track>, Int, String?) -> Unit,
) {
    val songRepository: SongRepository = koinInject()
    var tracks by remember(content) { mutableStateOf<List<Track>>(emptyList()) }
    var continuation by remember(content) { mutableStateOf<String?>(null) }
    var loading by remember(content) { mutableStateOf(true) }
    val playAllFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(180)
        runCatching { playAllFocus.requestFocus() }
    }

    LaunchedEffect(content) {
        val endpoint = content.playEndpoint
        if (endpoint == null) {
            loading = false
            return@LaunchedEffect
        }
        songRepository.getRadioFromEndpoint(endpoint).collect { result ->
            when (result) {
                is Resource.Success -> {
                    tracks = result.data?.first.orEmpty()
                    continuation = result.data?.second
                    loading = false
                }

                is Resource.Error -> {
                    loading = false
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(SpotifyBlack)
            .padding(start = 40.dp, top = 96.dp, end = 40.dp, bottom = 24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TvControlButton(onClick = onBack) {
                Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
            }
            Text("Playlist", color = SpotifySubtext, fontSize = 18.sp)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            AsyncImage(
                model = content.thumbnails.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(180.dp).clip(RoundedCornerShape(4.dp)),
            )
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(
                    content.title,
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (loading) "Loading songs…" else "${tracks.size} songs",
                    color = SpotifySubtext,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Button(
                    onClick = {
                        if (tracks.isNotEmpty()) onPlayTracks(tracks, 0, continuation)
                    },
                    modifier = Modifier.padding(top = 16.dp).focusRequester(playAllFocus),
                ) {
                    Text("Play all")
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        when {
            loading ->
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }

            tracks.isEmpty() ->
                Text("This playlist has no songs to show", color = SpotifySubtext, fontSize = 18.sp)

            else ->
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(tracks) { index, track ->
                        TvTrackRow(
                            title = track.title,
                            artist = track.artists?.joinToString { it.name }.orEmpty(),
                            artwork = track.thumbnails?.lastOrNull()?.url,
                            onClick = { onPlayTracks(tracks, index, continuation) },
                        )
                    }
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
    isLiked: Boolean,
    isShuffle: Boolean,
    current: Long,
    total: Long,
    queue: List<Track>,
    lyricsData: NowPlayingScreenData.LyricsData?,
    timelineFlow: StateFlow<TimeLine>,
    showQueue: Boolean,
    showLyrics: Boolean,
    playerFocus: FocusRequester,
    onBack: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleLike: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onQueueItem: (Int) -> Unit,
) {
    BackHandler(enabled = showQueue) { onToggleQueue() }
    BackHandler(enabled = showLyrics) { onToggleLyrics() }
    LaunchedEffect(Unit) {
        delay(160)
        runCatching { playerFocus.requestFocus() }
    }

    Row(Modifier.fillMaxSize().background(SpotifyBlack)) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 48.dp, vertical = 24.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvControlButton(onClick = onBack) {
                    Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
                }
                Text("SimpMusic", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                AsyncImage(
                    model = artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(176.dp).clip(RoundedCornerShape(4.dp)),
                )
                Column(Modifier.padding(bottom = 8.dp)) {
                    Text(
                        "PLAYING FROM YOUR LIBRARY",
                        color = SpotifySubtext,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        title,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        artist.uppercase(),
                        color = SpotifySubtext,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            TvSeekBar(
                current = current,
                total = total,
                onSeek = onSeek,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatTime(current), color = SpotifySubtext, fontSize = 12.sp)
                Text(formatTime(total), color = SpotifySubtext, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvControlButton(onClick = onToggleLike) {
                    Icon(
                        if (isLiked) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                        contentDescription = "Like",
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier
                        .height(58.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A1A1A))
                        .focusGroup()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TvControlButton(onClick = onShuffle, size = 42.dp) {
                        Icon(
                            SimpIcons.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffle) SpotifyGreen else Color.White,
                        )
                    }
                    TvControlButton(onClick = onPrevious, size = 42.dp) {
                        Icon(SimpIcons.SkipPrevious, contentDescription = "Previous")
                    }
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .focusRequester(playerFocus)
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.Black,
                        )
                    }
                    TvControlButton(onClick = onNext, size = 42.dp) {
                        Icon(SimpIcons.SkipNext, contentDescription = "Next")
                    }
                    TvControlButton(onClick = onRepeat, size = 42.dp) {
                        Icon(SimpIcons.Repeat, contentDescription = "Repeat")
                    }
                }
                Spacer(Modifier.weight(1f))
                TvControlButton(onClick = onToggleQueue) {
                    Icon(SimpIcons.QueueMusic, contentDescription = "Queue")
                }
                TvControlButton(onClick = onToggleLyrics) {
                    Icon(SimpIcons.Lyrics, contentDescription = "Lyrics")
                }
            }
            Spacer(Modifier.weight(1f))
        }

        if (showQueue || showLyrics) {
            Column(
                Modifier
                    .width(380.dp)
                    .fillMaxHeight()
                    .background(SpotifyBackground)
                    .padding(20.dp),
            ) {
                if (showQueue) {
                    Text("Next in queue", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (queue.isEmpty()) {
                        Text("Your queue is empty", color = SpotifySubtext, fontSize = 16.sp)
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
                } else {
                    Text("Lyrics", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (lyricsData == null) {
                        Text("No lyrics for this song", color = SpotifySubtext, fontSize = 16.sp)
                    } else {
                        LyricsView(
                            lyricsData = lyricsData,
                            timeLine = timelineFlow,
                            onLineClick = { position -> onSeek(position.toLong()) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            showScrollShadows = false,
                            backgroundColor = SpotifyBackground,
                        )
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
            .height(58.dp)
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
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                artist,
                color = SpotifySubtext,
                fontSize = 12.sp,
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
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "controlFocus")
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(CircleShape)
            .background(if (focused) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides Color.White) {
            content()
        }
    }
}

@Composable
private fun TvSeekBar(
    current: Long,
    total: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val fraction =
        if (total > 0L) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Box(
        modifier
            .height(30.dp)
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.DirectionLeft -> {
                            onSeek((current - SEEK_STEP_MS).coerceAtLeast(0L))
                            true
                        }

                        Key.DirectionRight -> {
                            onSeek((current + SEEK_STEP_MS).coerceAtMost(total.coerceAtLeast(0L)))
                            true
                        }

                        else -> false
                    }
                }
            }.focusable(),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (focused) 5.dp else 3.dp)
                .background(if (focused) Color.White.copy(alpha = 0.35f) else SpotifyLine),
        ) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color.White))
        }
    }
}

private const val SEEK_STEP_MS = 10_000L

@Composable
private fun TvProgress(
    current: Long,
    total: Long,
    modifier: Modifier = Modifier,
) {
    val fraction =
        if (total > 0L) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Box(modifier.background(SpotifyLine)) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color.White))
    }
}

private fun formatTime(milliseconds: Long): String {
    if (milliseconds <= 0L) return "0:00"
    val seconds = milliseconds / 1000L
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
