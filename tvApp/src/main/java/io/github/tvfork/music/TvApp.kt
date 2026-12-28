package io.github.tvfork.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.maxrave.common.Config
import com.maxrave.common.VIDEO_QUALITY
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.videos.VideosResult
import com.maxrave.domain.data.model.streams.TimeLine
import com.maxrave.domain.data.model.streams.YouTubeWatchEndpoint
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.PlayerEvent
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.AlbumRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.expect.ui.MediaPlayerViewWithSubtitle
import com.maxrave.simpmusic.expect.ui.PlayOnTvRequest
import com.maxrave.simpmusic.expect.ui.PlatformWebView
import com.maxrave.simpmusic.expect.ui.createWebViewCookieManager
import com.maxrave.simpmusic.expect.ui.rememberWebViewState
import com.maxrave.simpmusic.ui.component.LyricsView
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.CheckCircle
import com.maxrave.simpmusic.ui.icon.DarkMode
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.HighQuality
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Logout
import com.maxrave.simpmusic.ui.icon.Lyrics
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Repeat
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.Shuffle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.icon.Speed
import com.maxrave.simpmusic.ui.icon.Tune
import com.maxrave.simpmusic.expect.openUrl
import com.maxrave.simpmusic.extension.findActivity
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.NowPlayingScreenData
import com.maxrave.simpmusic.viewModel.SearchViewModel
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.utils.SessionGuard
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.UIEvent
import com.maxrave.simpmusic.ui.screen.login.WELCOME_ACCOUNT_NAME_KEY
import com.maxrave.simpmusic.ui.screen.login.WELCOME_ACCOUNT_THUMB_KEY
import com.maxrave.simpmusic.ui.screen.login.WELCOME_SEEN_KEY
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

// The colours every page is drawn with, as snapshot state rather than constants: the theme is a
// setting of the TV, and one picked there has to repaint the whole shell at once instead of waiting
// for the next launch. The names stay the ones every page already draws with; the colours are the ones
// the main theme holds, so the first frame is already painted in it.
private var SpotifyGreen by mutableStateOf(Color(0xFFFF0000))
private var SpotifyBlack by mutableStateOf(Color(0xFF0F0F0F))
private var SpotifyBackground by mutableStateOf(Color(0xFF0F0F0F))
private var SpotifySurface by mutableStateOf(Color(0xFF212121))
private var SpotifySurfaceHover by mutableStateOf(Color(0xFF303030))
private var SpotifySubtext by mutableStateOf(Color(0xFFAAAAAA))
private var SpotifyLine by mutableStateOf(Color(0xFF717171))
private val CoverShape = RoundedCornerShape(8.dp)

/** One theme of the TV: what Settings lists it as, and the seven colours it repaints the shell in. */
private data class TvTheme(
    val id: String,
    val name: String,
    val accent: Color,
    val black: Color,
    val background: Color,
    val surface: Color,
    val surfaceHover: Color,
    val subtext: Color,
    val line: Color,
)

/**
 * The themes the TV offers. Every one of them is dark: the screen is watched across a room, and a light
 * page at night is the one thing a TV app must not put on it.
 */
private val TvThemes =
    listOf(
        TvTheme(
            // YouTube Music's own TV palette: its red mark on YouTube's dark background, with the
            // raised surface and the grey line the app uses for everything below the fold.
            id = "youtube",
            name = "YouTube Music",
            accent = Color(0xFFFF0000),
            black = Color(0xFF0F0F0F),
            background = Color(0xFF0F0F0F),
            surface = Color(0xFF212121),
            surfaceHover = Color(0xFF303030),
            subtext = Color(0xFFAAAAAA),
            line = Color(0xFF717171),
        ),
        TvTheme(
            id = "midnight",
            name = "Midnight",
            accent = Color(0xFF4C8DFF),
            black = Color(0xFF04070F),
            background = Color(0xFF0A1120),
            surface = Color(0xFF141C2C),
            surfaceHover = Color(0xFF1B2437),
            subtext = Color(0xFF9BA9C4),
            line = Color(0xFF2A3852),
        ),
        TvTheme(
            id = "sunset",
            name = "Sunset",
            accent = Color(0xFFFFB020),
            black = Color(0xFF0B0704),
            background = Color(0xFF17100A),
            surface = Color(0xFF241A10),
            surfaceHover = Color(0xFF2E2216),
            subtext = Color(0xFFC8B29A),
            line = Color(0xFF4A3826),
        ),
        TvTheme(
            id = "rose",
            name = "Rose",
            accent = Color(0xFFFF4D8D),
            black = Color(0xFF0C0409),
            background = Color(0xFF150A10),
            surface = Color(0xFF25131B),
            surfaceHover = Color(0xFF2F1A23),
            subtext = Color(0xFFC7A6B2),
            line = Color(0xFF4C2836),
        ),
        TvTheme(
            id = "ocean",
            name = "Ocean",
            accent = Color(0xFF22D3C5),
            black = Color(0xFF020D0D),
            background = Color(0xFF051817),
            surface = Color(0xFF0A2523),
            surfaceHover = Color(0xFF0E2F2C),
            subtext = Color(0xFF8FB8B4),
            line = Color(0xFF1B3E3B),
        ),
        TvTheme(
            id = "mono",
            name = "Mono",
            accent = Color(0xFFF2F2F2),
            black = Color(0xFF000000),
            background = Color(0xFF0E0E0E),
            surface = Color(0xFF1C1C1C),
            surfaceHover = Color(0xFF262626),
            subtext = Color(0xFF9E9E9E),
            line = Color(0xFF383838),
        ),
    )

// The main theme is YouTube Music's own: a TV left on an older build stored "green", and the fallback
// of [tvTheme] lands that on the first theme, which is this one now.
private const val TV_THEME_DEFAULT = "youtube"

/** The theme stored under [id], or the default one when the TV holds an id no build offers. */
private fun tvTheme(id: String?): TvTheme = TvThemes.firstOrNull { it.id == id } ?: TvThemes.first()

/**
 * Paints the shell in [id]'s colours. It runs once the stored theme is read and again when a new one is
 * picked, and the seven colours above are state, so every page reads them again as it draws.
 */
private fun applyTvTheme(id: String?) {
    val theme = tvTheme(id)
    SpotifyGreen = theme.accent
    SpotifyBlack = theme.black
    SpotifyBackground = theme.background
    SpotifySurface = theme.surface
    SpotifySurfaceHover = theme.surfaceHover
    SpotifySubtext = theme.subtext
    SpotifyLine = theme.line
}

// The splash: held at least this long so it never flashes for a fraction of a second, and never
// longer than the cap — a Home that never answers must not leave the logo on screen forever. Both
// are short: the page under it is drawn the moment Home's first response lands.
private const val SPLASH_MIN_MS = 700L
private const val SPLASH_MAX_MS = 6_000L
private const val SPLASH_POLL_MS = 120L
private const val SPLASH_FADE_MS = 420

// How long the splash waits before it says the load is a slow one. A splash that only spins after
// this long has stopped telling a slow network from an app that has gone nowhere.
private const val SPLASH_SLOW_MS = 3_000L

// A handed-over song ("Play on TV") waits this long for the queue to say how long the song is before
// its position is written; one whose length never arrives plays from the start instead of hanging.
private const val PLAY_ON_TV_SEEK_WAIT_MS = 10_000L
private const val PLAY_ON_TV_POLL_MS = 200L

// What the TV itself shows, under keys of its own: the phone's settings screen is not the TV's, and
// every row here is one of these — a switch the TV reads, not a list of the phone's options.
private const val TV_GLASS_BACKDROP_KEY = "tv_glass_backdrop"
private const val TV_NOW_PLAYING_PILL_KEY = "tv_now_playing_pill"
private const val TV_MATCH_FRAME_RATE_KEY = "tv_match_frame_rate"

// The podcasts page: YouTube Music's own discovery page for the country, and the only page that
// lists the shows popular there — YouTube's chart carries a podcast shelf in the US alone.
private const val TV_PODCASTS_PAGE = "FEmusic_podcasts"

// The account's own library, one YouTube page per chip. Each answers for the signed-in account
// with a grid of what is in its library: its playlists, its liked albums, the artists it follows,
// and its shows. The signed-out page lists the country instead, from the chart and the podcasts
// page above.
private const val TV_LIBRARY_PLAYLISTS_PAGE = "FEmusic_liked_playlists"
private const val TV_LIBRARY_ALBUMS_PAGE = "FEmusic_liked_albums"
private const val TV_LIBRARY_ARTISTS_PAGE = "FEmusic_library_corpus_artists"
private const val TV_LIBRARY_PODCASTS_PAGE = "FEmusic_library_non_music_audio_list"

// The theme the TV is drawn in: read at launch so the pages come back in the colours they were left in.
private const val TV_THEME_KEY = "tv_theme"

/**
 * The first WebView under [view], or null. The sign-in page is an Android View living inside the
 * Compose tree, and that View is what has to take the system focus for the remote to reach it.
 */
private fun findWebView(view: android.view.View): android.webkit.WebView? {
    if (view is android.webkit.WebView) return view
    if (view is android.view.ViewGroup) {
        for (index in 0 until view.childCount) {
            findWebView(view.getChildAt(index))?.let { return it }
        }
    }
    return null
}

/**
 * The page a card opens: what its header says, and the playlist the queue behind it is built
 * from. [playlistId] is the id YouTube takes for that queue — a chart card's "VL…" browse id, or
 * the "OLAK…" playlist an album's play button points at.
 */
private data class TvPlaylistRef(
    val title: String,
    val artwork: String?,
    val playlistId: String,
)

/** One artist of the search results: their page, and what its header says before it is read. */
private data class TvArtistRef(
    val id: String,
    val name: String,
    val artwork: String?,
)

/** One album of the search results or of an artist's page, and the sleeve its page opens with. */
private data class TvAlbumRef(
    val id: String,
    val title: String,
    val artwork: String?,
)

/**
 * One card of the signed-out library: a chart playlist or top artist of the country, an album it
 * released there, or a show from its podcasts page.
 *
 * [playlistId] is a playlist the card opens a page for; [browseId] is an artist's channel ("UC…")
 * or a podcast show ("MPSPP…"), whose songs or episodes are played when the card is pressed.
 */
private data class TvLibraryCardItem(
    val title: String,
    val artwork: String?,
    val playlistId: String? = null,
    val browseId: String? = null,
)

/** An artist's card carries its channel, not a playlist: it is played, not opened. */
private fun TvLibraryCardItem.isArtist(): Boolean = playlistId == null && browseId?.startsWith("UC") == true

/** The playlist a podcast show's "MPSPP…" page plays its episodes from. */
private fun podcastPlaylistId(showId: String): String = "P" + showId.drop(5)

/** A card for [this] Home row: its playlist page, an artist's channel, or a podcast show. */
private fun Content.toLibraryCard(): TvLibraryCardItem? {
    val id = playEndpoint?.playlistId ?: playlistId ?: browseId ?: return null
    return when {
        // An artist's channel and a show's page carry no playlist of their own, so the card
        // remembers which page holds what it would play.
        id.startsWith("UC") -> TvLibraryCardItem(title, thumbnails.lastOrNull()?.url, browseId = id)
        id.startsWith("MPSPP") -> TvLibraryCardItem(title, thumbnails.lastOrNull()?.url, browseId = id)
        else -> TvLibraryCardItem(title, thumbnails.lastOrNull()?.url, playlistId = id)
    }
}

/**
 * A card for one item of the account's own library: a playlist, a liked album, a followed artist
 * or a podcast show. The library pages send each kind as its own browse, so the id decides which
 * page a card opens — an artist's channel and an album's sleeve are pages of their own, while a
 * playlist is the queue its own page builds.
 */
private fun Content.toLibraryCardOfAccount(): TvLibraryCardItem? {
    val artwork = thumbnails.lastOrNull()?.url
    val browse = browseId
    return when {
        browse == null -> playlistId?.let { TvLibraryCardItem(title, artwork, playlistId = it) }
        browse.startsWith("UC") -> TvLibraryCardItem(title, artwork, browseId = browse)
        browse.startsWith("MPRE") -> TvLibraryCardItem(title, artwork, browseId = browse)
        browse.startsWith("MPSPP") -> TvLibraryCardItem(title, artwork, browseId = browse)
        else -> TvLibraryCardItem(title, artwork, playlistId = playlistId ?: browse)
    }
}

/** The playlist page a card opens; null for an artist's channel, which has no playlist. */
private fun TvLibraryCardItem.toPlaylistRef(): TvPlaylistRef? =
    when {
        playlistId != null -> TvPlaylistRef(title, artwork, playlistId)
        browseId != null && browseId.startsWith("MPSPP") ->
            TvPlaylistRef(title, artwork, podcastPlaylistId(browseId))
        else -> null
    }

private enum class TvSection {
    Home,
    Search,
    Library,
    Settings,
}

