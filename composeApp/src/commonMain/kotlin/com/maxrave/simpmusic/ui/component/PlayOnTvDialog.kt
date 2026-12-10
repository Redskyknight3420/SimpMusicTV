package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.PlayOnTvDevice
import com.maxrave.simpmusic.expect.ui.PlayOnTvRequest
import com.maxrave.simpmusic.expect.ui.findPlayOnTvDevices
import com.maxrave.simpmusic.expect.ui.sendToPlayOnTv
import com.maxrave.simpmusic.ui.icon.Cast
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.play_on_tv
import simpmusic.composeapp.generated.resources.play_on_tv_failed
import simpmusic.composeapp.generated.resources.play_on_tv_looking
import simpmusic.composeapp.generated.resources.play_on_tv_none
import simpmusic.composeapp.generated.resources.play_on_tv_search_again

/**
 * The phone's half of "Play on TV" (#2901): the SimpMusic TVs answering on this Wi-Fi, and the song
 * the phone is playing handed to the one that is picked. The TV asks once whether to allow the phone;
 * [onSent] is called once it has answered that it will play, so the phone can stop its own playback.
 */
@Composable
fun PlayOnTvDialog(
    request: PlayOnTvRequest,
    onDismiss: () -> Unit,
    onSent: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    // null while the search runs, so the dialog can tell "not looked yet" from "nothing found".
    var devices by remember { mutableStateOf<List<PlayOnTvDevice>?>(null) }
    var sending by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    // Bumped by "Look again": a count is what re-runs the search below.
    var search by remember { mutableIntStateOf(0) }

    LaunchedEffect(search) {
        devices = null
        devices = findPlayOnTvDevices()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.play_on_tv), style = typo().titleSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val list = devices
                when {
                    list == null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text(text = stringResource(Res.string.play_on_tv_looking), style = typo().bodySmall)
                        }
                    }

                    list.isEmpty() -> {
                        Text(text = stringResource(Res.string.play_on_tv_none), style = typo().bodySmall)
                    }

                    else -> {
                        list.forEach { device ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = sending == null) {
                                            sending = device.address
                                            failed = false
                                            coroutineScope.launch {
                                                val sent = sendToPlayOnTv(device, request)
                                                sending = null
                                                if (sent) {
                                                    onSent()
                                                    onDismiss()
                                                } else {
                                                    failed = true
                                                }
                                            }
                                        }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(imageVector = SimpIcons.Cast, contentDescription = null, tint = LocalContentColor.current)
                                Text(
                                    text = device.name,
                                    style = typo().bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                if (sending == device.address) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                    }
                }
                if (failed) {
                    Text(
                        text = stringResource(Res.string.play_on_tv_failed),
                        style = typo().bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { search++ }) {
                Text(text = stringResource(Res.string.play_on_tv_search_again), color = LocalContentColor.current)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel), color = LocalContentColor.current)
            }
        },
    )
}
