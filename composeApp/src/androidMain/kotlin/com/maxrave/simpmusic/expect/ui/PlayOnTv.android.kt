package com.maxrave.simpmusic.expect.ui

import android.os.Build
import com.maxrave.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketAddress

private const val TAG = "PlayOnTv"

// The two knocks of the channel, and the TV's one-word answer to a hand-over. Everything else on the
// wire is a PlayOnTvRequest, as JSON on one line.
private const val DISCOVER = "SIMPMUSIC-TV/1 DISCOVER"
private const val HERE = "SIMPMUSIC-TV/1 HERE "
private const val OK = "OK"

private const val ASK_EVERY_MS = 250L
private const val CONNECT_TIMEOUT_MS = 4000
private const val READ_TIMEOUT_MS = 4000

private val playOnTvJson = Json { ignoreUnknownKeys = true }

private fun deviceName(): String = Build.MODEL?.takeIf { it.isNotBlank() } ?: "SimpMusic"

/**
 * Where the knock goes. The limited broadcast is the one every Android sends, but some routers and
 * some Wi-Fi drivers drop it, so each interface's own /24 next door goes with it: a phone and a TV
 * on a home network are always in the same one, and that address is what reaches the TV there.
 */
private fun broadcastTargets(): List<InetAddress> {
    val targets = linkedMapOf<String, InetAddress>()
    runCatching { InetAddress.getByName("255.255.255.255") }.getOrNull()?.let { targets[it.hostAddress] = it }
    runCatching { NetworkInterface.getNetworkInterfaces().toList() }
        .getOrDefault(emptyList())
        .filter { nic -> runCatching { nic.isUp && !nic.isLoopback }.getOrDefault(false) }
        .forEach { nic ->
            runCatching { nic.inetAddresses.toList() }
                .getOrDefault(emptyList())
                .filterIsInstance<Inet4Address>()
                .filter { it.isSiteLocalAddress }
                .forEach { address ->
                    val nextDoor = address.address.copyOf()
                    nextDoor[3] = 0xFF.toByte()
                    runCatching { InetAddress.getByAddress(nextDoor) }.getOrNull()?.let {
                        targets[it.hostAddress] = it
                    }
                }
        }
    return targets.values.toList()
}

actual suspend fun findPlayOnTvDevices(timeoutMs: Long): List<PlayOnTvDevice> =
    withContext(Dispatchers.IO) {
        val found = linkedMapOf<String, PlayOnTvDevice>()
        runCatching {
            val targets = broadcastTargets()
            DatagramSocket().use { socket ->
                socket.broadcast = true
                // Short: a TV that is open answers at once, and the loop has to keep asking while it
                // waits for one that woke up a moment late.
                socket.soTimeout = ASK_EVERY_MS.toInt()
                val ask = DISCOVER.toByteArray()
                val buffer = ByteArray(256)
                val deadline = System.currentTimeMillis() + timeoutMs
                var lastAsk = 0L
                while (System.currentTimeMillis() < deadline) {
                    val now = System.currentTimeMillis()
                    if (now - lastAsk >= ASK_EVERY_MS) {
                        lastAsk = now
                        targets.forEach { target ->
                            runCatching {
                                socket.send(DatagramPacket(ask, ask.size, target, PLAY_ON_TV_DISCOVERY_PORT))
                            }
                        }
                    }
                    val packet = DatagramPacket(buffer, buffer.size)
                    val answered = runCatching { socket.receive(packet); true }.getOrDefault(false)
                    if (!answered) continue
                    val text = String(packet.data, 0, packet.length).trim()
                    if (!text.startsWith(HERE)) continue
                    val address = packet.address.hostAddress ?: continue
                    found.getOrPut(address) {
                        PlayOnTvDevice(
                            name = text.removePrefix(HERE).trim().ifEmpty { "SimpMusic TV" },
                            address = address,
                        )
                    }
                }
            }
        }.onFailure { Logger.e(TAG, "find: ${it.message}") }
        found.values.toList()
    }

actual suspend fun sendToPlayOnTv(
    device: PlayOnTvDevice,
    request: PlayOnTvRequest,
): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            // The phone names itself here rather than in the caller: the TV shows it and remembers it,
            // and only the platform knows what the phone is called.
            val sent = request.copy(from = request.from.ifBlank { deviceName() })
            Socket().use { socket ->
                socket.connect(InetSocketAddress(device.address, PLAY_ON_TV_PORT), CONNECT_TIMEOUT_MS)
                socket.soTimeout = READ_TIMEOUT_MS
                socket
                    .getOutputStream()
                    .apply {
                        write((playOnTvJson.encodeToString(PlayOnTvRequest.serializer(), sent) + "\n").toByteArray())
                        flush()
                    }
                socket.getInputStream().bufferedReader().readLine() == OK
            }
        }.getOrElse {
            Logger.e(TAG, "send to ${device.name}: ${it.message}")
            false
        }
    }

actual fun startPlayOnTvReceiver(onRequest: (PlayOnTvRequest) -> Unit): () -> Unit {
    val name = deviceName()
    val discovery =
        runCatching {
            // Bound late so the port can be reused: a TV whose app was just restarted still holds it.
            DatagramSocket(null as SocketAddress?).apply {
                reuseAddress = true
                bind(InetSocketAddress(PLAY_ON_TV_DISCOVERY_PORT))
            }
        }.getOrNull()
    val server =
        runCatching {
            ServerSocket().apply {
                reuseAddress = true
                bind(InetSocketAddress(PLAY_ON_TV_PORT))
            }
        }.getOrNull()
    if (discovery == null || server == null) {
        // Two TVs in one house each hold these ports; the second one to open simply is not found.
        Logger.e(TAG, "receiver offline: discovery=$discovery server=$server")
        runCatching { discovery?.close() }
        runCatching { server?.close() }
        return {}
    }

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // "Anyone there?": answered from the socket the phone asked on, so it reads the answer on the
    // same port it sent from and knows the address to connect back to.
    scope.launch {
        val buffer = ByteArray(256)
        while (isActive) {
            val packet = DatagramPacket(buffer, buffer.size)
            val received =
                runCatching { discovery.receive(packet); true }.getOrElse {
                    if (!isActive) return@launch
                    false
                }
            if (!received) continue
            val text = String(packet.data, 0, packet.length).trim()
            if (!text.startsWith(DISCOVER)) continue
            val answer = (HERE + name).toByteArray()
            runCatching { discovery.send(DatagramPacket(answer, answer.size, packet.address, packet.port)) }
        }
    }

    scope.launch {
        while (isActive) {
            val client =
                runCatching { server.accept() }.getOrElse {
                    if (!isActive) return@launch
                    null
                } ?: continue
            launch {
                client.use {
                    runCatching {
                        it.soTimeout = READ_TIMEOUT_MS
                        val line = it.getInputStream().bufferedReader().readLine() ?: return@runCatching
                        val request = playOnTvJson.decodeFromString(PlayOnTvRequest.serializer(), line)
                        Logger.d(TAG, "hand over ${request.videoId} from ${request.from}")
                        onRequest(request)
                        it.getOutputStream().apply {
                            write(OK.toByteArray())
                            flush()
                        }
                    }.onFailure { error -> Logger.e(TAG, "receive: ${error.message}") }
                }
            }
        }
    }

    return {
        scope.cancel()
        runCatching { discovery.close() }
        runCatching { server.close() }
    }
}
