package io.github.tvfork.music

import android.content.Context
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail
import com.maxrave.simpmusic.expect.ui.PlayOnTvRequest
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * "Play on TV" as the TV sees it (#2901): a phone on the same Wi-Fi hands its song over, and the TV
 * plays it. The transport is the shared PlayOnTv channel (`expect/ui/PlayOnTv.kt`); this file is the
 * part only the TV has — where a hand-over waits for the shell, and who is allowed to hand one over.
 */

/** Hand-overs on their way from the receiver to the shell. The newest wins: one is enough. */
object PlayOnTvInbox {
    val requests =
        MutableSharedFlow<PlayOnTvRequest>(
            extraBufferCapacity = 4,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
}

private const val PLAY_ON_TV_PREFS = "play_on_tv"

/** The phones the TV has asked about once and been told yes to, by name. */
private const val PLAY_ON_TV_ALLOWED = "allowed"

private fun allowedSenders(context: Context): Set<String> =
    context.applicationContext
        .getSharedPreferences(PLAY_ON_TV_PREFS, Context.MODE_PRIVATE)
        .getStringSet(PLAY_ON_TV_ALLOWED, emptySet())
        .orEmpty()

/** A phone the TV already answered yes for plays without being asked about again. */
fun isPlayOnTvAllowed(
    context: Context,
    sender: String,
): Boolean = sender.isNotBlank() && allowedSenders(context).contains(sender)

/** Remembers a phone, after the TV was asked about it and said yes. */
fun allowPlayOnTv(
    context: Context,
    sender: String,
) {
    if (sender.isBlank()) return
    context.applicationContext
        .getSharedPreferences(PLAY_ON_TV_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(PLAY_ON_TV_ALLOWED, allowedSenders(context) + sender)
        .apply()
}

/**
 * What the TV plays for a hand-over: the id with the little the phone sent along, so nothing has to be
 * looked up first and playback starts on the press. Everything the queue and the now playing page read
 * (title, artist, artwork, length) comes from here; YouTube is only asked for the stream itself.
 */
fun PlayOnTvRequest.toTrack(): Track =
    Track(
        album = null,
        artists = artist.takeIf { it.isNotBlank() }?.let { listOf(Artist(id = null, name = it)) },
        duration = null,
        durationSeconds = durationSeconds,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails =
            thumbnail?.let {
                // YouTube's square artwork size; nothing in the shell reads these, it draws the URL.
                listOf(Thumbnail(height = 544, url = it, width = 544))
            },
        title = title,
        videoId = videoId,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )
