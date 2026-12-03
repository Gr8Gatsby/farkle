package com.feltandbone.farkle.ui.screens

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.net.DiscoveredHost
import com.feltandbone.farkle.net.FarkleClient
import com.feltandbone.farkle.net.PlayerClaim

@Composable
fun ScoreboardJoinScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }

    var hosts by remember { mutableStateOf<List<DiscoveredHost>>(emptyList()) }
    var game by remember { mutableStateOf<Game?>(null) }
    var roomCode by remember { mutableStateOf<String?>(null) }
    var connected by remember { mutableStateOf(false) }
    var myId by remember { mutableStateOf<String?>(null) }

    val client = remember {
        FarkleClient(
            context = context,
            onHostsChanged = { list -> handler.post { hosts = list } },
            onSnapshot = { g, code -> handler.post { game = g; roomCode = code } },
            onConnectionChanged = { c -> handler.post { connected = c } },
            onHostEnded = { handler.post { } },
        )
    }
    DisposableEffect(Unit) {
        client.startDiscovery()
        onDispose { client.stop() }
    }

    val g = game
    if (g == null) {
        DiscoveryList(hosts, onClose) { code -> client.connect(code) }
    } else {
        val hostQuit = !connected && g.endedAt == null
        ScoreboardView(
            game = g,
            roomCode = roomCode,
            myId = myId,
            hostQuit = hostQuit,
            onPick = { id -> myId = id; client.sendClaim(PlayerClaim(id)) },
            onClose = onClose,
        )
    }
}
