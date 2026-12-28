package io.github.tvfork.music

import android.content.BroadcastReceiver
import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.tv.TvContract
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.SongRepository
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.expect.ui.PlayOnTvRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.context.GlobalContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * The app's rows on the Android TV home screen: "Continue listening" and "Your mixes".
 *
 * The home screen draws channels from Android's TvProvider, not widgets — a channel is a row of
 * cards (preview programs) that the launcher reads as they were last published, so everything a
 * card needs is written ahead of time: title, artist, artwork (cached locally and served by
 * [ChannelArtProvider]) and the intent that plays it ([ChannelPlayRequest]).
 *
 * Both rows are built only from what the TV already knows: the queue the service saves with the
 * place it was left in, and the songs the local library has played. Nothing here prints the
 * network or the account; a row is written when the app opens and whenever the playing song
 * changes, and a row with nothing to show is not created at all.
 */

/** What a channel card plays when it is picked. */
internal data class ChannelPlayRequest(
    val videoId: String,
    val title: String,
    val artist: String = "",
    val artwork: String? = null,
    val durationSeconds: Int = 0,
    val positionMs: Long = 0,
)

/** The intent the home screen sends when a card of our channels is picked. */
internal const val ACTION_TV_CHANNEL = "io.github.tvfork.music.action.TV_CHANNEL"
private const val EXTRA_VIDEO_ID = "channel_video_id"
private const val EXTRA_TITLE = "channel_title"
private const val EXTRA_ARTIST = "channel_artist"
private const val EXTRA_ARTWORK = "channel_artwork"
private const val EXTRA_DURATION = "channel_duration"
private const val EXTRA_POSITION = "channel_position"

/** Cards on their way from the launcher's intent to the shell. The newest wins, and it waits. */
internal object TvChannelInbox {
    val requests =
        MutableSharedFlow<ChannelPlayRequest>(
            replay = 1,
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
}

internal fun Intent.toChannelPlayRequest(): ChannelPlayRequest? {
    if (action != ACTION_TV_CHANNEL) return null
    val videoId = getStringExtra(EXTRA_VIDEO_ID)?.takeIf { it.isNotBlank() } ?: return null
    return ChannelPlayRequest(
        videoId = videoId,
        title = getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Unknown title" },
        artist = getStringExtra(EXTRA_ARTIST).orEmpty(),
        artwork = getStringExtra(EXTRA_ARTWORK)?.takeIf { it.isNotBlank() },
        durationSeconds = getLongExtra(EXTRA_DURATION, 0L).toInt(),
        positionMs = getLongExtra(EXTRA_POSITION, 0L).coerceAtLeast(0L),
    )
}

/** The shell's own player takes the same description it takes from a phone's "Play on TV". */
internal fun ChannelPlayRequest.toPlayOnTvRequest(): PlayOnTvRequest =
    PlayOnTvRequest(
        videoId = videoId,
        title = title,
        artist = artist,
        thumbnail = artwork,
        durationSeconds = durationSeconds.takeIf { it > 0 },
        positionMs = positionMs.coerceAtLeast(0L),
        isVideo = false,
        from = "",
    )

private fun channelPlayIntentUri(
    context: Context,
    request: ChannelPlayRequest,
): String =
    Intent(context, MainActivity::class.java)
        .apply {
            action = ACTION_TV_CHANNEL
            putExtra(EXTRA_VIDEO_ID, request.videoId)
            putExtra(EXTRA_TITLE, request.title)
            putExtra(EXTRA_ARTIST, request.artist)
            putExtra(EXTRA_ARTWORK, request.artwork.orEmpty())
            putExtra(EXTRA_DURATION, request.durationSeconds.toLong())
            putExtra(EXTRA_POSITION, request.positionMs)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }.toUri(Intent.URI_INTENT_SCHEME)

/** One card of a channel, before it is written into TvProvider. */
private data class ChannelCard(
    val providerId: String,
    val type: Int,
    val title: String,
    val description: String,
    val artworkUrl: String?,
    val durationMillis: Long?,
    val play: ChannelPlayRequest,
    val weight: Int,
)

private data class Seed(
    val videoId: String,
    val title: String,
    val artist: String,
    val artwork: String?,
    val durationSeconds: Int,
)

private fun Track.toSeed(): Seed? {
    if (videoId.isBlank() || title.isBlank()) return null
    return Seed(
        videoId = videoId,
        title = title,
        artist = artists?.mapNotNull { it.name }?.filter { it.isNotBlank() }?.joinToString(", ").orEmpty(),
        artwork = thumbnails?.lastOrNull()?.url,
        durationSeconds = durationSeconds ?: 0,
    )
}

private fun SongEntity.toSeed(): Seed? {
    if (videoId.isBlank() || title.isBlank()) return null
    return Seed(
        videoId = videoId,
        title = title,
        artist = artistName?.filter { it.isNotBlank() }?.joinToString(", ").orEmpty(),
        artwork = thumbnails?.takeIf { it.isNotBlank() },
        durationSeconds = durationSeconds,
    )
}

object HomeChannels {
    private const val TAG = "HomeChannels"
    private const val CONTINUE_KEY = "continue_listening"
    private const val MIXES_KEY = "your_mixes"
    private const val CONTINUE_NAME = "Continue listening"
    private const val MIXES_NAME = "Your mixes"
    private const val MAX_CARDS = 5
    private const val MAX_MIX_SEEDS = 30
    private const val MIN_RESUME_MS = 5_000L
    private const val MIN_RESUME_TAIL_MS = 10_000L

