package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.maxrave.simpmusic.ui.icon.PlayCircle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.now_playing
import kotlin.reflect.KClass

private val TvRailWidth = 240.dp
private val TvRailItemHeight = 60.dp
private val TvRailShape = RoundedCornerShape(12.dp)

/**
 * The Android TV navigation rail: the phone bar's destinations, written for a remote rather than a
 * thumb. It stays on the left at a readable distance, marks the focused row with a rim, and opens Now
 * Playing beside the content instead of over it. The rest of the UI is the same Compose tree the phone
 * and tablet use, so every screen and every setting is present.
 */
@Composable
fun TvNavigationRail(
    navController: NavController,
    showAnalyticsTab: Boolean = false,
    showMixForYouTab: Boolean = false,
    isNowPlayingOpen: Boolean = false,
    onOpenNowPlaying: () -> Unit = {},
    modifier: Modifier = Modifier,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    // See the note in AppBottomNavigationBar: `ordinal` identifies a tab, not its position.
    val screens =
        listOfNotNull(
            BottomNavScreen.Home,
            BottomNavScreen.MixForYou.takeIf { showMixForYouTab },
            BottomNavScreen.Analytics.takeIf { showAnalyticsTab },
            BottomNavScreen.Library,
            BottomNavScreen.Search,
        )

    // A remote must land on something: the first row takes focus once it is attached.
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(200)
        runCatching { initialFocus.requestFocus() }
    }

    Column(
        modifier =
            modifier
                .width(TvRailWidth)
                .fillMaxHeight()
                // A short panel (or a long translated label) must still leave every tab reachable.
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 16.dp),
        )
        screens.forEachIndexed { index, screen ->
            val selected =
                currentBackStackEntry?.destination?.hierarchy?.any {
                    it.hasRoute(screen.destination::class)
                } == true
            TvRailRow(
                label = stringResource(screen.title),
                selected = selected,
                focusRequester = if (index == 0) initialFocus else null,
                onClick = {
                    if (selected) {
                        reloadDestinationIfNeeded(screen.destination::class)
                    } else {
                        navController.navigate(screen.destination) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            ) {
                Box(Modifier.graphicsLayer { scaleX = 1.15f; scaleY = 1.15f }) { screen.icon() }
            }
        }
        HorizontalDivider(
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        )
        TvRailRow(
            label = stringResource(Res.string.now_playing),
            selected = isNowPlayingOpen,
            onClick = onOpenNowPlaying,
        ) {
            Box(Modifier.graphicsLayer { scaleX = 1.15f; scaleY = 1.15f }) {
                androidx.compose.material3.Icon(
                    SimpIcons.PlayCircle,
                    contentDescription = null,
                )
            }
        }
    }
}

@Composable
private fun TvRailRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    icon: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.04f else 1f, label = "tvRailScale")
    val color =
        when {
            selected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurface
        }
    val background =
        when {
            selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            focused -> MaterialTheme.colorScheme.surfaceContainerHighest
            else -> Color.Transparent
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(TvRailItemHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(TvRailShape)
                .background(background)
                .then(
                    if (selected || focused) {
                        Modifier.border(
                            2.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = if (focused) 1f else 0.65f),
                            TvRailShape,
                        )
                    } else {
                        Modifier
                    },
                ).then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
        }
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
