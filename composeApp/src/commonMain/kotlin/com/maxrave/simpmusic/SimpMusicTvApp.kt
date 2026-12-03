package com.maxrave.simpmusic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.viewModel.SharedViewModel

/**
 * The full SimpMusic UI on a television.
 *
 * This deliberately adds no screens of its own: every feature the phone has is the same Compose tree.
 * What changes is the viewport. The UI is drawn up 15% so text reads from a sofa, and inset by 5% of a
 * 1080p panel on each side so overscanning televisions do not cut off the rail and the player.
 */
@Composable
fun SimpMusicTvApp(viewModel: SharedViewModel) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides
            androidx.compose.ui.unit.Density(
                density = density.density * 1.15f,
                fontScale = density.fontScale,
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(horizontal = 48.dp, vertical = 27.dp),
        ) {
            App(viewModel = viewModel, isTelevision = true)
        }
    }
}