    private const val PREFS = "home_channels"
    private const val REMOVED_KEY = "removed_programs"

    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Refreshes both rows in the background; safe to call as often as the app changes what plays. */
    fun refresh(context: Context) {
        val app = context.applicationContext
        scope.launch {
            runCatching { publish(app) }.onFailure {
                Logger.w(TAG, "library channels not updated: ${it.message}")
            }
        }
    }

    /** The home screen told us the user removed a card; it is not to be put back. */
    fun suppress(
        context: Context,
        providerId: String,
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val removed = prefs.getStringSet(REMOVED_KEY, emptySet()).orEmpty() + providerId
        prefs.edit().putStringSet(REMOVED_KEY, removed).apply()
    }

    private fun removedPrograms(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(REMOVED_KEY, emptySet()).orEmpty()

    private suspend fun publish(context: Context) =
        mutex.withLock {
            val koin = GlobalContext.get()
            val dataStoreManager: DataStoreManager = koin.get()
            val songRepository: SongRepository = koin.get()

            val continueCards = continueListeningCards(dataStoreManager, songRepository)
            val mixes = mixCards(dataStoreManager, songRepository)
            val existing =
                runCatching { existingChannels(context) }.getOrElse {
                    Logger.w(TAG, "could not read the home screen channels: ${it.message}")
                    return@withLock
                }
            val continueChannel =
                existing[CONTINUE_KEY] ?: if (continueCards.isNotEmpty()) createChannel(context, CONTINUE_KEY, CONTINUE_NAME) else null
            val mixesChannel =
                existing[MIXES_KEY] ?: if (mixes.isNotEmpty()) createChannel(context, MIXES_KEY, MIXES_NAME) else null

            val keepArt = mutableSetOf(FALLBACK_ART)
            if (continueChannel != null) {
                syncPrograms(context, continueChannel, continueCards, keepArt)
            }
            if (mixesChannel != null) {
                syncPrograms(context, mixesChannel, mixes, keepArt)
            }
            pruneArt(context, keepArt)
        }

    // ----- what the rows show -------------------------------------------------------------

    private suspend fun continueListeningCards(
        dataStoreManager: DataStoreManager,
        songRepository: SongRepository,
    ): List<ChannelCard> {
        val recentId = runCatching { dataStoreManager.recentMediaId.first() }.getOrDefault("")
        val savedPosition = runCatching { dataStoreManager.recentPosition.first().toLongOrNull() ?: 0L }.getOrDefault(0L)
        val queue = savedQueue(songRepository)
        val queueIndex = queue.indexOfFirst { it.videoId == recentId }
        val cards = mutableListOf<ChannelCard>()
        val used = mutableSetOf<String>()

        fun add(
            seed: Seed?,
            positionMs: Long,
            prefix: String,
        ) {
            if (seed == null || cards.size >= MAX_CARDS || !used.add(seed.videoId)) return
            cards +=
                ChannelCard(
                    providerId = "$prefix:${seed.videoId}",
                    type = TvContract.PreviewPrograms.TYPE_TRACK,
                    title = seed.title,
                    // The place playback was left is only worth saying for the card that resumes it.
                    description = if (positionMs > 0) "Resume · ${seed.artist}" else seed.artist,
                    artworkUrl = seed.artwork,
                    durationMillis = seed.durationSeconds.takeIf { it > 0 }?.times(1000L),
                    play =
                        ChannelPlayRequest(
                            videoId = seed.videoId,
                            title = seed.title,
                            artist = seed.artist,
                            artwork = seed.artwork,
                            durationSeconds = seed.durationSeconds,
                            positionMs = positionMs,
                        ),
                    weight = MAX_CARDS - cards.size,
                )
        }

        // The song playback stopped on, at the place it stopped: the service saves both as it plays.
        val current =
            if (queueIndex >= 0) {
                queue[queueIndex].toSeed()
            } else if (recentId.isNotBlank()) {
                runCatching { songRepository.getSongById(recentId).first() }.getOrNull()?.toSeed()
            } else {
                null
            }
        if (current != null) {
            val durationMs = current.durationSeconds * 1000L
            val resumeAt =
                savedPosition.takeIf {
                    it >= MIN_RESUME_MS && (durationMs <= 0L || it <= durationMs - MIN_RESUME_TAIL_MS)
                } ?: 0L
            add(current, resumeAt, "continue")
        }
        // Then what the queue would play after it.
        if (queueIndex >= 0) {
            for (index in (queueIndex + 1) until queue.size) {
                add(queue[index].toSeed(), 0L, "next")
                if (cards.size >= MAX_CARDS) break
            }
        }
        // With no queue saved (or a short one) the local library fills the row: most played first,
        // then the songs added last.
        if (cards.size < MAX_CARDS) {
            runCatching { songRepository.getMostPlayedSongs().first() }.getOrDefault(emptyList())
                .forEach { add(it.toSeed(), 0L, "played") }
        }
        if (cards.size < MAX_CARDS) {
            runCatching { songRepository.getAllSongs(MAX_CARDS * 2).first() }.getOrDefault(emptyList())
                .forEach { add(it.toSeed(), 0L, "recent") }
        }
        return cards
    }

    private suspend fun mixCards(
        dataStoreManager: DataStoreManager,
        songRepository: SongRepository,
    ): List<ChannelCard> {
        val recentId = runCatching { dataStoreManager.recentMediaId.first() }.getOrDefault("")
        val queue = savedQueue(songRepository)
        val queueIndex = queue.indexOfFirst { it.videoId == recentId }

        val candidates = mutableListOf<Seed>()
        if (queueIndex >= 0) {
            queue.drop(queueIndex).mapNotNullTo(candidates) { it.toSeed() }
        } else {
            queue.mapNotNullTo(candidates) { it.toSeed() }
        }
        runCatching { songRepository.getMostPlayedSongs().first() }.getOrDefault(emptyList())
            .mapNotNullTo(candidates) { it.toSeed() }
        runCatching { songRepository.getAllSongs(MAX_MIX_SEEDS).first() }.getOrDefault(emptyList())
            .mapNotNullTo(candidates) { it.toSeed() }

        // One mix per artist: the radio a card starts is seeded by the song, and two cards of the
        // same artist would be two very nearly identical radios.
        val cards = mutableListOf<ChannelCard>()
        val seenArtists = mutableSetOf<String>()
        for (seed in candidates) {
            if (cards.size >= MAX_CARDS) break
            val label = seed.artist.ifBlank { seed.title }.trim()
            if (label.isBlank()) continue
            val key = label.lowercase()
            if (!seenArtists.add(key)) continue
            cards +=
                ChannelCard(
                    providerId = "mix:${seed.videoId}",
                    type = TvContract.PreviewPrograms.TYPE_STATION,
                    title = "$label Mix",
                    description = "Radio from ${seed.title}",
                    artworkUrl = seed.artwork,
                    durationMillis = null,
                    play =
                        ChannelPlayRequest(
                            videoId = seed.videoId,
                            title = seed.title,
                            artist = seed.artist,
                            artwork = seed.artwork,
                            durationSeconds = seed.durationSeconds,
                            positionMs = 0L,
                        ),
                    weight = MAX_CARDS - cards.size,
                )
        }
        return cards
    }

    private suspend fun savedQueue(songRepository: SongRepository): List<Track> =
        runCatching {
            songRepository.getSavedQueue().first().orEmpty().flatMap { it.listTrack }
        }.getOrDefault(emptyList())

    // ----- TvProvider ---------------------------------------------------------------------

    private fun existingChannels(context: Context): Map<String, Long> {
        val found = mutableMapOf<String, Long>()
        context.contentResolver
            .query(TvContract.Channels.CONTENT_URI, null, null, null, null)
            ?.use { cursor ->
                val idColumn = cursor.getColumnIndex("_id")
                val packageColumn = cursor.getColumnIndex("package_name")
                val keyColumn = cursor.getColumnIndex(TvContract.Channels.COLUMN_INTERNAL_PROVIDER_ID)
                while (cursor.moveToNext()) {
                    if (idColumn < 0 || keyColumn < 0) break
                    val packageName = if (packageColumn >= 0) cursor.getString(packageColumn) else null
                    val key = cursor.getString(keyColumn) ?: continue
                    if (packageName == context.packageName && key in setOf(CONTINUE_KEY, MIXES_KEY)) {
                        found[key] = cursor.getLong(idColumn)
                    }
                }
            }
        return found
    }

    private fun createChannel(
        context: Context,
        key: String,
        name: String,
    ): Long? {
        val resolver = context.contentResolver
        val values =
            ContentValues().apply {
                put(TvContract.Channels.COLUMN_TYPE, TvContract.Channels.TYPE_PREVIEW)
                put(TvContract.Channels.COLUMN_DISPLAY_NAME, name)
                put(TvContract.Channels.COLUMN_APP_LINK_INTENT_URI, appLinkIntentUri(context))
                put(TvContract.Channels.COLUMN_INTERNAL_PROVIDER_ID, key)
            }
        val uri = runCatching { resolver.insert(TvContract.Channels.CONTENT_URI, values) }.getOrElse {
            Logger.w(TAG, "channel $key not created: ${it.message}")
            return null
        } ?: return null
        val channelId = ContentUris.parseId(uri)
        storeChannelLogo(context, channelId)
        // The first channel a package asks for is approved straight away; the second is reviewed
        // by the system (or shown to the user) on the same request.
        runCatching { TvContract.requestChannelBrowsable(context, channelId) }.onFailure {
            Logger.w(TAG, "channel $key not requested browsable: ${it.message}")
        }
        Logger.i(TAG, "channel $key created ($channelId)")
        return channelId
    }

    private fun appLinkIntentUri(context: Context): String =
        Intent(context, MainActivity::class.java)
            .apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_LAUNCHER)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }.toUri(Intent.URI_INTENT_SCHEME)

    private fun storeChannelLogo(
        context: Context,
        channelId: Long,
    ) {
        runCatching {
            val size = 160
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            // Opaque: the home screen draws the logo under a circular mask.
            canvas.drawColor(Color.parseColor("#121212"))
            context.getDrawable(R.drawable.tv_icon)?.let { logo ->
                val inset = size / 6
                logo.setBounds(inset, inset, size - inset, size - inset)
                logo.draw(canvas)
            }
            context.contentResolver.openOutputStream(TvContract.buildChannelLogoUri(channelId))?.use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            bitmap.recycle()
        }.onFailure { Logger.w(TAG, "channel logo not stored: ${it.message}") }
    }

    private data class ExistingProgram(
        val id: Long,
        val signature: String,
    )

    private fun syncPrograms(
        context: Context,
        channelId: Long,
        cards: List<ChannelCard>,
        keepArt: MutableSet<String>,
    ) {
        val resolver = context.contentResolver
        val removed = removedPrograms(context)
        // A card the user took off the home screen stays off.
        val wanted = cards.filterNot { it.providerId in removed }
        val valuesList = wanted.map { card -> card to card.toContentValues(context, channelId, keepArt) }

        val existing = mutableMapOf<String, ExistingProgram>()
        runCatching {
            val uri = TvContract.PreviewPrograms.CONTENT_URI.buildUpon().appendQueryParameter("channel", channelId.toString()).build()
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val idColumn = cursor.getColumnIndex("_id")
                val providerColumn = cursor.getColumnIndex(TvContract.PreviewPrograms.COLUMN_INTERNAL_PROVIDER_ID)
                if (idColumn < 0 || providerColumn < 0) return@use
                while (cursor.moveToNext()) {
                    val providerId = cursor.getString(providerColumn) ?: continue
                    existing[providerId] =
                        ExistingProgram(
                            id = cursor.getLong(idColumn),
                            signature = programSignature(cursor),
                        )
                }
            }
        }.onFailure { Logger.w(TAG, "could not read channel $channelId's cards: ${it.message}") }

        val wantedIds = wanted.mapTo(mutableSetOf()) { it.providerId }
        existing.forEach { (providerId, program) ->
            if (providerId !in wantedIds) {
                runCatching {
                    resolver.delete(ContentUris.withAppendedId(TvContract.PreviewPrograms.CONTENT_URI, program.id), null, null)
                }
            }
        }
        valuesList.forEach { (card, values) ->
            val current = existing[card.providerId]
            val signature = valuesSignature(values)
            runCatching {
                if (current == null) {
                    resolver.insert(TvContract.PreviewPrograms.CONTENT_URI, values)
                } else if (current.signature != signature) {
                    resolver.update(ContentUris.withAppendedId(TvContract.PreviewPrograms.CONTENT_URI, current.id), values, null, null)
                }
            }.onFailure { Logger.w(TAG, "card ${card.providerId} not published: ${it.message}") }
        }
    }

    private fun programSignature(cursor: Cursor): String =
        listOf(
            TvContract.PreviewPrograms.COLUMN_TITLE,
            TvContract.PreviewPrograms.COLUMN_SHORT_DESCRIPTION,
            TvContract.PreviewPrograms.COLUMN_POSTER_ART_URI,
            TvContract.PreviewPrograms.COLUMN_INTENT_URI,
            TvContract.PreviewPrograms.COLUMN_TYPE,
            TvContract.PreviewPrograms.COLUMN_WEIGHT,
            TvContract.PreviewPrograms.COLUMN_DURATION_MILLIS,
        ).joinToString("|") { column ->
            val index = cursor.getColumnIndex(column)
            if (index < 0) "" else cursor.getString(index).orEmpty()
        }

    private fun valuesSignature(values: ContentValues): String =
        listOf(
            TvContract.PreviewPrograms.COLUMN_TITLE,
            TvContract.PreviewPrograms.COLUMN_SHORT_DESCRIPTION,
            TvContract.PreviewPrograms.COLUMN_POSTER_ART_URI,
            TvContract.PreviewPrograms.COLUMN_INTENT_URI,
            TvContract.PreviewPrograms.COLUMN_TYPE,
            TvContract.PreviewPrograms.COLUMN_WEIGHT,
            TvContract.PreviewPrograms.COLUMN_DURATION_MILLIS,
        ).joinToString("|") { column -> values.getAsString(column).orEmpty() }

    private fun ChannelCard.toContentValues(
        context: Context,
        channelId: Long,
        keepArt: MutableSet<String>,
    ): ContentValues =
        ContentValues().apply {
            put(TvContract.PreviewPrograms.COLUMN_CHANNEL_ID, channelId)
            put(TvContract.PreviewPrograms.COLUMN_TYPE, type)
            put(TvContract.PreviewPrograms.COLUMN_TITLE, title)
            put(TvContract.PreviewPrograms.COLUMN_SHORT_DESCRIPTION, description)
            put(TvContract.PreviewPrograms.COLUMN_POSTER_ART_ASPECT_RATIO, TvContract.PreviewPrograms.ASPECT_RATIO_1_1)
            put(TvContract.PreviewPrograms.COLUMN_INTENT_URI, channelPlayIntentUri(context, play))
            put(TvContract.PreviewPrograms.COLUMN_INTERNAL_PROVIDER_ID, providerId)
            put(TvContract.PreviewPrograms.COLUMN_WEIGHT, weight)
            durationMillis?.let { put(TvContract.PreviewPrograms.COLUMN_DURATION_MILLIS, it) }
            cachedArtUri(context, artworkUrl, keepArt)?.let { put(TvContract.PreviewPrograms.COLUMN_POSTER_ART_URI, it) }
        }

    // ----- artwork ------------------------------------------------------------------------

    private const val ART_DIR = "channel_art"
    private const val FALLBACK_ART = "app_icon.png"

    private fun artDir(context: Context): File = File(context.filesDir, ART_DIR).apply { mkdirs() }

    private fun artAuthority(context: Context): String = "${context.packageName}.channelart"

    private fun cachedArtUri(
        context: Context,
        url: String?,
        keep: MutableSet<String>,
    ): String? {
        val dir = artDir(context)
        if (!url.isNullOrBlank()) {
            val name = "${hashName(url)}.img"
            val file = File(dir, name)
            if (file.length() <= 0L) {
                runCatching { downloadArtwork(url, file) }.onFailure { file.delete() }
            }
            if (file.length() > 0L) {
                keep += name
                return "content://${artAuthority(context)}/$name"
            }
        }
        // No artwork to fetch (or it failed): the app's own mark keeps the card readable.
        val fallback = runCatching { ensureFallbackArt(context) }.getOrNull() ?: return null
        keep += fallback
        return "content://${artAuthority(context)}/$fallback"
    }

    private fun ensureFallbackArt(context: Context): String {
        val file = File(artDir(context), FALLBACK_ART)
        if (file.length() > 0L) return FALLBACK_ART
        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#121212"))
        context.getDrawable(R.drawable.tv_icon)?.let { mark ->
            val inset = size / 5
            mark.setBounds(inset, inset, size - inset, size - inset)
            mark.draw(canvas)
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return FALLBACK_ART
    }

    private fun downloadArtwork(
        url: String,
        target: File,
    ) {
        val connection =
            (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 8_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "SimpMusicTV")
            }
        val temp = File(target.parentFile, "${target.name}.part")
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            connection.inputStream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (temp.length() <= 0L) error("empty image")
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        } finally {
            temp.delete()
            connection.disconnect()
        }
    }

    private fun pruneArt(
        context: Context,
        keep: Set<String>,
    ) {
        runCatching {
            artDir(context).listFiles()?.forEach { file ->
                if (file.name !in keep) file.delete()
            }
        }
    }

    private fun hashName(value: String): String =
        MessageDigest
            .getInstance("SHA-1")
            .digest(value.toByteArray())
            .take(12)
            .joinToString("") { "%02x".format(it) }
}

