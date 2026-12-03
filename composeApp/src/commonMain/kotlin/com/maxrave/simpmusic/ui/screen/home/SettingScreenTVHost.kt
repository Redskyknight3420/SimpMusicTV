package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.maxrave.simpmusic.ui.navigation.graph.loginScreenGraph

// The route this host's start screen is registered under. A plain string, not a destination class:
// the settings screen is not a destination of the app's own graph, only the root of this one.
private const val SETTINGS_ROUTE = "settings"

/**
 * The app's own settings screen, hosted whole — rows, sheets and all — for a shell that has no
 * navigation graph of its own, which is what the TV is.
 *
 * A graph of its own rather than the app's: [SettingScreen] navigates to the login screens, and a
 * controller with no graph at all throws the moment one of those rows is pressed. The login graph is
 * the only other thing it can reach, so that is the one this host adds under it.
 */
@Composable
fun SettingScreenTVHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = SETTINGS_ROUTE,
        modifier = modifier,
    ) {
        composable(SETTINGS_ROUTE) {
            SettingScreen(
                // No bars to keep clear of: the TV shell draws its own top bar above this screen,
                // and it pads for it there.
                innerPadding = PaddingValues(0.dp),
                navController = navController,
            )
        }
        loginScreenGraph(
            innerPadding = PaddingValues(0.dp),
            navController = navController,
            hideBottomBar = {},
            showBottomBar = {},
        )
    }
}
