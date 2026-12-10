package com.maxrave.simpmusic.expect.ui

// Desktop is never a TV and never hands playback over to one: the button is not offered there, so
// nothing on this platform listens or looks.

actual suspend fun findPlayOnTvDevices(timeoutMs: Long): List<PlayOnTvDevice> = emptyList()

actual suspend fun sendToPlayOnTv(
    device: PlayOnTvDevice,
    request: PlayOnTvRequest,
): Boolean = false

actual fun startPlayOnTvReceiver(onRequest: (PlayOnTvRequest) -> Unit): () -> Unit = {}
