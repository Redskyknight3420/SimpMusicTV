package com.maxrave.simpmusic.expect.ui

import kotlinx.serialization.Serializable

/**
 * "Play on TV" between two SimpMusic apps on the same Wi-Fi (#2901).
 *
 * The phone knocks on [PLAY_ON_TV_DISCOVERY_PORT] with a UDP broadcast; every TV that is open
 * answers with its own name, from the address the phone then connects to on [PLAY_ON_TV_PORT] and
 * hands the song over. It is the phone's own cast button — SimpMusic on the TV, and nothing else
 * (YouTube Music cannot be pointed at an app of ours).
 *
 * Plain text on the home network, so the TV asks before it plays anything: it remembers the name a
 * phone sent, and only a phone it has already allowed plays without asking again. The song travels as
 * an id with the little the TV needs to draw it — no sign-in, no account, nothing that is not already
 * on the TV's own copy of the queue.
 */

/** The port both sides knock on, and where a TV answers from. */
internal const val PLAY_ON_TV_DISCOVERY_PORT = 48519

/** The port a TV listens on for the hand-over itself. */
internal const val PLAY_ON_TV_PORT = 48520

/** What the phone has in its player, handed to a TV that plays it instead. */
@Serializable
data class PlayOnTvRequest(
    val videoId: String,
    val title: String,
    val artist: String = "",
    val thumbnail: String? = null,
    val durationSeconds: Int? = null,
    val positionMs: Long = 0,
    /** A music video: the TV opens its video page rather than the artwork one. */
    val isVideo: Boolean = false,
    /** The phone's own name ("Pixel 7"), which the TV shows and remembers. */
    val from: String = "",
)

/** A TV that answered on the network. */
data class PlayOnTvDevice(
    val name: String,
    val address: String,
)

/** The TVs answering on this Wi-Fi; empty when none does. */
expect suspend fun findPlayOnTvDevices(timeoutMs: Long = 1200): List<PlayOnTvDevice>

/** Hands [request] to [device]; true when the TV said it would play it. */
expect suspend fun sendToPlayOnTv(
    device: PlayOnTvDevice,
    request: PlayOnTvRequest,
): Boolean

/**
 * Listens for phones handing over playback, until the returned function is called. [onRequest] is
 * called off the main thread, with a request the TV has not allowed yet as well: allowing it is the
 * caller's to ask.
 */
expect fun startPlayOnTvReceiver(onRequest: (PlayOnTvRequest) -> Unit): () -> Unit