@Composable
fun TvApp(viewModel: SharedViewModel) {
    val handler: MediaPlayerHandler = koinInject()
    val homeViewModel: HomeViewModel = koinViewModel()
    // The settings of the app itself: the sign-out is this one's, the same call the phone's account
    // sheet makes, so signing out here leaves exactly the state signing out there does.
    val settingsViewModel: SettingsViewModel = koinViewModel()
    // The country YouTube answers with: charts, new releases and search are chosen for it, so this is
    // the same setting the phone's own settings screen writes.
    val country by settingsViewModel.location.collectAsStateWithLifecycle("")
    val searchViewModel: SearchViewModel = koinInject()
    val scope = rememberCoroutineScope()
    // The activity, for the one thing the shell does outside Compose: closing the app.
    val context = LocalContext.current

    var section by rememberSaveable { mutableStateOf(TvSection.Home) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var openPlaylist by remember { mutableStateOf<TvPlaylistRef?>(null) }
    // An artist's page and an album's page, over the section the way a playlist's page is: an artist
    // is opened from a search result or from a card, and an album from either of those or from the
    // artist's own page.
    var openArtist by remember { mutableStateOf<TvArtistRef?>(null) }
    var openAlbum by remember { mutableStateOf<TvAlbumRef?>(null) }

    val nowPlaying by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val controls by viewModel.controllerState.collectAsStateWithLifecycle()
    // The position is NOT read here, on the shell: its timeline moves every second the music plays, and
    // a value read at the top re-runs the whole shell that often — Home's shelves and cards included,
    // which is what made the pages feel slow while a song was on. The player page reads it itself.
    val screenData by viewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    // Whether the app is to play video instead of audio: the player page draws the picture when the
    // track IS a video and this is on. Settings › YouTube writes the same value.
    val videoMode by viewModel.getVideo.collectAsStateWithLifecycle()
    // The quality of a music video's picture, the app's own setting: the stream of the next song is
    // resolved with it, so a pick here is what the picture it opens in is made of.
    val videoQuality by settingsViewModel.videoQuality.collectAsStateWithLifecycle()
    val queueFlow = remember(viewModel) { viewModel.getQueueDataState() }
    val queue by queueFlow.collectAsStateWithLifecycle()
    val menuFocus = remember { FocusRequester() }
    val playerFocus = remember { FocusRequester() }
    // Home's scroll, kept by the shell and not by the page: Home is not composed while the player is
    // drawn over it, and a list state of its own would start again at the top on the way back.
    val homeListState = rememberLazyListState()
    // The first thing on the page on screen: the bar's own Down goes to it and nowhere else. The page
    // below the bar is what a Down from there has to reach, and left to the plain search it could find
    // nothing — the bar stays put and the page cannot be scrolled again.
    val pageFocus = remember { FocusRequester() }

    // The account last used, blank for a guest: the same value the phone app's Home header reads,
    // so the two cannot disagree about who is listening.
    val dataStoreManager: DataStoreManager = koinInject()
    // The pages the signed-out library lists are read through this one, the way Home's shelves are.
    val homeRepository: HomeRepository = koinInject()
    val accountName by dataStoreManager
        .getString(WELCOME_ACCOUNT_NAME_KEY)
        .collectAsStateWithLifecycle(initialValue = "")
    // The account's avatar, which the round profile on the account page is drawn with. The same key
        // Settings writes, so the picture is the account's own and not a placeholder.
    val accountThumbnailUrl by dataStoreManager
        .getString(WELCOME_ACCOUNT_THUMB_KEY)
        .collectAsStateWithLifecycle(initialValue = "")

    // The theme the TV is drawn in. Read at launch so the pages come back in the colours they were
    // left in, and put in place again whenever Settings picks another one.
    val themeId by dataStoreManager
        .getString(TV_THEME_KEY)
        .collectAsStateWithLifecycle(initialValue = TV_THEME_DEFAULT)
    LaunchedEffect(themeId) { applyTvTheme(themeId) }

    // The two switches of the TV's own settings. Read as DataStore values with a default of "true",
    // so a fresh install opens with both on and nothing has to be written to make them so.
    val glassBackdrop by dataStoreManager
        .getString(TV_GLASS_BACKDROP_KEY)
        .collectAsStateWithLifecycle(initialValue = TRUE)
    val nowPlayingPill by dataStoreManager
        .getString(TV_NOW_PLAYING_PILL_KEY)
        .collectAsStateWithLifecycle(initialValue = TRUE)
    // Frame-rate matching for a music video: on by default, off is a row in Settings.
    val matchFrameRate by dataStoreManager
        .getString(TV_MATCH_FRAME_RATE_KEY)
        .collectAsStateWithLifecycle(initialValue = TRUE)
    // "Who's listening?" on a first launch, and the account page the profile pill opens later.
    var showAccountPage by rememberSaveable { mutableStateOf(false) }
    var accountPageFirstRun by rememberSaveable { mutableStateOf(false) }
    // Signing in: YouTube's own page, in the app's WebView — the same login the phone app has.
    var showLogin by rememberSaveable { mutableStateOf(false) }
    // Blackout: the page goes black and the player is left running.
    var blackout by rememberSaveable { mutableStateOf(false) }
    // Leaving the app asks first. A remote's Back is one press away from the exit on Home, and a
    // press meant to step back a page closed SimpMusic instead — over a pause, with the music under
    // it, the user was left looking at the TV's own home screen.
    var showExitConfirm by rememberSaveable { mutableStateOf(false) }
    // Bumped whenever a page that had the focus closes, so the screen behind takes it back: focus
    // held by a card that is gone leaves the D-pad with nowhere to go, and Home looks frozen.
    var focusTick by remember { mutableStateOf(0) }
    // Leaving the player hands the focus back to Home: the player was drawn over it, so nothing on
    // the page behind held the focus any more, and Home came back with no highlight and no card the
    // D-pad could reach until something happened to move the focus.
    var wasPlaying by remember { mutableStateOf(false) }
    LaunchedEffect(showNowPlaying) {
        if (wasPlaying && !showNowPlaying) {
            focusTick++
            // The bar is the one thing every section shows, so it takes the focus first: Home's own
            // page then takes it back onto its first card, a moment later.
            scope.launch {
                delay(60)
                runCatching { menuFocus.requestFocus() }
            }
        }
        wasPlaying = showNowPlaying
    }
    // A playlist page was drawn over the section and took the focus with it when it closed, so the same
    // happens for it: the bar takes the focus first, then Home's own first card.
    var hadPlaylist by remember { mutableStateOf(false) }
    LaunchedEffect(openPlaylist) {
        if (hadPlaylist && openPlaylist == null) {
            focusTick++
            scope.launch {
                delay(60)
                runCatching { menuFocus.requestFocus() }
            }
        }
        hadPlaylist = openPlaylist != null
    }
    // An artist's page and an album's page are the same: each was drawn over what was under it and
    // took the focus with it when it closed, so the bar takes it back and the page under it follows.
    var hadArtist by remember { mutableStateOf(false) }
    LaunchedEffect(openArtist) {
        if (hadArtist && openArtist == null) {
            focusTick++
            scope.launch {
                delay(60)
                runCatching { menuFocus.requestFocus() }
            }
        }
        hadArtist = openArtist != null
    }
    var hadAlbum by remember { mutableStateOf(false) }
    LaunchedEffect(openAlbum) {
        if (hadAlbum && openAlbum == null) {
            focusTick++
            scope.launch {
                delay(60)
                runCatching { menuFocus.requestFocus() }
            }
        }
        hadAlbum = openAlbum != null
    }

    // The splash. Home's first response is what it waits for — that is the black screen the TV
    // showed at launch, now with the app's mark and a spinner on it.
    val splashLoading by homeViewModel.loading.collectAsStateWithLifecycle()
    val splashHomeItems by homeViewModel.homeItemList.collectAsStateWithLifecycle()
    var splashDone by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SPLASH_MIN_MS)
        var waited = SPLASH_MIN_MS
        while (waited < SPLASH_MAX_MS && splashHomeItems.isEmpty() && splashLoading) {
            delay(SPLASH_POLL_MS)
            waited += SPLASH_POLL_MS
        }
        splashDone = true
    }
    val splashAlpha by animateFloatAsState(
        targetValue = if (splashDone) 0f else 1f,
        animationSpec = tween(SPLASH_FADE_MS),
        label = "splashAlpha",
    )

    LaunchedEffect(dataStoreManager) {
        // Asked once. The flag is written the moment a choice is made, so a TV that was already
        // answered goes straight to Home — and one that never was is asked every launch until then.
        if (dataStoreManager.getString(WELCOME_SEEN_KEY).first() != TRUE) {
            accountPageFirstRun = true
            showAccountPage = true
        }
    }

    val answerAccount: (openLogin: Boolean) -> Unit = { openLogin ->
        scope.launch { dataStoreManager.putString(WELCOME_SEEN_KEY, TRUE) }
        showAccountPage = false
        accountPageFirstRun = false
        showLogin = openLogin
        // Gives the focus back only after the page has left, so there is something to take it: a
        // card that disappears while it holds the focus leaves the D-pad pressing into nothing, and
        // the screen behind looks frozen even though it scrolls.
        focusTick++
        scope.launch {
            delay(40)
            runCatching { menuFocus.requestFocus() }
        }
    }

    // Leaving the sign-in page, by its Back or by a finished sign-in: the shell is drawn again, so
    // it takes the focus back — and Home reads the account it just stored, by itself.
    val closeLogin: () -> Unit = {
        showLogin = false
        focusTick++
        scope.launch {
            delay(40)
            runCatching { menuFocus.requestFocus() }
        }
    }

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

    // A music video: the same route as a song, but the item is loaded as a VIDEO, and the app's own
    // "watch video instead of audio" setting is written FIRST — the stream is chosen from it while the
    // item loads, so a video pressed while it is off would come back as audio only. It stays on, as it
    // does on the phone, until Settings › YouTube turns it back off.
    val playVideo: (Track) -> Unit = { track ->
        scope.launch {
            dataStoreManager.setWatchVideoInsteadOfPlayingAudio(true)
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
            handler.loadMediaItem(track, Config.VIDEO_CLICK)
        }
        showNowPlaying = true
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

    // A phone on the same Wi-Fi handing its song over ("Play on TV" on the phone, see PlayOnTv.kt).
    // A phone this TV has not met is asked about first; one it already allowed plays at once. Either
    // way the song starts where the phone had got to, once the queue has loaded far enough to know
    // how long it is — the seek bar and the progress both take a percentage of that length.
    var playOnTvAsk by remember { mutableStateOf<PlayOnTvRequest?>(null) }
    val playOnTvHandOver: (PlayOnTvRequest) -> Unit = { request ->
        val track = request.toTrack()
        if (request.isVideo) playVideo(track) else playTrack(track)
        if (request.positionMs > 0) {
            scope.launch {
                var waited = 0L
                while (waited < PLAY_ON_TV_SEEK_WAIT_MS && viewModel.timeline.value.total <= 0L) {
                    delay(PLAY_ON_TV_POLL_MS)
                    waited += PLAY_ON_TV_POLL_MS
                }
                val length = viewModel.timeline.value.total
                if (length > 0L) {
                    viewModel.onUIEvent(
                        UIEvent.UpdateProgress(request.positionMs.coerceIn(0L, length) * 100f / length),
                    )
                }
            }
        }
    }
    LaunchedEffect(context) {
        PlayOnTvInbox.requests.collect { request ->
            if (isPlayOnTvAllowed(context, request.from)) {
                playOnTvHandOver(request)
            } else {
                playOnTvAsk = request
            }
        }
    }

    // A card of the app's home screen channels (HomeChannels.kt): "Continue listening" resumes the
    // song at the place it was left, and a "Your mixes" card starts the radio its song seeds — the
    // same radio pressing that song does. No phone to ask about, so it plays at once.
    LaunchedEffect(Unit) {
        TvChannelInbox.requests.collect { request ->
            playOnTvHandOver(request.toPlayOnTvRequest())
            TvChannelInbox.requests.resetReplayCache()
        }
    }
    // The rows are built from the queue and the place left in it, so they are written again a
    // moment after the playing song changes (the service saves both as it goes).
    LaunchedEffect(nowPlaying?.track?.videoId) {
        if (nowPlaying?.track?.videoId != null) {
            delay(3_000)
            HomeChannels.refresh(context)
        }
    }

    // The sign-in, checked every time the TV comes back to the app: a running instance left in the
    // background has been found signed out with the account still stored — SessionGuard puts back
    // whatever was lost, and the page is asked for again when it does.
    val sessionGuard: SessionGuard = koinInject()
    // Bumped when the sign-in was put back, so the library asks for the account's pages again: they
    // were read before the cookie reached the client, and answered as an empty library.
    var libraryTick by remember { mutableStateOf(0) }
    LifecycleStartEffect(sessionGuard) {
        scope.launch {
            if (sessionGuard.restore()) {
                homeViewModel.getHomeItemList()
                libraryTick++
            }
        }
        onStopOrDispose { }
    }

    // A music video on this screen: the TV's display is put into the mode the video was made for
    // (see MatchFrameRate.kt) while it plays in picture, and put back as it was when it leaves.
    MatchFrameRateEffect(
        enabled = showNowPlaying && screenData.isVideo && videoMode && matchFrameRate == TRUE,
        videoId = nowPlaying?.track?.videoId,
    )

    // An artist's card and a podcast show's card carry no playlist button, so their own page is
    // what holds their songs or episodes: read it, and start what it carries.
    val playBrowse: (String) -> Unit = { browseId ->
        scope.launch {
            homeRepository.getBrowsePage(browseId, null, "Song").collect { result ->
                val tracks =
                    if (result is Resource.Success) {
                        result.data?.contents.orEmpty()
                            .filter { it.videoId != null }
                            .map { it.toTrack() }
                    } else {
                        emptyList()
                    }
                if (tracks.isNotEmpty()) {
                    playPlaylist(tracks, 0, tracks.first().title, null, null)
                }
            }
        }
    }

    val openContent: (Content) -> Unit = { content ->
        if (content.videoId != null) {
            // A song row plays the track itself.
            playTrack(content.toTrack())
        } else {
            // A Home row or a search result: an artist ("UC…"), whose own page lists their top songs
            // and albums; an album ("MPRE…"), whose own page lists its songs; or the playlist page
            // the row's play button points at.
            val id = content.playEndpoint?.playlistId ?: content.playlistId ?: content.browseId
            val artwork = content.thumbnails.lastOrNull()?.url
            when {
                id == null -> Unit
                id.startsWith("UC") -> openArtist = TvArtistRef(id, content.title, artwork)
                id.startsWith("MPRE") -> openAlbum = TvAlbumRef(id, content.title, artwork)
                // A podcast show's page, played from the playlist its own id names.
                id.startsWith("MPSPP") ->
                    openPlaylist = TvPlaylistRef(content.title, artwork, podcastPlaylistId(id))
                else -> openPlaylist = TvPlaylistRef(content.title, artwork, id)
            }
        }
    }

    // A signed-out library card: an artist's page, an album's page, or a playlist's page.
    val openCard: (TvLibraryCardItem) -> Unit = { card ->
        val browseId = card.browseId
        when {
            browseId != null && browseId.startsWith("UC") ->
                openArtist = TvArtistRef(browseId, card.title, card.artwork)
            browseId != null && browseId.startsWith("MPRE") ->
                openAlbum = TvAlbumRef(browseId, card.title, card.artwork)
            browseId != null && browseId.startsWith("MPSPP") ->
                openPlaylist = TvPlaylistRef(card.title, card.artwork, podcastPlaylistId(browseId))
            card.playlistId != null ->
                openPlaylist = TvPlaylistRef(card.title, card.artwork, card.playlistId)
            else -> Unit
        }
    }

    val send: (PlayerEvent) -> Unit = { event ->
        scope.launch { handler.onPlayerEvent(event) }
    }

    BackHandler(enabled = showNowPlaying && !blackout) {
        showQueue = false
        showLyrics = false
        showNowPlaying = false
    }
    BackHandler(enabled = !showNowPlaying && openPlaylist != null) {
        openPlaylist = null
    }
    // The pages over the section close in the order they were opened: the album over the artist's page
    // first, then the artist itself — otherwise a Back on the album would leave the artist under it.
    BackHandler(enabled = !showNowPlaying && openAlbum != null) {
        openAlbum = null
    }
    BackHandler(enabled = !showNowPlaying && openAlbum == null && openArtist != null) {
        openArtist = null
    }
    // Neither under an artist's nor an album's page: those sit over the section too, so a Back on one
    // of them has to reach that page and not this one's Home.
    BackHandler(
        enabled =
            !showNowPlaying &&
                openPlaylist == null &&
                openArtist == null &&
                openAlbum == null &&
                !showAccountPage &&
                section != TvSection.Home,
    ) {
        section = TvSection.Home
    }
    // On Home, with nothing over it, the app used to close at once: the TV's own home screen, and
    // the music with it. Its last Back asks instead, and that question is the last page there is.
    BackHandler(
        enabled =
            section == TvSection.Home &&
                !showNowPlaying &&
                openPlaylist == null &&
                openArtist == null &&
                openAlbum == null &&
                !showAccountPage &&
                !showLogin &&
                !showExitConfirm,
    ) {
        showExitConfirm = true
    }
    // The account page closes on Back like any other page, and it is registered after the three above
    // so a Back press meets it first: leaving it with the app's own exit dropped the user straight
    // out, while the page was asking them to choose who is listening.
    BackHandler(enabled = showAccountPage) {
        showAccountPage = false
        focusTick++
        // The page behind takes the focus back: Home's own first card, or the bar it came from.
        scope.launch {
            delay(60)
            runCatching { menuFocus.requestFocus() }
        }
    }

    MaterialTheme(
        colorScheme =
            darkColorScheme(
                primary = SpotifyGreen,
                // White on the accent, exactly as YouTube Music paints its own mark and play buttons;
                // black only where the accent is so light (the Mono theme) white would disappear.
                onPrimary = if (SpotifyGreen.luminance() > 0.5f) Color.Black else Color.White,
                background = SpotifyBlack,
                onBackground = Color.White,
                surface = SpotifySurface,
                onSurface = Color.White,
            ),
    ) {
        Box(Modifier.fillMaxSize().background(SpotifyBlack)) {
        // Nothing of the shell is drawn while the sign-in page is open. That page is an Android
        // View, which is not part of Compose focus: with the shell composed behind it, the D-pad
        // kept the Home page and every press moved THAT, while the page on screen could not be
        // reached at all.
        if (!showLogin) {
            // Only the page that is on screen is composed: the player, a playlist page and the account
            // page are drawn OVER the section, and a card of the section left composed underneath is
            // still focusable — a press towards the edge of the player landed on a card nobody could
            // see, and changed the music behind the user's back. Home's scroll lives in the shell, so
            // coming back keeps its place.
            if (!showNowPlaying &&
                openPlaylist == null &&
                openArtist == null &&
                openAlbum == null &&
                !showAccountPage &&
                // Nothing of Home is focusable while the question is up: the cards behind it would
                // still take a press, and the answer would be given by a card nobody can see.
                !showExitConfirm
            ) {
            when (section) {
                TvSection.Home ->
                    TvHomeScreen(
                        viewModel = homeViewModel,
                        menuFocus = menuFocus,
                        focusTick = focusTick,
                        listState = homeListState,
                        pageFocus = pageFocus,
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
                        pageFocus = pageFocus,
                        onPlayTrack = playTrack,
                        onPlayVideo = playVideo,
                        onOpenAlbum = { album -> openAlbum = album },
                        onOpenArtist = { artist -> openArtist = artist },
                    )

                TvSection.Library ->
                    TvLibraryScreen(
                        viewModel = homeViewModel,
                        signedIn = accountName.orEmpty().isNotBlank(),
                        refreshTick = libraryTick,
                        // The TV's own country, by its code and by its name: the chips list what
                        // YouTube features there, and the page names the country it answered for.
                        countryCode = country.orEmpty(),
                        countryName = tvCountryName(country.orEmpty()),
                        pageFocus = pageFocus,
                        onOpenCard = openCard,
                        onLogIn = {
                            accountPageFirstRun = false
                            showAccountPage = true
                        },
                    )

                TvSection.Settings ->
                    // The TV's own settings, not the phone's screen: the same rows as a phone's
                    // settings are what read as cramped and unreachable on a TV — this one is a
                    // list of big focusable rows, and every one of them is a switch the TV reads.
                    TvSettingsScreen(
                        accountName = accountName.orEmpty(),
                        country = country.orEmpty(),
                        glassBackdrop = glassBackdrop == TRUE,
                        nowPlayingPill = nowPlayingPill == TRUE,
                        videoInsteadOfAudio = videoMode,
                        // The picture's own quality, which the app's stream is resolved with: a
                        // music video is watched at the one picked here, and it applies to the next
                        // song — the one playing was resolved before the pick.
                        videoQuality = videoQuality.orEmpty(),
                        onSetVideoQuality = { settingsViewModel.changeVideoQuality(it) },
                        themeId = themeId.orEmpty(),
                        pageFocus = pageFocus,
                        // Painted at once as well as stored, so the pages behind the picker are
                        // already in the new colours the moment it closes.
                        onSetTheme = { id ->
                            applyTvTheme(id)
                            scope.launch { dataStoreManager.putString(TV_THEME_KEY, id) }
                        },
                        // The country is written through the app's own setting, and the feed is
                        // asked for again at once: YouTube picks its charts and new releases by
                        // the country of the REQUEST, so a setting that only took effect on the
                        // next launch read as a country that changed nothing.
                        onSetCountry = { code ->
                            settingsViewModel.changeLocation(code)
                            homeViewModel.getHomeItemList()
                        },
                        onToggleGlassBackdrop = { on ->
                            scope.launch {
                                dataStoreManager.putString(
                                    TV_GLASS_BACKDROP_KEY,
                                    if (on) TRUE else DataStoreManager.FALSE,
                                )
                            }
                        },
                        onToggleNowPlayingPill = { on ->
                            scope.launch {
                                dataStoreManager.putString(
                                    TV_NOW_PLAYING_PILL_KEY,
                                    if (on) TRUE else DataStoreManager.FALSE,
                                )
                            }
                        },
                        // The app's own switch, written by the app's own settings view model, so the
                        // value the player reads is the one the phone's settings screen would write.
                        onToggleVideoInsteadOfAudio = { on ->
                            settingsViewModel.setPlayVideoInsteadOfAudio(on)
                        },
                        matchFrameRate = matchFrameRate == TRUE,
                        onToggleMatchFrameRate = { on ->
                            scope.launch {
                                dataStoreManager.putString(
                                    TV_MATCH_FRAME_RATE_KEY,
                                    if (on) TRUE else DataStoreManager.FALSE,
                                )
                            }
                        },
                        onOpenAccount = {
                            accountPageFirstRun = false
                            showAccountPage = true
                        },
                        onLogOut = { settingsViewModel.logOutAllYouTube() },
                    )
            }
            }

            // Not while the player is over it: its rows would still be focusable underneath, and a
            // press at the edge of the player landed on a row nobody could see and changed the track.
            // It is read again when the player closes — the page its own Back comes back to.
            if (!showNowPlaying) openPlaylist?.let { page ->
                TvPlaylistScreen(
                    page = page,
                    pageFocus = pageFocus,
                    onBack = { openPlaylist = null },
                    onPlayTracks = { tracks, index, continuation ->
                        playPlaylist(
                            tracks,
                            index,
                            page.title,
                            // "VL" is the browse form of a playlist id; the queue takes the id
                            // itself, so a chart card's "VLPL…" is sent as "PL…".
                            page.playlistId.removePrefix("VL"),
                            continuation,
                        )
                    },
                )
            }

            // An artist's page, under the bar: their top songs and their albums. Nothing of it is
            // drawn while an album is over it — its rows would still be focusable underneath.
            if (openAlbum == null) {
                openArtist?.let { artist ->
                    TvArtistScreen(
                        artist = artist,
                        pageFocus = pageFocus,
                        onBack = { openArtist = null },
                        onPlayTrack = playTrack,
                        onOpenAlbum = { album -> openAlbum = album },
                    )
                }
            }

            // An album's page: the sleeve, the artist, and its songs, each one played from the list.
            openAlbum?.let { album ->
                TvAlbumScreen(
                    album = album,
                    pageFocus = pageFocus,
                    onBack = { openAlbum = null },
                    onPlayTracks = { tracks, index, continuation ->
                        playPlaylist(tracks, index, album.title, null, continuation)
                    },
                )
            }

            // Not under the account page either: the bar would still be focusable behind a page that
            // covers it, and a press would switch the section without anything changing on screen.
            // Nor behind the question about leaving: its two answers are the whole screen then.
            if (!showNowPlaying && !showAccountPage && !showExitConfirm) {
                TvTopBar(
                    section = section,
                    menuFocus = menuFocus,
                    pageFocus = pageFocus,
                    nowTitle = nowPlaying?.mediaItem?.metadata?.title.orEmpty(),
                    nowArtist = nowPlaying?.mediaItem?.metadata?.artist.orEmpty(),
                    nowArtwork = nowPlaying?.mediaItem?.metadata?.artworkUri,
                    hasNowPlaying = nowPlaying?.isNotEmpty() == true,
                    isPlaying = controls.isPlaying,
                    onSelect = {
                        openPlaylist = null
                        section = it
                    },
                    accountName = accountName.orEmpty(),
                    accountThumbnailUrl = accountThumbnailUrl.orEmpty(),
                    showNowPlayingPill = nowPlayingPill == TRUE,
                    onOpenAccount = {
                        accountPageFirstRun = false
                        showAccountPage = true
                    },
                    onOpenNowPlaying = { showNowPlaying = true },
                    // On Home, Down goes back INTO the page: its first card is the hero, which
                    // scrolls away, and the bar was left pointing at a card that no longer exists —
                    // "up to the menu, and the page cannot be scrolled down again". The page is
                    // scrolled back to the top first, so the card the focus is handed to is drawn.
                    onDown =
                        if (section == TvSection.Home) {
                            {
                                scope.launch {
                                    runCatching { homeListState.animateScrollToItem(0) }
                                    delay(80)
                                    runCatching { pageFocus.requestFocus() }
                                }
                            }
                        } else {
                            null
                        },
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
                    // The heart adds the song to Liked music — YouTube's own liked-songs playlist —
                    // and a second press takes it back out. UIEvent.ToggleLike alone was the
                    // thumbs-up RATING on YouTube Music, which is not a playlist, so the heart
                    // changed nothing the user could find in their library.
                    onToggleLike = {
                        if (controls.isLiked) {
                            viewModel.onUIEvent(UIEvent.ToggleLike)
                        } else {
                            viewModel.addToYouTubeLiked()
                        }
                    },
                    onShuffle = { viewModel.onUIEvent(UIEvent.Shuffle) },
                    onRepeat = { viewModel.onUIEvent(UIEvent.Repeat) },
                    onSeek = { position ->
                        // Percent, not milliseconds: UpdateProgress takes 0..100 and clamps, so a
                        // position in ms was read as "several thousand percent", jumped to the end
                        // of the track, and the player left it — which is the skip to the next
                        // song (or the restart) that the ten-second jump produced.
                        //
                        // Read where it is USED, not on the shell: the flow's value at the moment of
                        // the press is all this needs, and reading it above re-ran every page of the
                        // shell once a second while the music played.
                        val length = viewModel.timeline.value.total.coerceAtLeast(1L)
                        viewModel.onUIEvent(
                            UIEvent.UpdateProgress(position.coerceIn(0L, length) * 100f / length),
                        )
                    },
                    onPrevious = { send(PlayerEvent.Previous) },
                    onPlayPause = { send(PlayerEvent.PlayPause) },
                    onNext = { send(PlayerEvent.Next) },
                    onQueueItem = { index -> handler.playMediaItemInMediaSource(index) },
                    glassBackdrop = glassBackdrop == TRUE,
                    isVideo = screenData.isVideo,
                    shouldShowVideo = videoMode,
                    blackout = blackout,
                    onToggleBlackout = { blackout = !blackout },
                )
            }

            // The profile page, over everything it greets. Declared last so nothing the shell drew
            // can end up on top of it — the page is a wall of its own, not a panel of the section
            // that happened to be open when the TV started.
            if (showAccountPage) {
                TvAccountPage(
                    accountName = accountName.orEmpty(),
                    accountThumbnailUrl = accountThumbnailUrl.orEmpty(),
                    firstRun = accountPageFirstRun,
                    onContinue = { answerAccount(false) },
                    onLogIn = { answerAccount(true) },
                )
            }

            // The question about leaving, over the shell and under nothing: Cancel takes the focus, so
            // a press aimed at the page is answered by the answer that keeps the app open.
            if (showExitConfirm) {
                TvExitDialog(
                    onExit = { context.findActivity()?.finish() },
                    onCancel = {
                        showExitConfirm = false
                        focusTick++
                        // Home takes the focus back once the question has gone: the two answers were
                        // the only focusable things on the screen, and they leave with it.
                        scope.launch {
                            delay(60)
                            runCatching { menuFocus.requestFocus() }
                        }
                    },
                )
            }

            // A phone on the same Wi-Fi asking to play here for the first time: answered once, and
            // remembered after — nothing of the question comes back for a phone already allowed.
            playOnTvAsk?.let { request ->
                TvPlayOnTvDialog(
                    request = request,
                    onAllow = {
                        allowPlayOnTv(context, request.from)
                        playOnTvAsk = null
                        playOnTvHandOver(request)
                    },
                    onDeny = { playOnTvAsk = null },
                )
            }
        }

        // The sign-in page itself, drawn only when the shell above is not: it is the whole screen
        // while it is open, and its Back leaves it — nothing else on it can be navigated away.
        if (showLogin) {
            TvYouTubeLoginPanel(
                onDone = { closeLogin() },
                onCancel = { closeLogin() },
            )
        }

            // The splash, last of all: nothing the shell drew — the greeting and the login page
            // included — may show through it while the app is still starting. It fades rather than
            // cutting, so the page underneath is already drawn when the light comes up.
            if (splashAlpha > 0.001f) {
                TvSplashScreen(
                    Modifier.graphicsLayer { alpha = splashAlpha },
                )
            }
        }
    }
}

