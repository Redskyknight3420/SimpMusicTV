package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.ui.component.rememberHolderPainter

/** How far the sleeve is softened. Small enough and the artwork still reads as a picture. */
private val GLASS_BACKDROP_BLUR = 64.dp

/**
 * Oversized so the blurred edges are pushed past the page: `Modifier.blur` samples what is inside the
 * node, so an image exactly the page's size smears its own border inward and leaves a bright rim around
 * a dark page.
 */
private const val GLASS_BACKDROP_OVERSCALE = 1.2f

/**
 * The sleeve as the page's backdrop: full bleed, blurred, and dark enough that white text and the
 * palette tint above it stay legible. Painted UNDER the page, never over it — this is the "liquid
 * glass" layer the Now Playing page shows the artwork through, not a second cover beside the artwork
 * in the middle of the page.
 *
 * Cropped rather than fitted, because a backdrop is a colour field and not the sleeve: a fitted square
 * would leave bars of plain black down the sides of a tall phone.
 */
@Composable
internal fun NowPlayingGlassBackdrop(url: String?) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                // The page below is a light-on-black surface: the black base is what keeps a bright
                // sleeve from turning it into a light page with unreadable white text.
                .background(Color.Black),
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        // Its own key: the artwork in the middle of the page is the same file at
                        // its own size, and a shared key would make the two fight over one entry.
                        .diskCacheKey("$url" + "GLASS")
                        .crossfade(400)
                        .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = GLASS_BACKDROP_OVERSCALE
                            scaleY = GLASS_BACKDROP_OVERSCALE
                        }.blur(GLASS_BACKDROP_BLUR),
            )
        }
    }
}
