package io.github.tvfork.music

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.maxrave.simpmusic.ui.navigation.graph.AppNavigationGraph

/**
 * Hosts the phone's own navigation graph over the TV shell, so every route the phone has (Settings,
 * album, artist, podcast, playlist, login, Analytics, Wrapped, Mood, Radio builder, Listen Together,
 * Notifications, Mix for you, Search and Library) resolves to the same screen with its phone layout.
 *
 * Composed only while a phone page is open; the TV shell shows otherwise. The TV has no bottom bar,
 * so the phone's bar callbacks keep their defaults.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TvPhoneScreens(
    navController: NavHostController,
    startDestination: Any,
) {
    AppNavigationGraph(
        innerPadding = PaddingValues(),
        navController = navController,
        startDestination = startDestination,
    )
}
