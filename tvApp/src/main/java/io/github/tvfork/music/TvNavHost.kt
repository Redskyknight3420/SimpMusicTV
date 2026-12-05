package io.github.tvfork.music

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import com.maxrave.simpmusic.ui.navigation.graph.homeScreenGraph
import com.maxrave.simpmusic.ui.navigation.graph.libraryScreenGraph
import com.maxrave.simpmusic.ui.navigation.graph.listScreenGraph
import com.maxrave.simpmusic.ui.navigation.graph.loginScreenGraph

/**
 * Hosts the phone's own screens over the TV shell: Settings, album, artist, podcast, playlist, login
 * and the rest. The routes and screens are the phone's, so each keeps its phone layout.
 *
 * Composed only while a phone page is open; the TV shell shows otherwise. [startDestination] is the
 * page the TV opens first. The TV has no bottom bar, so the phone's bar callbacks are no-ops.
 */
@Composable
fun TvPhoneScreens(
    navController: NavController,
    startDestination: Any,
    modifier: Modifier = Modifier,
) {
    val innerPadding = PaddingValues()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize(),
    ) {
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = {},
            showBottomBar = {},
        )
    }
}