/**
 * "Are you sure you want to exit?" — drawn over the section the Back press would have closed.
 *
 * Cancel is the answer the page opens on: the press that reached the question by accident never
 * closes the app, and Exit is one step beside it rather than the one the page lands on.
 */
@Composable
private fun TvExitDialog(
    onExit: () -> Unit,
    onCancel: () -> Unit,
) {
    val cancelFocus = remember { FocusRequester() }
    val exitFocus = remember { FocusRequester() }
    BackHandler { onCancel() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { cancelFocus.requestFocus() }
    }
    // The accent is white on some of the themes (Mono), so the destructive answer's text is read
    // from it exactly as the shell reads its own onPrimary: black on an accent that is light.
    val accentText = if (SpotifyGreen.luminance() > 0.5f) Color.Black else Color.White
    Box(
        Modifier
            .fillMaxSize()
            .background(SpotifyBlack.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SpotifySurface)
                .padding(horizontal = 40.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Are you sure you want to exit?",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "SimpMusic will close and go back to the TV’s home screen.",
                color = SpotifySubtext,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                TvDialogButton(
                    label = "Cancel",
                    onClick = onCancel,
                    modifier =
                        Modifier
                            .focusRequester(cancelFocus)
                            .focusProperties { right = exitFocus },
                )
                TvDialogButton(
                    label = "Exit",
                    accentText = accentText,
                    onClick = onExit,
                    modifier =
                        Modifier
                            .focusRequester(exitFocus)
                            .focusProperties { left = cancelFocus },
                )
            }
        }
    }
}

/**
 * One answer of the question about leaving: a pill that lights up while it holds the focus — white
 * for the answer that keeps the app open, the theme's accent for the one that closes it.
 */