/**
 * Serves the card artwork the home screen asks for, read-only and without permission: the channel
 * cards live in the system TvProvider, and the launcher fetches their pictures by URI from its own
 * process. Only files in the channel art folder are served, by bare name.
 */
class ChannelArtProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String = "image/*"

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        val file = fileFor(uri) ?: return null
        val columns = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val cursor = android.database.MatrixCursor(columns)
        cursor.addRow(
            columns.map<String, Any?> { column ->
                when (column) {
                    OpenableColumns.DISPLAY_NAME -> file.name
                    OpenableColumns.SIZE -> file.length()
                    else -> null
                }
            }.toTypedArray(),
        )
        return cursor
    }

    override fun openFile(
        uri: Uri,
        mode: String,
    ): ParcelFileDescriptor? {
        val file = fileFor(uri) ?: return null
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri? = null

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    private fun fileFor(uri: Uri): File? {
        val context = context ?: return null
        val name = uri.lastPathSegment ?: return null
        if (name.isEmpty() || name.contains('/') || name.contains("..")) return null
        val file = File(File(context.filesDir, "channel_art"), name)
        return file.takeIf { it.isFile }
    }
}

/** A card removed from the home screen: drop it from the provider and remember not to re-add it. */
class ChannelProgramRemovedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != TvContract.ACTION_PREVIEW_PROGRAM_BROWSABLE_DISABLED) return
        val programId = intent.getLongExtra(TvContract.EXTRA_PREVIEW_PROGRAM_ID, -1L)
        if (programId <= 0L) return
        val resolver = context.applicationContext.contentResolver
        val programUri = ContentUris.withAppendedId(TvContract.PreviewPrograms.CONTENT_URI, programId)
        var providerId: String? = null
        runCatching {
            resolver
                .query(programUri, arrayOf(TvContract.PreviewPrograms.COLUMN_INTERNAL_PROVIDER_ID), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) providerId = cursor.getString(0)
                }
            resolver.delete(programUri, null, null)
        }.onFailure { Logger.w("HomeChannels", "removed card $programId not dropped: ${it.message}") }
        providerId?.takeIf { it.isNotBlank() }?.let { HomeChannels.suppress(context, it) }
    }
}
