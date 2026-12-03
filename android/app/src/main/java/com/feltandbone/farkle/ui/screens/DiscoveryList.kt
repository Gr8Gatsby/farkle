package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.net.DiscoveredHost
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

@Composable
internal fun DiscoveryList(hosts: List<DiscoveredHost>, onClose: () -> Unit, onConnect: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DisplayTitle("Join a game", size = 30, modifier = Modifier.weight(1f))
            TextButton(onClick = onClose) { Text("Close", color = Ink2) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(code, { value ->
                code = value.mapNotNull { ch -> Character.digit(ch,10).takeIf { it >= 0 }?.toString() }.joinToString("").take(4)
                error = null
            }, label = { Text("Room code") }, singleLine = true, isError = error != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            SecondaryButton("Join", Modifier.width(if (LocalInterfaceLayout.current.isTablet) 120.dp else 96.dp), enabled = code.length == 4) {
                if (hosts.any { it.roomCode == code }) { error = null; onConnect(code) }
                else error = "Room not found yet. Keep both devices on the same Wi-Fi."
            }
        }
        error?.let { Text(it, color = Crimson, fontSize = 13.uiSp) }
        Eyebrow("Nearby games")
        if (hosts.isEmpty()) Caption("Looking for nearby games on this network…")
        hosts.forEach { host ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(PaperSurface)
                .clickable { error = null; onConnect(host.roomCode) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Casino, null, Modifier.size(26.dp), tint = Felt)
                Spacer(Modifier.width(12.dp))
                Text("Room ${host.roomCode}", color = Ink, modifier = Modifier.weight(1f), fontSize = 16.uiSp)
                Text("Join →", color = Felt, fontSize = 16.uiSp)
            }
        }
    }
}