@Composable
private fun TvDialogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentText: Color? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "dialogButtonFocus")
    Box(
        modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }.clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    accentText != null && focused -> SpotifyGreen
                    accentText != null -> SpotifyGreen.copy(alpha = 0.75f)
                    focused -> Color.White.copy(alpha = 0.20f)
                    else -> Color.White.copy(alpha = 0.10f)
                },
            ).border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                RoundedCornerShape(10.dp),
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 34.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = accentText ?: Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * "Play from <phone>?" — a phone on the same Wi-Fi handing a song over for the first time. Asked
 * once per phone: Allow remembers it and the TV plays whatever it sends from then on, Not now drops
 * this one hand-over and nothing else. Not now holds the focus, so a press meant for the music never
 * hands the TV over by itself.
 */
@Composable
private fun TvPlayOnTvDialog(
    request: PlayOnTvRequest,
    onAllow: () -> Unit,
    onDeny: () -> Unit,
) {
    val denyFocus = remember { FocusRequester() }
    val allowFocus = remember { FocusRequester() }
    BackHandler { onDeny() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { denyFocus.requestFocus() }
    }
    val sender = request.from.ifBlank { "a phone" }
    val song = if (request.artist.isBlank()) request.title else "${request.title} — ${request.artist}"
    Box(
        Modifier
            .fillMaxSize()
            .background(SpotifyBlack.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SpotifySurface)
                .padding(horizontal = 40.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Play from $sender?",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "$song\n\nAllow once and this TV plays anything $sender sends from now on.",
                color = SpotifySubtext,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                TvDialogButton(
                    label = "Not now",
                    onClick = onDeny,
                    modifier =
                        Modifier
                            .focusRequester(denyFocus)
                            .focusProperties { right = allowFocus },
                )
                TvDialogButton(
                    label = "Play",
                    accentText = if (SpotifyGreen.luminance() > 0.5f) Color.Black else Color.White,
                    onClick = onAllow,
                    modifier =
                        Modifier
                            .focusRequester(allowFocus)
                            .focusProperties { left = denyFocus },
                )
            }
        }
    }
}

/**
 * What the TV shows while the app is starting, in place of the black screen it used to: the app's own
 * mark — the equaliser and the ring, the very vector the launcher tile carries — the name, and a spinner
 * that says the wait is the app's and not the box's.
 */
@Composable
private fun TvSplashScreen(modifier: Modifier = Modifier) {
    // The mark breathes from the first frame, so the screen is moving the instant it is drawn —
    // a still picture of a logo is what a stalled app looks like, whatever is spinning beside it.
    val pulse = rememberInfiniteTransition(label = "splashPulse")
    val scale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splashScale",
    )
    val glow by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "splashGlow",
    )
    // A wait that has outlasted a slow network has to look like the app working, not like a screen
    // that gave up: this line says so once the spinner has been on for a while.
    var slowLoad by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SPLASH_SLOW_MS)
        slowLoad = true
    }
    Box(
        modifier.fillMaxSize().background(SpotifyBlack),
        contentAlignment = Alignment.Center,
    ) {
        // A soft red bloom behind the mark, the colour the mark itself is drawn in, so the first screen
        // has a light in it instead of being the same flat black the app used to open on.
        Box(
            Modifier
                .size(620.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFFF2A2A).copy(alpha = 0.20f), Color.Transparent),
                    ),
                ),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // The app's own logo, from the same file the TV's app row is drawn with, so picking a
            // theme never leaves the splash in a mark the icon does not carry.
            Image(
                painter = painterResource(R.drawable.tv_icon),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(196.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = glow
                        },
            )
            Text(
                "SimpMusic",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                "Your music, on the big screen",
                color = SpotifySubtext,
                fontSize = 17.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            CircularProgressIndicator(
                color = SpotifyGreen,
                strokeWidth = 3.dp,
                modifier = Modifier.padding(top = 30.dp).size(30.dp),
            )
            if (slowLoad) {
                Text(
                    "Still loading — the network is slower than usual, the app is working on it",
                    color = SpotifySubtext,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }
    }
}

/**
 * The TV's own settings: big rows a remote can reach, in the order a TV asks for them — the
 * account first, then how the player looks, then what this build is.
 *
 * Not the phone's settings screen. That one is built from a phone's small rows and phone-sized
 * type, and its sections describe a phone — a camera to pair with, a launcher icon, Discord. Every
 * row here is read by this shell itself — a switch, a page, a dialog — so none of them leads to a
 * phone screen.
 */
@Composable
private fun TvSettingsScreen(
    accountName: String,
    country: String,
    glassBackdrop: Boolean,
    nowPlayingPill: Boolean,
    videoInsteadOfAudio: Boolean,
    matchFrameRate: Boolean,
    videoQuality: String,
    themeId: String,
    pageFocus: FocusRequester,
    onSetTheme: (String) -> Unit,
    onSetCountry: (String) -> Unit,
    onToggleGlassBackdrop: (Boolean) -> Unit,
    onToggleNowPlayingPill: (Boolean) -> Unit,
    onToggleVideoInsteadOfAudio: (Boolean) -> Unit,
    onToggleMatchFrameRate: (Boolean) -> Unit,
    onSetVideoQuality: (String) -> Unit,
    onOpenAccount: () -> Unit,
    onLogOut: () -> Unit,
) {
    var showCountries by remember { mutableStateOf(false) }
    var showThemes by remember { mutableStateOf(false) }
    // The picture-quality picker, over the page the way the other two are.
    var showQualities by remember { mutableStateOf(false) }
    // The country just picked, and the dialog that offers to restart for it. NOTHING is written
    // until Restart is chosen: Cancel has to leave the country that was there before the pick, so
    // there is nothing to undo — the pick simply never happened.
    var pendingCountry by remember { mutableStateOf<String?>(null) }
    var showRestart by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // After Home has asked for its own focus, so this page opens with the D-pad on its first row.
        delay(220)
        runCatching { firstFocus.requestFocus() }
    }
    // A picker or the restart dialog closed and took the focus it held with it: the page behind asks
    // for it back, or the D-pad has nowhere to go — the rows still draw and the page still scrolls,
    // but no press reaches any of them.
    LaunchedEffect(showCountries, showThemes, showRestart, showQualities) {
        if (!showCountries && !showThemes && !showRestart && !showQualities) {
            delay(120)
            runCatching { firstFocus.requestFocus() }
        }
    }
    val signedIn = accountName.isNotBlank()

    // A picker covers the page, so the rows behind it are not composed: they would still be focusable
    // under it, and a press would move a switch nobody could see while the picker was open.
    if (!showCountries && !showThemes && !showQualities) {
    LazyColumn(
        Modifier.fillMaxSize().background(SpotifyBlack),
        contentPadding = PaddingValues(start = 56.dp, end = 56.dp, top = 120.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Settings", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        item { TvSettingsGroupTitle("Account") }
        item {
            TvSettingRow(
                title = if (signedIn) accountName else "Guest",
                subtitle = if (signedIn) "Signed in on this TV" else "No account — listening as a guest",
                icon = SimpIcons.Person,
                // The page's first row, so Down from the bar comes here, then its own first focus.
                modifier = Modifier.focusRequester(pageFocus).focusRequester(firstFocus),
                onClick = onOpenAccount,
            )
        }
        if (signedIn) {
            item {
                TvSettingRow(
                    title = "Log out",
                    subtitle = "Sign out of YouTube on this TV",
                    icon = SimpIcons.Logout,
                    onClick = onLogOut,
                )
            }
        }
        item { TvSettingsGroupTitle("Appearance") }
        item {
            TvToggleRow(
                title = "Blurred artwork backdrop",
                subtitle = "The sleeve, full screen and blurred, behind the player",
                icon = SimpIcons.DarkMode,
                checked = glassBackdrop,
                onCheckedChange = onToggleGlassBackdrop,
            )
        }
        item {
            TvToggleRow(
                title = "Now playing pill",
                subtitle = "What is playing, on the left of the top bar",
                icon = SimpIcons.QueueMusic,
                checked = nowPlayingPill,
                onCheckedChange = onToggleNowPlayingPill,
            )
        }
        item {
            TvSettingRow(
                // The row names the theme the pages are drawn in; the page behind it shows each
                // one's colours, so a pick is made by what it looks like, not by its name alone.
                title = "Theme",
                subtitle = tvTheme(themeId).name,
                icon = SimpIcons.Tune,
                onClick = { showThemes = true },
            )
        }
        item { TvSettingsGroupTitle("YouTube") }
        item {
            // The app's own "watch video instead of playing audio" switch, which the Search page's
            // Videos tab turns on by itself: a video that plays as audio has a switch to turn off.
            TvToggleRow(
                title = "Music videos",
                subtitle = "Play the video instead of the audio, when a track has one",
                icon = SimpIcons.Movie,
                checked = videoInsteadOfAudio,
                onCheckedChange = onToggleVideoInsteadOfAudio,
            )
        }
        item {
            TvSettingRow(
                // The picture is streamed at this quality, so 1080p set here is a sharper one than
                // the 720p the app opens with. It is the phone app's own setting; the song already
                // playing was resolved before the pick, so it takes effect on the next video.
                title = "Video quality",
                subtitle = if (videoQuality.isBlank()) "720p" else videoQuality,
                icon = SimpIcons.HighQuality,
                onClick = { showQualities = true },
            )
        }
        item {
            TvToggleRow(
                title = "Match frame rate",
                subtitle = "Switch the TV to a video's own frame rate while a music video plays",
                icon = SimpIcons.Speed,
                checked = matchFrameRate,
                onCheckedChange = onToggleMatchFrameRate,
            )
        }
        item {
            TvSettingRow(
                title = "Location",
                // A pick is asked for, not announced as something the TV did behind the user's back.
                subtitle = if (country.isBlank()) "Select your country" else tvCountryName(country),
                icon = SimpIcons.Search,
                onClick = { showCountries = true },
            )
        }
        item {
            TvSettingRow(
                title = "Version",
                subtitle = BuildConfig.VERSION_NAME,
                icon = SimpIcons.Info,
                onClick = { openUrl("https://simpmusic.org") },
            )
        }
    }
    }

    if (showCountries) {
        TvCountryPicker(
            selected = country,
            onSelect = {
                pendingCountry = it
                showCountries = false
                showRestart = true
            },
            onDismiss = { showCountries = false },
        )
    }

    if (showThemes) {
        TvThemePicker(
            selected = themeId,
            onSelect = {
                // Applied and stored together: the shell behind the picker is already repainted,
                // and the next launch comes back in the same colours.
                onSetTheme(it)
                showThemes = false
            },
            onDismiss = { showThemes = false },
        )
    }

    if (showQualities) {
        TvQualityPicker(
            selected = videoQuality,
            onSelect = {
                // Stored through the app's own setting, so the stream resolved for the next video
                // is the one picked here.
                onSetVideoQuality(it)
                showQualities = false
            },
            onDismiss = { showQualities = false },
        )
    }

    if (showRestart) {
        TvRestartDialog(
            countryName = tvCountryName(pendingCountry.orEmpty()),
            currentName = if (country.isBlank()) "the country in use" else tvCountryName(country),
            onRestart = {
                val code = pendingCountry
                pendingCountry = null
                showRestart = false
                if (code != null) {
                    onSetCountry(code)
                    // The setting is written on a coroutine of its own, so the restart waits for
                    // it: a recreation that beat the write would come back on the OLD country.
                    scope.launch {
                        delay(400)
                        context.findActivity()?.recreate()
                    }
                }
            },
            onCancel = {
                // Cancel keeps the previous country: the pick is dropped, and since nothing was
                // written yet there is nothing to undo. Only Restart ever applies it.
                pendingCountry = null
                showRestart = false
            },
        )
    }
}

/**
 * "Restart to apply": YouTube picks the country of a REQUEST, and those are made when the app
 * starts — so a country chosen mid-session is not asked for until the app is restarted. This says
 * exactly that, and names both countries so the choice is explicit.
 *
 * Restart stores [countryName] and restarts; Cancel keeps [currentName] and applies nothing — the
 * pick was never written, so cancelling needs no undo.
 */
@Composable
private fun TvRestartDialog(
    countryName: String,
    currentName: String,
    onRestart: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text("Restart to apply", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                "Charts, new releases and search results are chosen by the country of the app's " +
                    "requests, and those are made when it starts.\n\nRestart to load $countryName. " +
                    "Cancel keeps $currentName.",
                color = SpotifySubtext,
                fontSize = 16.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onRestart) {
                Text("Restart", color = SpotifyGreen, fontSize = 16.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel", color = SpotifySubtext, fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = SpotifySurface,
        textContentColor = Color.White,
        titleContentColor = Color.White,
    )
}

/**
 * The TV's themes, as a page of their own: each row IS its palette — the accent, the surface and the
 * page behind it — so the pick is made by what the shell will look like, not by a name alone.
 */
@Composable
private fun TvThemePicker(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { firstFocus.requestFocus() }
    }
    BackHandler(enabled = true) { onDismiss() }
    LazyColumn(
        Modifier.fillMaxSize().background(SpotifyBlack),
        contentPadding = PaddingValues(start = 56.dp, end = 56.dp, top = 120.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Theme", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Text(
                "The colours of every page. A theme picked here is applied at once, and kept for " +
                    "the next time the TV starts.",
                color = SpotifySubtext,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(TvThemes) { theme ->
            TvThemeRow(
                theme = theme,
                selected = theme.id == selected,
                modifier =
                    if (theme.id == TvThemes.first().id) Modifier.focusRequester(firstFocus) else Modifier,
                onClick = { onSelect(theme.id) },
            )
        }
    }
}

/** One theme of [TvThemePicker]: three swatches of its palette, its name, and the tick. */
@Composable
private fun TvThemeRow(
    theme: TvTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                shape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Each swatch is the theme's own colour, never the one being drawn with — a palette picked
        // from a row painted in the current colours would show the current one over and over.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(theme.accent))
            Box(Modifier.size(26.dp).clip(CircleShape).background(theme.surface))
            Box(Modifier.size(26.dp).clip(CircleShape).background(theme.background))
        }
        Text(
            theme.name,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                SimpIcons.CheckCircle,
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

// YouTube's `gl` values: the ISO 3166-1 alpha-2 code its charts and search results are chosen by.
private val TvCountries =
    listOf(
        "US" to "United States",
        "GB" to "United Kingdom",
        "CA" to "Canada",
        "AU" to "Australia",
        "NZ" to "New Zealand",
        "IE" to "Ireland",
        "DE" to "Germany",
        "AT" to "Austria",
        "CH" to "Switzerland",
        "FR" to "France",
        "BE" to "Belgium",
        "NL" to "Netherlands",
        "IT" to "Italy",
        "ES" to "Spain",
        "PT" to "Portugal",
        "GR" to "Greece",
        "SE" to "Sweden",
        "NO" to "Norway",
        "DK" to "Denmark",
        "FI" to "Finland",
        "PL" to "Poland",
        "CZ" to "Czechia",
        "HU" to "Hungary",
        "RO" to "Romania",
        "TR" to "Türkiye",
        "RU" to "Russia",
        "UA" to "Ukraine",
        "IL" to "Israel",
        "SA" to "Saudi Arabia",
        "AE" to "United Arab Emirates",
        "EG" to "Egypt",
        "NG" to "Nigeria",
        "ZA" to "South Africa",
        "BR" to "Brazil",
        "AR" to "Argentina",
        "CL" to "Chile",
        "CO" to "Colombia",
        "PE" to "Peru",
        "MX" to "Mexico",
        "IN" to "India",
        "ID" to "Indonesia",
        "MY" to "Malaysia",
        "SG" to "Singapore",
        "PH" to "Philippines",
        "VN" to "Vietnam",
        "TH" to "Thailand",
        "JP" to "Japan",
        "KR" to "South Korea",
        "CN" to "China",
        "HK" to "Hong Kong",
        "TW" to "Taiwan",
    )

private fun tvCountryName(code: String): String = TvCountries.firstOrNull { it.first == code }?.second ?: code

/**
 * The countries YouTube answers for, as a page of its own: a list inside a dialog would have been a
 * scrolling box in the middle of a screen, and a list this long is what a page is for.
 */
@Composable
private fun TvCountryPicker(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { firstFocus.requestFocus() }
    }
    BackHandler(enabled = true) { onDismiss() }
    LazyColumn(
        Modifier.fillMaxSize().background(SpotifyBlack),
        contentPadding = PaddingValues(start = 56.dp, end = 56.dp, top = 120.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("YouTube location", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Text(
                "Charts, new releases and search results are chosen for this country.",
                color = SpotifySubtext,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(TvCountries) { entry ->
            TvSettingRow(
                title = entry.second,
                subtitle = entry.first,
                icon = if (entry.first == selected) SimpIcons.CheckCircle else SimpIcons.Check,
                modifier = if (entry.first == TvCountries.first().first) Modifier.focusRequester(firstFocus) else Modifier,
                onClick = { onSelect(entry.first) },
            )
        }
    }
}

/**
 * The qualities a music video's picture can be streamed in, as the phone app's own setting lists them,
 * with the one in use marked. A pick is stored at once and is what the NEXT video is streamed in — the
 * one already playing was resolved before it.
 */
@Composable
private fun TvQualityPicker(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80)
        runCatching { firstFocus.requestFocus() }
    }
    BackHandler(enabled = true) { onDismiss() }
    LazyColumn(
        Modifier.fillMaxSize().background(SpotifyBlack),
        contentPadding = PaddingValues(start = 56.dp, end = 56.dp, top = 120.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Video quality", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Text(
                "The quality the picture of a music video is streamed in. A higher one is sharper and " +
                    "takes longer to start; a lower one is softer and starts sooner. The video now " +
                    "playing was streamed before this pick, so it changes with the next one.",
                color = SpotifySubtext,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        items(VIDEO_QUALITY.items) { quality ->
            val label = quality.toString()
            TvSettingRow(
                title = label,
                subtitle = if (label == selected) "Used for the next video" else "Available",
                icon = if (label == selected) SimpIcons.CheckCircle else SimpIcons.Check,
                modifier =
                    if (label == VIDEO_QUALITY.items.first().toString()) {
                        Modifier.focusRequester(firstFocus)
                    } else {
                        Modifier
                    },
                onClick = { onSelect(label) },
            )
        }
    }
}

/** One row of [TvSettingsScreen]: two lines, a focus ring, and the D-pad's OK to press it. */
@Composable
private fun TvSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                shape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (focused) SpotifyGreen else SpotifySubtext,
            modifier = Modifier.size(26.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = SpotifySubtext,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * A row of [TvSettingsScreen] that is a switch: OK turns it over, and the state is written on the
 * right as well as into the icon — on a remote there is no switch widget to read the state from.
 */
@Composable
private fun TvToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                shape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (checked || focused) SpotifyGreen else SpotifySubtext,
            modifier = Modifier.size(26.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = SpotifySubtext,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            if (checked) "On" else "Off",
            color = if (checked) SpotifyGreen else SpotifySubtext,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TvSettingsGroupTitle(text: String) {
    Text(
        text,
        color = SpotifySubtext,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, top = 16.dp, bottom = 2.dp),
    )
}

@Composable
private fun TvTopBar(
    section: TvSection,
    menuFocus: FocusRequester,
    pageFocus: FocusRequester,
    nowTitle: String,
    nowArtist: String,
    nowArtwork: Any?,
    hasNowPlaying: Boolean,
    isPlaying: Boolean,
    showNowPlayingPill: Boolean,
    accountName: String,
    accountThumbnailUrl: String,
    onSelect: (TvSection) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    // What a Down from the bar does on the page it is over, when that page cannot be reached by the
    // D-pad alone: Home's first card scrolls away, and the bar was asked to reach a card that no
    // longer exists. Null leaves every arrow to the D-pad's own search, as every other page does.
    onDown: (() -> Unit)? = null,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(SpotifyBlack)
            .padding(horizontal = 56.dp)
            .then(
                if (onDown != null) {
                    Modifier.onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                            onDown()
                            true
                        } else {
                            false
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        if (hasNowPlaying && showNowPlayingPill) {
            TvNowPlayingPill(
                title = nowTitle,
                artist = nowArtist,
                artwork = nowArtwork,
                isPlaying = isPlaying,
                onClick = onOpenNowPlaying,
                // Down from the bar is the page's first item, asked for by name: left to the plain
                // search it could find nothing under the bar, and the page could not be scrolled again.
                modifier = Modifier.align(Alignment.CenterStart).focusProperties { down = pageFocus },
            )
        }
        // NOT a focusGroup: a group swallows the arrows at its edge, so Down from the top bar
        // stayed inside the bar and the content below could never be reached again once the user
        // scrolled up to it. The items still move between each other by plain 2D navigation.
        //
        // Spaced out: three items 20dp apart read as one cramped line under the pill on the left
        // and the profile on the right. The gaps are each as wide as the items are tall.
        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(30.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TvTopNavItem(
                label = "Home",
                selected = section == TvSection.Home,
                showLabel = !showNowPlayingPill,
                modifier = Modifier.focusProperties { down = pageFocus }.focusRequester(menuFocus),
                icon = { Icon(SimpIcons.Home, contentDescription = "Home") },
                onClick = { onSelect(TvSection.Home) },
            )
            TvTopNavItem(
                label = "Search",
                selected = section == TvSection.Search,
                showLabel = !showNowPlayingPill,
                modifier = Modifier.focusProperties { down = pageFocus },
                icon = { Icon(SimpIcons.Search, contentDescription = "Search") },
                onClick = { onSelect(TvSection.Search) },
            )
            TvTopNavItem(
                label = "Your Library",
                selected = section == TvSection.Library,
                showLabel = !showNowPlayingPill,
                modifier = Modifier.focusProperties { down = pageFocus },
                icon = { Icon(SimpIcons.LibraryMusic, contentDescription = "Your Library") },
                onClick = { onSelect(TvSection.Library) },
            )
            TvTopNavItem(
                label = "Settings",
                selected = section == TvSection.Settings,
                showLabel = !showNowPlayingPill,
                modifier = Modifier.focusProperties { down = pageFocus },
                icon = { Icon(SimpIcons.Settings, contentDescription = "Settings") },
                onClick = { onSelect(TvSection.Settings) },
            )
        }
        TvProfilePill(
            accountThumbnailUrl = accountThumbnailUrl,
            onClick = onOpenAccount,
            modifier = Modifier.align(Alignment.CenterEnd).focusProperties { down = pageFocus },
        )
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
private fun TvProfilePill(
    accountThumbnailUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val signedIn = accountThumbnailUrl.isNotBlank()
    // An icon and nothing else: on a TV the name beside it was the widest thing in the bar, and it
    // pushed the sections into the middle. The picture says who is listening, the ring says where the
    // focus is, and the whole of it opens the account page.
    Box(
        modifier
            .size(52.dp)
            .clip(CircleShape)
            .border(
                if (focused) 3.dp else 2.dp,
                if (focused) Color.White else Color.White.copy(alpha = 0.22f),
                CircleShape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (signedIn) {
            AsyncImage(
                model = accountThumbnailUrl,
                contentDescription = "Account",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        } else {
            Icon(
                SimpIcons.Person,
                contentDescription = "Account",
                tint = if (focused) Color.White else SpotifySubtext,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

/**
 * "Who's listening?" — the page the TV opens on, and the account page its profile pill opens
 * later. [firstRun] is the only difference between the two: the greeting, and the sentence under it.
 *
 * Every action is a focusable card, because a remote has no cursor: the first one takes focus as the
 * page appears, and the D-pad moves between them.
 *
 * The profile at the top is the way to carry on WITH an account; "Log in" (another device signs the
 * TV in) and "Continue as a guest" are the two ways without one. The pages behind this one are still
 * composed, so the card that had focus behind stays where it was — nothing here can lose it.
 */
@Composable
private fun TvAccountPage(
    accountName: String,
    accountThumbnailUrl: String,
    firstRun: Boolean,
    onContinue: () -> Unit,
    onLogIn: () -> Unit,
) {
    val continueFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // After the section behind has asked for its own focus (220 ms in Home), so this page wins:
        // a greeting that opened with the D-pad on the hero behind it would move the wrong page.
        delay(400)
        runCatching { continueFocus.requestFocus() }
    }
    val signedIn = accountName.isNotBlank()
    Box(
        Modifier.fillMaxSize().background(SpotifyBlack).padding(horizontal = 80.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (firstRun) "Who’s listening?" else "Account",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (firstRun) {
                    "Pick your account to carry on where you left off, or listen as a guest."
                } else {
                    "Listen as this account, sign in with another one, or carry on as a guest."
                },
                color = SpotifySubtext,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(Modifier.height(44.dp))
            // Round, like a profile: the account's own picture, the guest's generic person, and a
            // plus for signing in — the three things a profile row on a TV is made of.
            Row(
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (signedIn) {
                    TvAccountCircle(
                        name = accountName,
                        subtitle = "Carry on",
                        thumbnailUrl = accountThumbnailUrl.takeIf { it.isNotBlank() },
                        focusRequester = continueFocus,
                        onClick = onContinue,
                    )
                }
                TvAccountCircle(
                    name = "Guest",
                    subtitle = "Listen without an account",
                    thumbnailUrl = null,
                    focusRequester = if (signedIn) null else continueFocus,
                    onClick = onContinue,
                )
                TvAccountCircle(
                    name = "Log in",
                    subtitle = "Sign in on this TV",
                    thumbnailUrl = null,
                    plus = true,
                    onClick = onLogIn,
                )
            }
        }
    }
}

/**
 * One round profile of [TvAccountPage]: the picture, a name, and a line under it.
 *
 * [plus] draws a "+" instead — the disc that means "another account", not a face; null
 * [thumbnailUrl] with no [plus] is the generic profile, which is the guest.
 *
 * [focusRequester] is attached only when the caller wants this circle to take the focus first; a
 * requester put on more than one node attaches to none of them.
 */
@Composable
private fun TvAccountCircle(
    name: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    plus: Boolean = false,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val ring = if (focused) 3.dp else 2.dp
    val ringColor = if (focused) Color.White else Color.White.copy(alpha = 0.22f)
    Column(
        Modifier
            .width(190.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (focused) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .onFocusChanged { focused = it.isFocused }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(132.dp)
                .clip(CircleShape)
                .border(ring, ringColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when {
                plus ->
                    Icon(
                        SimpIcons.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(58.dp),
                    )

                thumbnailUrl != null ->
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )

                else ->
                    Icon(
                        SimpIcons.Person,
                        contentDescription = null,
                        tint = SpotifySubtext,
                        modifier = Modifier.size(66.dp),
                    )
            }
        }
        Text(
            name,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 14.dp, start = 6.dp, end = 6.dp),
        )
        Text(
            subtitle,
            color = SpotifySubtext,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp),
        )
    }
}

/** One action of [TvAccountPage]: two lines, a focus ring, and the D-pad's OK to press it. */
@Composable
private fun TvActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (focused) SpotifySurfaceHover else SpotifySurface)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                shape,
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            subtitle,
            color = SpotifySubtext,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/**
 * YouTube's own sign-in page ON the TV: the app's WebView, the same page the phone app opens.
 *
 * Not the camera pairing: that is a scanner, a TV has no camera, and it is exactly the page that
 * asked for a QR code to scan that could never appear.
 *
 * The cookie is taken once YouTube Music's own page loads and stored as the account, which is the
 * hand-over the phone app does — one login, read by the section behind this page when it reloads.
 */
@Composable
private fun TvYouTubeLoginPanel(
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val scope = rememberCoroutineScope()
    val state = rememberWebViewState()
    var failed by remember { mutableStateOf(false) }

    // The page is an Android WebView, and Compose focus cannot reach it: with the shell not composed
    // there is nothing else focusable, and Android still needs to be told to hand the focus over —
    // a WebView that never takes it answers no button on the remote, which reads as a dead page.
    val hostView = LocalView.current
    LaunchedEffect(Unit) {
        repeat(12) {
            val web = findWebView(hostView.rootView)
            if (web != null) {
                web.requestFocus()
                if (web.hasFocus()) return@LaunchedEffect
            }
            delay(100)
        }
    }

    // The WebView takes every key while it is on screen, so a remote has no button of ours to reach:
    // Back is the way out of a page that cannot be signed in on this TV.
    BackHandler(enabled = true) { onCancel() }

    Box(Modifier.fillMaxSize().background(SpotifyBlack)) {
        PlatformWebView(
            state,
            Config.LOG_IN_URL,
            aboveContent = {},
            clearCookies = true,
        ) { url ->
            if (url == Config.YOUTUBE_MUSIC_MAIN_URL) {
                scope.launch {
                    val cookie =
                        createWebViewCookieManager()
                            .getCookie(url)
                            .takeIf { it.isNotEmpty() }
                    val success = cookie?.let { settingsViewModel.addAccount(it) } ?: false
                    createWebViewCookieManager().removeAllCookies()
                    if (success) {
                        onDone()
                    } else {
                        failed = true
                    }
                }
            }
        }
        // Above the page, and focusable, so the remote can leave at any point — not only by Back.
        Row(Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            TvControlButton(onClick = onCancel) {
                Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
            }
        }
        if (failed) {
            Text(
                "Sign-in did not finish. Try again.",
                color = SpotifyGreen,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
            )
        }
    }
}

@Composable
private fun TvTopNavItem(
    label: String,
    selected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Icons only while the now playing pill is drawn beside them: two names and a pill in one bar
    // left every item squeezed against its neighbour. The pill already says what is playing, so the
    // sections keep their symbols and give up their words, and the row breathes again.
    showLabel: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val color = if (selected || focused) Color.White else SpotifySubtext
    Row(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (focused) Color.White.copy(alpha = 0.10f) else Color.Transparent)
            .border(
                if (focused) 2.dp else 0.dp,
                if (focused) Color.White else Color.Transparent,
                RoundedCornerShape(10.dp),
            ).onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = if (showLabel) 18.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (showLabel) 10.dp else 0.dp),
    ) {
        CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides color) {
            Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { icon() }
        }
        if (showLabel) {
            Text(
                label,
                color = color,
                fontSize = 17.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TvHomeScreen(
    viewModel: HomeViewModel,
    menuFocus: FocusRequester,
    listState: LazyListState,
    pageFocus: FocusRequester,
    onOpenContent: (Content) -> Unit,
    onPlayAll: (HomeItem) -> Unit,
    focusTick: Int = 0,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val heroFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(220)
        runCatching { heroFocus.requestFocus() }
    }
    // A page over this one closed and took the focus with it: take it back here, or the D-pad has
    // nowhere to go — the screen is visible and scrolls, but no press reaches anything on it.
    LaunchedEffect(focusTick) {
        if (focusTick > 0) {
            delay(120)
            runCatching { heroFocus.requestFocus() }
        }
    }
    // The hero and the shortcuts over it, built once per response rather than on every recomposition:
    // the shell above them is recomposed while music plays, and flattening every shelf's contents each
    // time was work the user paid for in stutter on the way down the page.
    val quick =
        remember(homeItems) {
            homeItems
                .flatMap { it.contents.orEmpty() }
                .mapNotNull { it }
                .distinctBy { it.title }
                .take(8)
        }
    val hero = quick.firstOrNull()

    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        // The bar is opaque, so nothing of the hero ever showed above it: starting the page below it
        // changes nothing on screen, and it leaves the hero a target the bar's Down can land on — left
        // at the very top it was behind the bar and the page could not be scrolled from there again.
        contentPadding = PaddingValues(top = 92.dp, bottom = 40.dp),
    ) {
        item {
            TvHero(
                title = hero?.title.orEmpty(),
                artwork = hero?.thumbnails?.lastOrNull()?.url,
                modifier = Modifier.focusRequester(pageFocus).focusRequester(heroFocus),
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
                        // Keyed by what the card IS, not by its place in the row: a shelf that comes
                        // back with one card more then re-uses every card it already had instead of
                        // rebuilding the row from that card on, pictures and all.
                        items(contents, key = { it.browseId ?: it.title }) { content ->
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
                    Icon(
                        SimpIcons.PlayArrow,
                        contentDescription = null,
                        // White on the accent, as YouTube Music's own mark is; black on the light Mono.
                        tint = if (SpotifyGreen.luminance() > 0.5f) Color.Black else Color.White,
                        modifier = Modifier.size(12.dp),
                    )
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
    signedIn: Boolean,
    refreshTick: Int,
    countryCode: String,
    countryName: String,
    pageFocus: FocusRequester,
    onOpenCard: (TvLibraryCardItem) -> Unit,
    onLogIn: () -> Unit,
) {
    val homeItems by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val chart by viewModel.chart.collectAsStateWithLifecycle()
    val chartLoading by viewModel.loadingChart.collectAsStateWithLifecycle()
    val homeRepository: HomeRepository = koinInject()
    var selectedFilter by rememberSaveable { mutableStateOf("Playlists") }

    // Signed out there is no library of the account's own, so each chip lists what YouTube
    // features for the country instead — and it is asked for by the TV's OWN country: the one the
    // settings write, not the one the app happened to start with.
    LaunchedEffect(countryCode, signedIn) {
        if (!signedIn) {
            viewModel.exploreChart(countryCode.ifBlank { "ZZ" })
        }
    }

    // Signed in, each chip is the account's own YouTube page for it: its playlists, its liked
    // albums, the artists it follows, its shows. Home's shelves are NOT the library — they are the
    // mixes YouTube recommends, and they carry nothing the account saved — so the library is read
    // from the library's own pages instead.
    val accountCards = remember { mutableStateMapOf<String, List<TvLibraryCardItem>>() }
    val accountLoaded = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(signedIn, refreshTick) {
        if (!signedIn) return@LaunchedEffect
        // These pages answer for whoever the YouTube client is signed in as, and on a cold start the
        // stored cookie reaches the client a moment after the app does: read then, they answer as an
        // empty library rather than as an error. The same wait Home takes is taken here first.
        viewModel.awaitSignedInClient()
        accountCards.clear()
        accountLoaded.clear()
        val pages =
            mapOf(
                "Playlists" to TV_LIBRARY_PLAYLISTS_PAGE,
                "Albums" to TV_LIBRARY_ALBUMS_PAGE,
                "Artists" to TV_LIBRARY_ARTISTS_PAGE,
                "Podcasts" to TV_LIBRARY_PODCASTS_PAGE,
            )
        // One request per chip, all together: a page that is slow must not hold the others back.
        coroutineScope {
            pages.forEach { (chip, browseId) ->
                launch {
                    homeRepository.getBrowsePage(browseId, null, "Song").collect { result ->
                        accountCards[chip] =
                            if (result is Resource.Success) {
                                result.data?.contents.orEmpty()
                                    // A song is not a card here: the chips list what a playlist, an
                                    // album, an artist or a show carries.
                                    .filter { it.videoId == null }
                                    .mapNotNull { it.toLibraryCardOfAccount() }
                                    .distinctBy { it.title to (it.playlistId ?: it.browseId) }
                            } else {
                                emptyList()
                            }
                        accountLoaded[chip] = true
                    }
                }
            }
        }
    }
    val accountCardsNow = accountCards[selectedFilter].orEmpty()
    val accountLoading = accountCardsNow.isEmpty() && accountLoaded[selectedFilter] != true

    // The podcasts page is a browse of its own, and the only page that lists the shows popular in
    // the country: YouTube's chart carries a podcast shelf in the US alone.
    var podcastCards by remember { mutableStateOf<List<TvLibraryCardItem>>(emptyList()) }
    var podcastsLoading by remember { mutableStateOf(false) }
    LaunchedEffect(countryCode, signedIn) {
        if (signedIn) return@LaunchedEffect
        podcastsLoading = true
        podcastCards = emptyList()
        homeRepository.getBrowsePage(TV_PODCASTS_PAGE, null, "Song").collect { result ->
            podcastCards =
                if (result is Resource.Success) {
                    // Shows, not the episodes the same page ranks: an episode is a track, and the
                    // cards here open a page of the show's own.
                    result.data?.contents.orEmpty()
                        .filter { it.videoId == null }
                        .mapNotNull { it.toLibraryCard() }
                } else {
                    emptyList()
                }
            podcastsLoading = false
        }
    }

    // The country's chart cards. Its album shelf is left out: an album's own page is not the
    // playlist page these cards open, and the albums chip lists the country's releases instead.
    val chartCards =
        remember(chart) {
            chart
                ?.listChartItem
                .orEmpty()
                .flatMap { it.playlists }
                .filterNot { it.id.startsWith("MPRE") }
                .map { TvLibraryCardItem(it.title, it.thumbnails.lastOrNull()?.url, playlistId = it.id) }
        }
    // The country's top artists, ranked: YouTube's own "Top artists" chart for it.
    val artistCards =
        remember(chart) {
            chart
                ?.artists
                ?.itemArtists
                .orEmpty()
                .map { TvLibraryCardItem(it.title, it.thumbnails.lastOrNull()?.url, browseId = it.browseId) }
        }
    // The albums YouTube released in the country, as Home lists them: YouTube Music has a top-albums
    // chart in no country this app is asked for, so its album rows are what the chip can list. Each
    // one's play button points at the album's own "OLAK…" playlist, which is the page it opens —
    // an album's "MPRE…" page itself is not a playlist page, and reading it here found no tracks.
    val albumCards =
        remember(homeItems) {
            homeItems
                .flatMap { it.contents.orEmpty() }
                .filterNotNull()
                .filter { it.playEndpoint?.playlistId?.startsWith("OLAK") == true }
                .mapNotNull { it.toLibraryCard() }
                .distinctBy { it.title }
                .take(30)
        }
    // The shows YouTube's own chart ranks for the country: its podcast shelf, which only the US
    // chart carries — the podcasts page above is the way in for every other country.
    val chartPodcastCards =
        remember(chart) {
            chart
                ?.podcasts
                ?.shows
                .orEmpty()
                .map { TvLibraryCardItem(it.title, it.thumbnails.lastOrNull()?.url, browseId = it.browseId) }
        }
    val country = countryName.ifBlank { "your country" }
    val cards =
        when (selectedFilter) {
            "Albums" -> albumCards
            "Artists" -> artistCards
            "Podcasts" -> podcastCards.ifEmpty { chartPodcastCards }
            else -> chartCards
        }
    val heading =
        when (selectedFilter) {
            "Albums" -> "New albums in $country"
            "Artists" -> "Top artists in $country"
            "Podcasts" -> "Top podcasts in $country"
            else -> "Popular playlists in $country"
        }
    val cardsLoading =
        when (selectedFilter) {
            "Podcasts" -> podcastsLoading || chartLoading
            "Albums" -> loading || chartLoading
            else -> chartLoading
        }

    Column(Modifier.fillMaxSize().padding(top = 96.dp, start = 40.dp, end = 40.dp)) {
        Text("Your Library", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        // Signed out there is no library to open at all, so the page says so instead of showing an
        // empty grid: what is popular in this TV's country, and the way to sign in for the rest.
        if (!signedIn) {
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "Log in to access your YouTube library",
                    color = SpotifySubtext,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onLogIn) {
                    Text("Log in")
                }
            }
            Text(
                // Named, not "your country": the country is a setting of this app, and the page
                // says which one it answered for — otherwise a wrong pick reads as YouTube
                // ignoring it. The line also names what the chip lists, since the charts carry
                // playlists and artists, the album list carries releases, and the podcasts page
                // carries shows.
                heading,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            listOf("Playlists", "Albums", "Artists", "Podcasts").forEach { filter ->
                TvFilterChip(
                    label = filter,
                    selected = selectedFilter == filter,
                    // The first chip is the page's first thing, so Down from the bar comes here.
                    modifier = if (filter == "Playlists") Modifier.focusRequester(pageFocus) else Modifier,
                    onClick = { selectedFilter = filter },
                )
            }
        }
        when {
            signedIn && accountLoading ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }

            !signedIn && cardsLoading && cards.isEmpty() ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }

            signedIn && accountCardsNow.isEmpty() ->
                Text("Nothing in your library yet", fontSize = 20.sp, color = SpotifySubtext)

            !signedIn && cards.isEmpty() ->
                Text("Nothing from YouTube for $country yet", fontSize = 20.sp, color = SpotifySubtext)

            else ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    if (signedIn) {
                        gridItems(accountCardsNow) { card ->
                            TvLibraryCard(
                                title = card.title,
                                artwork = card.artwork,
                                onClick = { onOpenCard(card) },
                            )
                        }
                    } else {
                        gridItems(cards) { card ->
                            TvLibraryCard(
                                title = card.title,
                                artwork = card.artwork,
                                onClick = { onOpenCard(card) },
                            )
                        }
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
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier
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
    pageFocus: FocusRequester,
    onPlayTrack: (Track) -> Unit,
    onPlayVideo: (Track) -> Unit,
    onOpenAlbum: (TvAlbumRef) -> Unit,
    onOpenArtist: (TvArtistRef) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    // Which of the four lists the results are read as: the search itself is one request for all of
    // them, so moving between the tabs never asks YouTube again.
    var tab by rememberSaveable { mutableStateOf("Songs") }
    val state by viewModel.searchScreenState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    fun runSearch() {
        val text = query.trim()
        if (text.isNotEmpty()) {
            viewModel.searchAll(text)
            viewModel.insertSearchHistory(text)
            focusManager.clearFocus()
        }
    }

    Column(Modifier.fillMaxSize().padding(top = 96.dp, start = 40.dp, end = 40.dp)) {
        Text("Search", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp),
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
                    // The field is the page's first thing, so Down from the bar comes here.
                    modifier = Modifier.fillMaxWidth().focusRequester(pageFocus),
                )
            }
            TvControlButton(onClick = { runSearch() }) {
                Icon(SimpIcons.Search, contentDescription = "Search")
            }
        }
        // One search, four lists: the songs are played, the videos are watched, and the albums and the
        // artists are each opened on a page of their own — an artist's page lists their top songs and
        // their albums.
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val counts =
                listOf(
                    "Songs" to state.searchSongsResult.size,
                    "Videos" to state.searchVideosResult.size,
                    "Albums" to state.searchAlbumsResult.size,
                    "Artists" to state.searchArtistsResult.size,
                )
            counts.forEach { (name, count) ->
                TvFilterChip(
                    label = if (count > 0) "$name ($count)" else name,
                    selected = tab == name,
                    onClick = { tab = name },
                )
            }
        }
        val empty =
            state.searchSongsResult.isEmpty() &&
                state.searchVideosResult.isEmpty() &&
                state.searchAlbumsResult.isEmpty() &&
                state.searchArtistsResult.isEmpty()
        when {
            tab == "Songs" && state.searchSongsResult.isNotEmpty() ->
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.searchSongsResult, key = { it.videoId }) { result: SongsResult ->
                        val track = result.toTrack()
                        TvTrackRow(
                            title = track.title,
                            artist = track.artists?.joinToString { it.name }.orEmpty(),
                            artwork = track.thumbnails?.lastOrNull()?.url,
                            onClick = { onPlayTrack(track) },
                        )
                    }
                }

            // The videos of the search: the same rows as the songs, played as VIDEO — the player is
            // asked for the video stream, and the player page draws the picture in the sleeve's place.
            tab == "Videos" && state.searchVideosResult.isNotEmpty() ->
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.searchVideosResult, key = { it.videoId }) { result: VideosResult ->
                        val track = result.toTrack()
                        TvTrackRow(
                            title = track.title,
                            artist = track.artists?.joinToString { it.name }.orEmpty(),
                            artwork = track.thumbnails?.lastOrNull()?.url,
                            onClick = { onPlayVideo(track) },
                        )
                    }
                }

            tab == "Albums" && state.searchAlbumsResult.isNotEmpty() ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    gridItems(state.searchAlbumsResult) { album: AlbumsResult ->
                        TvLibraryCard(
                            title = album.title,
                            artwork = album.thumbnails.lastOrNull()?.url,
                            onClick = {
                                onOpenAlbum(
                                    TvAlbumRef(album.browseId, album.title, album.thumbnails.lastOrNull()?.url),
                                )
                            },
                        )
                    }
                }

            tab == "Artists" && state.searchArtistsResult.isNotEmpty() ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    gridItems(state.searchArtistsResult) { artist: ArtistsResult ->
                        TvArtistCard(
                            name = artist.artist,
                            artwork = artist.thumbnails.lastOrNull()?.url,
                            onClick = {
                                onOpenArtist(
                                    TvArtistRef(artist.browseId, artist.artist, artist.thumbnails.lastOrNull()?.url),
                                )
                            },
                        )
                    }
                }

            else ->
                Text(
                    if (empty) {
                        if (query.isBlank()) "Search songs, videos, albums and artists" else "Nothing found for “$query”"
                    } else {
                        "No ${tab.lowercase()} for “$query”"
                    },
                    color = SpotifySubtext,
                    fontSize = 18.sp,
                )
        }
    }
}

/** One artist of a search or a page of their own: a round picture of them, and their name. */
@Composable
private fun TvArtistCard(
    name: String,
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
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape),
        )
        Text(
            name,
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

/**
 * An artist's own page, opened from a search result or a card: their picture, their name, their top
 * songs — each played from the list — and their albums, each opened on a page of its own.
 *
 * One browse of their page, read with the same "Song" label Home's rows are read with: its sections
 * come back as song rows and as album cards, so nothing here needs a second request.
 */
@Composable
private fun TvArtistScreen(
    artist: TvArtistRef,
    pageFocus: FocusRequester,
    onBack: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onOpenAlbum: (TvAlbumRef) -> Unit,
) {
    val homeRepository: HomeRepository = koinInject()
    var contents by remember(artist) { mutableStateOf<List<Content>>(emptyList()) }
    var loading by remember(artist) { mutableStateOf(true) }

    LaunchedEffect(artist) {
        loading = true
        homeRepository.getBrowsePage(artist.id, null, "Song").collect { result ->
            contents =
                if (result is Resource.Success) {
                    result.data?.contents.orEmpty()
                } else {
                    emptyList()
                }
            loading = false
        }
    }

    val songs = remember(contents) { contents.filter { it.videoId != null }.distinctBy { it.videoId } }
    val albums =
        remember(contents) {
            contents
                .filter { it.browseId?.startsWith("MPRE") == true }
                .distinctBy { it.browseId }
        }
    LaunchedEffect(Unit) {
        delay(140)
        // The page opens on its Back, so the songs and the albums below it are a press away.
        runCatching { pageFocus.requestFocus() }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(SpotifyBlack),
        contentPadding = PaddingValues(start = 40.dp, top = 96.dp, end = 40.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvControlButton(onClick = onBack, modifier = Modifier.focusRequester(pageFocus)) {
                    Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
                }
                Text("Artist", color = SpotifySubtext, fontSize = 18.sp)
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                AsyncImage(
                    model = artist.artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(160.dp).clip(CircleShape),
                )
                Column(Modifier.padding(bottom = 10.dp)) {
                    Text(
                        artist.name,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (loading) {
                            "Loading their songs…"
                        } else {
                            "${songs.size} songs • ${albums.size} albums"
                        },
                        color = SpotifySubtext,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        if (loading) {
            item {
                Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SpotifyGreen)
                }
            }
        }
        if (!loading && songs.isNotEmpty()) {
            item {
                Text("Top songs", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            itemsIndexed(songs) { _, content ->
                val track = content.toTrack()
                TvTrackRow(
                    title = track.title,
                    artist = track.artists?.joinToString { it.name }.orEmpty(),
                    artwork = track.thumbnails?.lastOrNull()?.url,
                    onClick = { onPlayTrack(track) },
                )
            }
        }
        if (!loading && albums.isNotEmpty()) {
            item {
                Text("Albums", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(albums) { content ->
                        TvSquareCard(
                            title = content.title,
                            artwork = content.thumbnails.lastOrNull()?.url,
                            onClick = {
                                content.browseId?.let { id ->
                                    onOpenAlbum(
                                        TvAlbumRef(id, content.title, content.thumbnails.lastOrNull()?.url),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
        if (!loading && songs.isEmpty() && albums.isEmpty()) {
            item {
                Text("Nothing to show for this artist", color = SpotifySubtext, fontSize = 18.sp)
            }
        }
    }
}

/**
 * An album's own page: the sleeve, the artist and its songs — each one played from the list, or the
 * whole album with Play all. Read from the album's own id, so a search result and an artist's card
 * both land on the same page.
 */
@Composable
private fun TvAlbumScreen(
    album: TvAlbumRef,
    pageFocus: FocusRequester,
    onBack: () -> Unit,
    onPlayTracks: (List<Track>, Int, String?) -> Unit,
) {
    val albumRepository: AlbumRepository = koinInject()
    var tracks by remember(album) { mutableStateOf<List<Track>>(emptyList()) }
    var artists by remember(album) { mutableStateOf("") }
    var loading by remember(album) { mutableStateOf(true) }
    val playAllFocus = remember { FocusRequester() }

    LaunchedEffect(album) {
        loading = true
        albumRepository.getAlbumData(album.id).collect { result ->
            if (result is Resource.Success) {
                tracks = result.data?.tracks.orEmpty()
                // The album IS the page's data — its artists are a list of their own, not an album
                // wrapped in one — and each of them is read by name.
                artists = result.data?.artists.orEmpty().joinToString { it.name }
            } else {
                tracks = emptyList()
            }
            loading = false
        }
    }
    LaunchedEffect(Unit) {
        delay(180)
        runCatching { playAllFocus.requestFocus() }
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
            TvControlButton(onClick = onBack, modifier = Modifier.focusRequester(pageFocus)) {
                Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
            }
            Text("Album", color = SpotifySubtext, fontSize = 18.sp)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            AsyncImage(
                model = album.artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(180.dp).clip(RoundedCornerShape(4.dp)),
            )
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(
                    album.title,
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    artists,
                    color = SpotifySubtext,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Button(
                    onClick = { if (tracks.isNotEmpty()) onPlayTracks(tracks, 0, null) },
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
                Text("This album has no songs to show", color = SpotifySubtext, fontSize = 18.sp)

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
                            onClick = { onPlayTracks(tracks, index, null) },
                        )
                    }
                }
        }
    }
}

@Composable
private fun TvPlaylistScreen(
    page: TvPlaylistRef,
    pageFocus: FocusRequester,
    onBack: () -> Unit,
    onPlayTracks: (List<Track>, Int, String?) -> Unit,
) {
    val songRepository: SongRepository = koinInject()
    var tracks by remember(page) { mutableStateOf<List<Track>>(emptyList()) }
    var continuation by remember(page) { mutableStateOf<String?>(null) }
    var loading by remember(page) { mutableStateOf(true) }
    // Which of the two buttons started the queue: the one that did is the filled one, and the other
    // goes back to a plain outline. Both filled made them read as two equal choices, when only one
    // describes what is actually playing.
    var startedShuffled by remember(page) { mutableStateOf(false) }
    val playAllFocus = remember { FocusRequester() }
    // The songs' own scroll. Once the list is scrolled, the sleeve, the name and the buttons shrink
    // and rise a little, giving the songs the room the header took; back at the top they return. The
    // reading comes from the list's scroll position and not from its height, so a header shrinking
    // under the list cannot then scroll it back the other way against itself.
    val listState = rememberLazyListState()
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val artworkSize by animateDpAsState(if (scrolled) 100.dp else 180.dp, label = "playlistArtwork")
    val headerTop by animateDpAsState(if (scrolled) 10.dp else 22.dp, label = "playlistHeaderTop")
    val titleSize by animateFloatAsState(if (scrolled) 22f else 32f, label = "playlistTitle")
    val buttonsTop by animateDpAsState(if (scrolled) 8.dp else 16.dp, label = "playlistButtons")
    val listTop by animateDpAsState(if (scrolled) 8.dp else 18.dp, label = "playlistListTop")

    LaunchedEffect(Unit) {
        delay(180)
        runCatching { playAllFocus.requestFocus() }
    }

    LaunchedEffect(page) {
        loading = true
        // The queue is built from the playlist itself, so a chart card's "VLPL…" browse id is
        // sent as the "PL…" id YouTube's queue takes.
        val endpoint = YouTubeWatchEndpoint(playlistId = page.playlistId.removePrefix("VL"))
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
            TvControlButton(onClick = onBack, modifier = Modifier.focusRequester(pageFocus)) {
                Icon(SimpIcons.ArrowBackIosNew, contentDescription = "Back")
            }
            Text("Playlist", color = SpotifySubtext, fontSize = 18.sp)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = headerTop),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            AsyncImage(
                model = page.artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(artworkSize).clip(RoundedCornerShape(4.dp)),
            )
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(
                    page.title,
                    color = Color.White,
                    fontSize = titleSize.sp,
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
                // Play all and Shuffle side by side: the same queue either way, and the second one
                // is the first one in a random order — the playlist had only the one button, so a
                // shuffled play meant pressing Play all and then finding the shuffle control in the
                // player.
                //
                // One filled, one outlined: whichever started the queue is filled, and the other is a
                // plain button beside it. Both filled read as two equal choices, when only one of
                // them says how the queue that is playing was built.
                Row(
                    Modifier.padding(top = buttonsTop),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val playAllNow: () -> Unit = {
                        startedShuffled = false
                        if (tracks.isNotEmpty()) onPlayTracks(tracks, 0, continuation)
                    }
                    val shuffleNow: () -> Unit = {
                        startedShuffled = true
                        if (tracks.isNotEmpty()) onPlayTracks(tracks.shuffled(), 0, continuation)
                    }
                    if (startedShuffled) {
                        OutlinedButton(
                            onClick = playAllNow,
                            modifier = Modifier.focusRequester(playAllFocus),
                        ) {
                            Text("Play all")
                        }
                        Button(onClick = shuffleNow) {
                            Icon(
                                SimpIcons.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text("Shuffle", modifier = Modifier.padding(start = 8.dp))
                        }
                    } else {
                        Button(
                            onClick = playAllNow,
                            modifier = Modifier.focusRequester(playAllFocus),
                        ) {
                            Text("Play all")
                        }
                        OutlinedButton(onClick = shuffleNow) {
                            Icon(
                                SimpIcons.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text("Shuffle", modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(listTop))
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
                    state = listState,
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

// The picture of a music video is Media3's own view of the session player, and the controls that call
// themselves up over it are linked to it: nothing of this page is drawn over the picture but them.
@Composable
private fun TvNowPlayingScreen(
    title: String,
    artist: String,
    artwork: Any?,
    isPlaying: Boolean,
    isLiked: Boolean,
    isShuffle: Boolean,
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
    glassBackdrop: Boolean,
    // A music video: the track HAS a video and the app is set to play it, so the picture takes the
    // sleeve's place on the page.
    isVideo: Boolean,
    shouldShowVideo: Boolean,
    blackout: Boolean,
    onToggleBlackout: () -> Unit,
) {
    val pageScope = rememberCoroutineScope()
    // The position, read HERE and not passed down from the shell: it moves every second the music
    // plays, and a value read at the top of the shell re-ran every page of it that often — Home's
    // shelves and cards included, which is what made the app feel slow with a song on. Only this page
    // asks for it, so only this page is recomposed when it moves.
    val timeline by timelineFlow.collectAsStateWithLifecycle()
    // Shouted once a track, not once a second: the page is recomposed on every tick above.
    val artistLabel = remember(artist) { artist.uppercase() }
    // A music video is ON the page and not beside the controls: the picture takes the whole of it, and
    // the controls lie over it. [isVideo] says the track has a picture, [shouldShowVideo] that the app
    // is set to play it.
    val picture = isVideo && shouldShowVideo
    // The queue's button, the lyrics' button and the first row of each: a panel that opens covers the
    // controls, and a panel that closes takes the focus it held with it — so the page has to carry the
    // focus INTO a panel and then hand it BACK. A focus left nowhere is the page where "nothing
    // highlights and nothing can be adjusted": its rows still draw, and no press reaches any of them.
    val queueButtonFocus = remember { FocusRequester() }
    val lyricsButtonFocus = remember { FocusRequester() }
    val queueFirstFocus = remember { FocusRequester() }
    val lyricsHeaderFocus = remember { FocusRequester() }
    BackHandler(enabled = showQueue) {
        onToggleQueue()
        pageScope.launch {
            delay(80)
            runCatching { queueButtonFocus.requestFocus() }
        }
    }
    BackHandler(enabled = showLyrics) {
        onToggleLyrics()
        pageScope.launch {
            delay(80)
            runCatching { lyricsButtonFocus.requestFocus() }
        }
    }
    // While the page is black, Back only brings the light back: a night screen that closed the
    // player would leave the user on the page behind it, which is where they did not ask to go.
    // Registered after the two above, so it is the one a Back press meets first.
    BackHandler(enabled = blackout) { onToggleBlackout() }
    val seekFocus = remember { FocusRequester() }
    // Every control of the page, each one linked to its neighbours BY NAME rather than left to the
    // D-pad's own search: a search that finds nothing leaves the press dead, and on a page laid out
    // as this one is — a bar, a row of controls and a tray inside it — that is what "cannot scroll to
    // anything" was. The links say exactly where each arrow goes, so none of them can be lost.
    val backFocus = remember { FocusRequester() }
    val heartFocus = remember { FocusRequester() }
    val shuffleFocus = remember { FocusRequester() }
    val previousFocus = remember { FocusRequester() }
    val nextFocus = remember { FocusRequester() }
    val repeatFocus = remember { FocusRequester() }
    val blackoutFocus = remember { FocusRequester() }
    // The play disc's focus, read on the page and not down in the tray: the disc's own highlight is
    // the ring drawn around it, and a white disc needs one that reads on white.
    var playFocused by remember { mutableStateOf(false) }
    // A music video fills the page and the controls lie over it, hidden: the picture is what the page
    // is for, and a sheet of buttons over it is a panel pasted on it. Any key on the remote brings
    // them back, and they go again a few seconds after the last press — so a video is watched, and
    // operated only when the user asks to operate it. A song has no picture to watch, so there the
    // controls stay exactly as they were.
    var controlsVisible by remember(picture) { mutableStateOf(!picture) }
    // Bumped by every press, so the timer below starts again from that press rather than from the
    // moment the controls were called up — the controls never leave while they are being used.
    var controlsTick by remember { mutableStateOf(0) }
    // The page itself holds the focus while the picture is bare: a press that lands with nothing
    // focused reaches nothing, so the controls could never be called back at all.
    val videoFocus = remember { FocusRequester() }
    LaunchedEffect(picture, controlsVisible, controlsTick, showQueue, showLyrics, blackout) {
        if (picture && controlsVisible && !showQueue && !showLyrics && !blackout) {
            delay(4_000)
            controlsVisible = false
        }
    }
    LaunchedEffect(picture, controlsVisible) {
        if (picture && !controlsVisible) {
            // After the controls have gone, so the page it hands the focus to is the one drawn.
            delay(60)
            runCatching { videoFocus.requestFocus() }
        }
    }
    LaunchedEffect(controlsVisible) {
        if (!controlsVisible) return@LaunchedEffect
        // The BAR takes the focus, not the play button: Left and Right on it are the ten-second
        // jumps, and until it was the element the screen opened on, the D-pad had to find it first —
        // which it never did, so the jumps could not be used at all. Play/pause is one press down.
        //
        // Asked AGAIN until it lands, not once: requestFocus returns whether it took, and a page
        // that is not laid out yet refuses — one refusal leaves nothing focused, and a page with
        // nothing focused has no highlight at all and no press that moves anywhere, because a
        // directional search with no element to start from has nowhere to go.
        var granted = false
        var tries = 0
        while (!granted && tries < 20) {
            delay(if (tries == 0) 160 else 80)
            tries++
            granted = runCatching { seekFocus.requestFocus() }.getOrDefault(false)
        }
    }
    // A panel is opened INTO, not behind: it covers the controls, so a focus kept on the button that
    // opened it leaves the highlight where nobody can see it and the panel's own rows out of reach.
    LaunchedEffect(showQueue) {
        if (showQueue) {
            delay(120)
            runCatching { queueFirstFocus.requestFocus() }
        }
    }
    LaunchedEffect(showLyrics) {
        if (showLyrics) {
            // After the panel has slid in (320 ms), so its header is laid out where the D-pad lands.
            delay(360)
            runCatching { lyricsHeaderFocus.requestFocus() }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(if (picture) Color.Black else SpotifyBlack)
            // Every press of the remote reaches the page before the control it lands on: that is what
            // wakes the controls, and what keeps them up while the user works them. The press that
            // wakes them is the only one they take — it is consumed, so the control it was aimed at
            // is not pressed as well by the same press.
            .then(
                if (picture) {
                    Modifier.onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            controlsTick++
                            if (controlsVisible) {
                                false
                            } else {
                                controlsVisible = true
                                true
                            }
                        } else {
                            false
                        }
                    }
                } else {
                    Modifier
                },
            )
            // Focusable only while the picture is bare: while the controls are drawn they are what
            // the D-pad moves between, and a page focusable behind them would be one more step on
            // the way to each control.
            .then(
                if (picture && !controlsVisible) {
                    Modifier.focusRequester(videoFocus).focusable()
                } else {
                    Modifier
                },
            ),
    ) {
        // The sleeve itself, full bleed and blurred, under a dark veil: the page then shows the
        // artwork THROUGH it instead of sitting on a flat black panel — the "liquid glass" backdrop.
        // Off in Settings › Appearance, where it is flat black exactly as the page was before.
        if (glassBackdrop && !picture) {
            // Oversized 1.15× because blur samples what is inside the node: an image exactly the
            // page's size smears its own border inward and leaves a bright rim around the dark page.
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.15f
                            scaleY = 1.15f
                        }.blur(64.dp),
            )
            // The veil. Without it a bright sleeve turns the page into a light one, and the white
            // title and controls on it stop reading — this keeps only a third of the art showing.
            Box(Modifier.fillMaxSize().background(SpotifyBlack.copy(alpha = 0.72f)))
        }

        // The picture of the music video, full screen: the video is what the page is for, so it takes
        // the whole of it — and the controls that call themselves up lie over it, not beside it.
        if (picture) {
            MediaPlayerViewWithSubtitle(
                modifier = Modifier.fillMaxSize(),
                playerName = Config.MAIN_PLAYER,
                // No subtitle track over a music video: the words are the lyrics panel's.
                shouldShowSubtitle = false,
                timelineState = timeline,
                isInPipMode = false,
                mainTextStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                translatedTextStyle = TextStyle(color = Color.White, fontSize = 13.sp),
            )
        }
        // The controls lie over the picture, so they need a dark ground of their own: white words on a
        // bright frame of a music video are unreadable, and this fades from the picture at the top to a
        // black floor under every control below it — which is what makes the title, the bar and the
        // transport legible whatever the video shows behind them.
        if (picture && controlsVisible) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                        ),
                    ),
            )
        }
    // The controls over the picture, drawn only while they are up: composed while hidden they would
    // still be focusable, and a press meant for the picture would move a control nobody can see.
    if (controlsVisible) Row(Modifier.fillMaxSize()) {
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
                TvControlButton(
                    onClick = onBack,
                    modifier =
                        Modifier.focusRequester(backFocus).focusProperties { down = seekFocus },
                ) {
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
                // The sleeve, on the page and over the picture too: a music video's picture is the
                // page's ground, and this row is the controls over it — one surface of the player is
                // all a video can be drawn on, so the sleeve is what the row shows.
                AsyncImage(
                    model = artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(176.dp).clip(RoundedCornerShape(4.dp)),
                )
                Column(
                    Modifier
                        .padding(bottom = 8.dp)
                        // Over a music video the words sit on the picture itself, so they carry a
                        // dark panel of their own: a white title over a bright frame of the video is
                        // the one thing that cannot be read. A song has its own sleeve there, so no
                        // panel is drawn for it — the words stay exactly as they were.
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (picture) Color.Black.copy(alpha = 0.50f) else Color.Transparent)
                        .padding(
                            start = if (picture) 16.dp else 0.dp,
                            end = if (picture) 16.dp else 0.dp,
                            top = if (picture) 10.dp else 0.dp,
                            bottom = if (picture) 10.dp else 8.dp,
                        ),
                ) {
                    Text(
                        "PLAYING FROM YOUR LIBRARY",
                        // Brighter over a video: the grey of the page reads as a smudge on a
                        // bright frame, and a white line is what the panel behind makes legible.
                        color = if (picture) Color.White.copy(alpha = 0.72f) else SpotifySubtext,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        title,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        // A black edge under the letters too: a bright sky in the video behind the
                        // title would otherwise swallow it, and the panel alone cannot cover every one.
                        style =
                            if (picture) {
                                TextStyle(shadow = Shadow(Color.Black, Offset(2f, 2f), 10f))
                            } else {
                                LocalTextStyle.current
                            },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        artistLabel,
                        // Same reason as the line above: the name is read on the video too.
                        color = if (picture) Color.White.copy(alpha = 0.88f) else SpotifySubtext,
                        style =
                            if (picture) {
                                TextStyle(shadow = Shadow(Color.Black, Offset(1f, 1f), 8f))
                            } else {
                                LocalTextStyle.current
                            },
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            TvSeekBar(
                current = timeline.current,
                total = timeline.total,
                onSeek = onSeek,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .focusRequester(seekFocus)
                        // Down is the transport, named: the bar's own Left and Right stay the jumps.
                        .focusProperties { down = playerFocus },
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatTime(timeline.current), color = SpotifySubtext, fontSize = 12.sp)
                Text(formatTime(timeline.total), color = SpotifySubtext, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The heart, and from it: Right walks the tray, Up the bar.
                TvControlButton(
                    onClick = onToggleLike,
                    modifier =
                        Modifier
                            .focusRequester(heartFocus)
                            .focusProperties {
                                up = seekFocus
                                right = shuffleFocus
                            },
                ) {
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
                        // The transport's own tray, drawn in the theme's surface rather than a fixed grey:
                        // a grey disc left on a navy or amber page is a piece of another theme.
                        .background(SpotifySurface)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Each of the five is linked both ways: the arrows walk the tray, leave it for
                    // the heart on the left and the queue on the right, and Up reaches the bar.
                    TvControlButton(
                        onClick = onShuffle,
                        size = 42.dp,
                        modifier =
                            Modifier
                                .focusRequester(shuffleFocus)
                                .focusProperties {
                                    up = seekFocus
                                    left = heartFocus
                                    right = previousFocus
                                },
                    ) {
                        Icon(
                            SimpIcons.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffle) SpotifyGreen else Color.White,
                        )
                    }
                    TvControlButton(
                        onClick = onPrevious,
                        size = 42.dp,
                        modifier =
                            Modifier
                                .focusRequester(previousFocus)
                                .focusProperties {
                                    up = seekFocus
                                    left = shuffleFocus
                                    right = playerFocus
                                },
                    ) {
                        Icon(SimpIcons.SkipPrevious, contentDescription = "Previous")
                    }
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            // A ring while it holds the focus: the page's one WHITE disc is the one
                            // control whose highlight is drawn as a faint white veil, so the disc
                            // that the page opens on, and that Play has to pass through, was the
                            // control that never looked focused at all.
                            .border(
                                if (playFocused) 3.dp else 0.dp,
                                SpotifyGreen,
                                CircleShape,
                            ).focusRequester(playerFocus)
                            .focusProperties {
                                up = seekFocus
                                left = previousFocus
                                right = nextFocus
                            }.onFocusChanged { playFocused = it.isFocused }
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.Black,
                        )
                    }
                    TvControlButton(
                        onClick = onNext,
                        size = 42.dp,
                        modifier =
                            Modifier
                                .focusRequester(nextFocus)
                                .focusProperties {
                                    up = seekFocus
                                    left = playerFocus
                                    right = repeatFocus
                                },
                    ) {
                        Icon(SimpIcons.SkipNext, contentDescription = "Next")
                    }
                    TvControlButton(
                        onClick = onRepeat,
                        size = 42.dp,
                        modifier =
                            Modifier
                                .focusRequester(repeatFocus)
                                .focusProperties {
                                    up = seekFocus
                                    left = nextFocus
                                    right = queueButtonFocus
                                },
                    ) {
                        Icon(SimpIcons.Repeat, contentDescription = "Repeat")
                    }
                }
                Spacer(Modifier.weight(1f))
                TvControlButton(
                    onClick = onToggleQueue,
                    modifier =
                        Modifier
                            .focusRequester(queueButtonFocus)
                            .focusProperties {
                                up = seekFocus
                                left = repeatFocus
                                right = lyricsButtonFocus
                            },
                ) {
                    Icon(SimpIcons.QueueMusic, contentDescription = "Queue")
                }
                TvControlButton(
                    onClick = onToggleLyrics,
                    modifier =
                        Modifier
                            .focusRequester(lyricsButtonFocus)
                            .focusProperties {
                                up = seekFocus
                                left = queueButtonFocus
                                right = blackoutFocus
                            },
                ) {
                    Icon(SimpIcons.Lyrics, contentDescription = "Lyrics")
                }
                // Blackout: the page goes black and the player is left running. Lit in the theme's accent
                // while it is on, the same way a lit shuffle marks itself beside it.
                TvControlButton(
                    onClick = onToggleBlackout,
                    modifier =
                        Modifier
                            .focusRequester(blackoutFocus)
                            .focusProperties {
                                up = seekFocus
                                left = lyricsButtonFocus
                            },
                ) {
                    Icon(
                        SimpIcons.DarkMode,
                        contentDescription = "Blackout",
                        tint = if (blackout) SpotifyGreen else Color.White,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
        }

        if (showQueue) {
            Column(
                Modifier
                    .width(380.dp)
                    .fillMaxHeight()
                    // Half-transparent, so the blurred sleeve still reads behind the queue: an
                    // opaque panel would be a black bar down the side of a glass page.
                    .background(SpotifyBlack.copy(alpha = 0.80f))
                    .padding(20.dp),
            ) {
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
                                // The first row takes the focus as the panel opens, so the D-pad
                                // lands inside the queue and not on the page behind it.
                                modifier = if (index == 0) Modifier.focusRequester(queueFirstFocus) else Modifier,
                                onClick = { onQueueItem(index) },
                            )
                        }
                    }
                }
            }
        }
    }

        // Lyrics rise from the bottom edge as a panel of their own, over the page, instead of as a
        // column at its right edge: the words are what the page is FOR while a song plays, and a
        // panel that slides up is reachable without leaving the artwork and the controls.
        AnimatedVisibility(
            visible = showLyrics,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            // Up from the bottom edge and back down to it: a fade in place reads as the page itself
            // flickering, because nothing moves towards where the lyrics were opened from.
            enter =
                slideInVertically(animationSpec = tween(320)) { it } +
                    fadeIn(tween(320)),
            exit =
                slideOutVertically(animationSpec = tween(240)) { it } +
                    fadeOut(tween(240)),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    // Rounded at the top only: the square edge of a panel that rises from the bottom
                    // is off screen, and squaring the top would make it a card pasted on the page.
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(SpotifyBackground)
                    .padding(horizontal = 48.dp, vertical = 18.dp),
            ) {
                // The panel's own header takes the focus when it opens: the panel covers the controls
                // below it, so this is the one place in it that is lit without hunting, and Down from
                // here walks the lines themselves — every one of them still seeks on OK.
                var lyricsHeaderFocused by remember { mutableStateOf(false) }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (lyricsHeaderFocused) SpotifySurfaceHover else Color.Transparent)
                        .border(
                            if (lyricsHeaderFocused) 2.dp else 0.dp,
                            if (lyricsHeaderFocused) Color.White else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        ).onFocusChanged { lyricsHeaderFocused = it.isFocused }
                        .focusRequester(lyricsHeaderFocus)
                        .focusable()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Lyrics", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                if (lyricsData == null) {
                    Text("No lyrics for this song", color = SpotifySubtext, fontSize = 16.sp)
                } else {
                    // The same renderer as before, so every line still seeks on OK: only where the
                    // lyrics sit has changed. Its own scroll follows the playhead at frame rate.
                    LyricsView(
                        lyricsData = lyricsData,
                        timeLine = timelineFlow,
                        // Back to milliseconds for this screen's seek: a line comes out of the
                        // renderer as 0..100 of the track, and onSeek is what the page takes.
                        onLineClick = { fraction ->
                            onSeek((fraction / 100f * timeline.total.toFloat()).toLong())
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        showScrollShadows = false,
                        backgroundColor = SpotifyBackground,
                    )
                }
            }
        }

        // Blackout: the whole page painted black while the player is left exactly as it was, so the
        // music carries on and the screen stops being a light in a dark room. Declared last, so it
        // covers the queue and the lyrics too.
        //
        // ANY key down turns it off, not just OK and Back: a remote's first press is whatever
        // button the hand lands on, and a night screen that only answered one of them read as dead.
        //
        // Turned off on the NEXT FRAME, never inside the key event: losing the overlay mid-event
        // hands the focus to whatever is behind, and Compose re-dispatches the very same press to it
        // — the button that woke the page then also pressed it, and the page left under the user.
        // Consuming it and waiting a frame means the press that wakes the page does nothing else,
        // and only Back ever leaves the page.
        //
        // Focused, not clickable: on a remote the press IS the key event, and a clickable overlay
        // would see the same OK as a click as well and toggle twice — in and out at once.
        if (blackout) {
            val wakeScope = rememberCoroutineScope()
            val exitFocus = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { exitFocus.requestFocus() } }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .focusRequester(exitFocus)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            wakeScope.launch {
                                withFrameNanos { }
                                onToggleBlackout()
                                // The overlay leaves with the focus: give it back to the play
                                // button, or the page returns with a D-pad that does nothing.
                                delay(60)
                                runCatching { playerFocus.requestFocus() }
                            }
                            true
                        } else {
                            false
                        }
                    }.focusable(),
            )
        }
    }
}

@Composable
private fun TvQueueRow(
    title: String,
    artist: String,
    artwork: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "controlFocus")
    Box(
        modifier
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
    // The caller's modifier goes on the FOCUSABLE node, not on this column: a FocusRequester put
    // on a node that is not itself focusable never attaches, and requesting it silently does
    // nothing — which is what made the ten-second jumps unreachable.
    Column(Modifier.fillMaxWidth()) {
        Box(
            modifier
                .height(30.dp)
                .onFocusChanged { focused = it.isFocused }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) {
                        false
                    } else {
                        when (event.key) {
                            // Ten seconds either way, clamped to the track: a jump past the start
                            // is the start, and past the end is left to the player's own end.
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
                    .height(if (focused) 6.dp else 3.dp)
                    .background(if (focused) Color.White.copy(alpha = 0.35f) else SpotifyLine),
            ) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color.White))
            }
        }
        // What Left and Right do, under the bar — the height is reserved either way, so focusing
        // the bar never shifts the page under it. The page had nothing that said a ten-second jump
        // existed, and a control nobody is told about is a control nobody uses.
        Row(
            Modifier.fillMaxWidth().height(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (focused) "◀ 10 seconds" else "",
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
            )
            Text(
                if (focused) "10 seconds ▶" else "",
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
            )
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
