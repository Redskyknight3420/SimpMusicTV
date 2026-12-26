package io.github.tvfork.music

import android.hardware.display.DisplayManager
import android.media.MediaMetadataRetriever
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.extension.findActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.compose.koinInject
import kotlin.math.abs

private const val TAG = "FrameRate"

/** How long the video's own frame rate is waited for before the screen is left as it is. */
private const val READ_TIMEOUT_MS = 4_000L

/**
 * Frame-rate matching for a music video, on the TVs that offer it.
 *
 * A video made for 24, 25 or 30 Hz judders when the screen stays at 60. Android 11 and later has
 * `Surface.setFrameRate` for this, and the player asks for it already — but a TV only acts on that
 * when its own "match content frame rate" setting is on, which a Shield does not even offer. What
 * does work is the display mode itself: almost every TV lists 23.976, 24, 25, 30, 50, 59.94 and 60
 * Hz modes, and an app that names the one it wants gets switched to it (the way SmartTube and Plex
 * do it). So this asks for the mode the video was made for, and puts the screen back the way it was
 * when the video leaves.
 *
 * The rate is the video file's own: the stream is a plain MP4, whose frame rate the player never
 * learns from the format (media3 estimates it from the frames instead, and that estimate isn't
 * readable from outside), so it is read off the MP4's own header, once, for the one playing.
 * A TV whose modes hold no rate near the video's is left exactly as it was.
 */
@Composable
fun MatchFrameRateEffect(
    enabled: Boolean,
    videoId: String?,
) {
    val context = LocalContext.current
    val streamRepository: StreamRepository = koinInject()
    LaunchedEffect(enabled, videoId) {
        if (!enabled || videoId.isNullOrBlank()) return@LaunchedEffect
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        // The URL the player itself is streaming: the same format row the app's data source reads.
        val url =
            runCatching { streamRepository.getNewFormat(videoId).firstOrNull()?.videoUrl }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: return@LaunchedEffect
        val rate =
            withTimeoutOrNull(READ_TIMEOUT_MS) {
                withContext(Dispatchers.IO) { readFrameRate(url) }
            } ?: return@LaunchedEffect
        val display =
            context
                .getSystemService(DisplayManager::class.java)
                ?.getDisplay(Display.DEFAULT_DISPLAY)
                ?: return@LaunchedEffect
        val mode = matchingMode(display, rate) ?: return@LaunchedEffect
        runCatching {
            window.attributes = window.attributes.apply { preferredDisplayModeId = mode.modeId }
        }.onFailure {
            Logger.e(TAG, "display mode ${mode.modeId} not taken: ${it.message}")
            return@LaunchedEffect
        }
        Logger.w(
            TAG,
            "$videoId is ${"%.3f".format(rate)} fps: screen on mode ${mode.modeId} (${"%.3f".format(mode.refreshRate)} Hz)",
        )
        try {
            // Until the video leaves, or the switch of the mode above is revoked by another video.
            awaitCancellation()
        } finally {
            // 0 is "no preference": the screen goes back to the mode the TV prefers for itself. Not
            // the mode that was on before, which is not known after an activity recreated by the switch.
            runCatching {
                window.attributes = window.attributes.apply { preferredDisplayModeId = 0 }
            }
        }
    }
}

/** The file's frame rate, from its MP4 header; null when it cannot be read or is not a sane rate. */
private fun readFrameRate(url: String): Float? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(url, mapOf("User-Agent" to "Mozilla/5.0 (Linux; Android TV)"))
        retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
            ?.toFloatOrNull()
            ?.takeIf { it in 1f..240f }
    } catch (e: Exception) {
        Logger.w(TAG, "frame rate not read: ${e.message}")
        null
    } finally {
        runCatching { retriever.release() }
    }
}

/**
 * The display mode for a video of [rate] frames per second, or null when the screen already shows
 * one that suits it (or none does). The resolution the screen is on now is kept: matching the frame
 * rate must not drop a 4K picture to 1080p. A mode at twice the rate is taken when there is no
 * direct one — 30 frames shown on a 60 Hz screen are each drawn twice, with no judder.
 */
private fun matchingMode(
    display: Display,
    rate: Float,
): Display.Mode? {
    val current = display.mode
    val sameSize =
        display.supportedModes.filter {
            it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight
        }
    val candidates = sameSize.ifEmpty { display.supportedModes.toList() }
    val direct = candidates.minByOrNull { abs(it.refreshRate - rate) }
    val chosen =
        when {
            direct != null && isNear(direct.refreshRate, rate) -> direct
            else -> candidates.minByOrNull { abs(it.refreshRate - rate * 2) }?.takeIf { isNear(it.refreshRate, rate * 2) }
        }
    if (chosen == null) {
        Logger.w(
            TAG,
            "no screen mode for ${"%.3f".format(rate)} fps (screen offers ${
                display.supportedModes.joinToString { "%.3f".format(it.refreshRate) }
            })",
        )
        return null
    }
    return chosen.takeIf { it.modeId != current.modeId }
}

/** Within 2% of the asked rate: 23.976 and 24 are the same picture, as are 29.97 and 30. */
private fun isNear(
    refreshRate: Float,
    rate: Float,
): Boolean {
    val tolerance = (rate * 0.02f).coerceAtLeast(0.05f)
    return abs(refreshRate - rate) <= tolerance
}
