package com.maxrave.simpmusic.ui.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.choose_a_profile
import simpmusic.composeapp.generated.resources.continue_as_guest
import simpmusic.composeapp.generated.resources.log_in_to_YouTube
import simpmusic.composeapp.generated.resources.signed_in
import simpmusic.composeapp.generated.resources.who_is_listening

/**
 * DataStore key holding the account last used. The same key Home's header reads and Settings writes,
 * so a profile picked here and a profile picked in Settings are one value, not two.
 */
const val WELCOME_ACCOUNT_NAME_KEY = "AccountName"

/** DataStore key holding that account's avatar: the picture a profile is drawn with. */
const val WELCOME_ACCOUNT_THUMB_KEY = "AccountThumbUrl"

/**
 * DataStore key saying this page has already been answered. Written the moment a choice is made, so the
 * page greets once and never again — it is a greeting, not a screen to navigate back to.
 */
const val WELCOME_SEEN_KEY = "welcome_seen_v1"

/**
 * "Who's listening?": the page the app opens on, the way a TV app asks who is watching before it
 * shows anything. It offers the account that was listening last, the way to log in or add another one,
 * and a way to carry on as a guest — so a fresh install has a way IN rather than a Home that only
 * says "Guest" in a corner.
 *
 * Drawn as an overlay of the whole app rather than as a navigation destination: nothing may be opened
 * behind it, and it is dismissed in place — the same way the Now Playing sheet is.
 *
 * [onContinueAsGuest] and [onLogIn] are what the caller does AFTER the page is answered; both are
 * told only once the choice has been stored, and the page closes itself either way.
 */
@Composable
fun WelcomeScreen(
    onContinueAsGuest: () -> Unit,
    onLogIn: () -> Unit,
    dataStoreManager: DataStoreManager = koinInject(),
) {
    val coroutineScope = rememberCoroutineScope()
    // Blank for a fresh install, and blank again after a sign-out (Settings writes ""): that is
    // exactly the guest case, so no separate flag is needed to tell the two apart.
    val storedName by dataStoreManager
        .getString(WELCOME_ACCOUNT_NAME_KEY)
        .collectAsStateWithLifecycle(initialValue = "")
    val accountName: String = storedName ?: ""

    val answer: (next: () -> Unit) -> Unit = { next ->
        // Stored before the caller is told, so a process that dies on the way out greets again next
        // launch rather than dropping the user into a Home they never chose.
        coroutineScope.launch { dataStoreManager.putString(WELCOME_SEEN_KEY, TRUE) }
        next()
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                // The page is a wall, not a sheet: every tap lands here and goes no further, so a
                // tap that misses a button cannot press whatever the app opened behind it.
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(Res.string.who_is_listening),
                style = typo().headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.choose_a_profile),
                style = typo().bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            if (accountName.isNotBlank()) {
                // The profile itself IS the way to carry on: tapping a profile is how a TV app says
                // "this is me", and a separate Continue button beside it would be the same choice twice.
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                            ) { answer(onContinueAsGuest) }
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = SimpIcons.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = accountName,
                            style = typo().titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(Res.string.signed_in),
                            style = typo().bodySmall,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Logging in is offered whether or not an account is stored: it is the same screen
            // either way, and it is the one place from which a second account can be added.
            Button(
                onClick = { answer(onLogIn) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.log_in_to_YouTube))
            }
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = { answer(onContinueAsGuest) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(Res.string.continue_as_guest),
                    color = Color.White.copy(alpha = 0.8f),
                )
            }
        }
    }
}
