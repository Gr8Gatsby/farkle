package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.automirrored.outlined.ViewSidebar
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.ui.theme.*

@Composable
fun TopBar(centerLabel: String, roomCode: String?, viewerCount: Int, undoEnabled: Boolean, dark: Boolean,
           centerColor: Color = if (dark) WalnutInk else Ink3, onBack: () -> Unit, onUndo: () -> Unit, onViewers: (() -> Unit)? = null, canRedo: Boolean = false, onRedo: () -> Unit = {}, referenceVisible: Boolean = true, onToggleReference: (() -> Unit)? = null) {
    val foreground = if (dark) Paper else Ink
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Leave game", tint = foreground) }
        Column(Modifier.weight(1f)) {
            Text(centerLabel.substringBefore('\n'), color = foreground, fontFamily = InstrumentSerif, fontSize = if (LocalInterfaceLayout.current.spacious) 34.sp else 24.uiSp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (centerLabel.contains('\n')) com.feltandbone.farkle.ui.components.FittingScoreText(centerLabel.substringAfter('\n'), 10.uiSp, centerColor, fontWeight = androidx.compose.ui.text.font.FontWeight.Normal)
        }
        if (onToggleReference != null) {
            TextButton(onClick = onToggleReference, modifier = Modifier.semantics { contentDescription = "Toggle Scoring Dice"; stateDescription = if (referenceVisible) "Open" else "Closed" }) {
                Icon(Icons.AutoMirrored.Outlined.ViewSidebar, null, Modifier.size(24.dp), tint = foreground)
                Spacer(Modifier.width(8.dp)); Text("Scoring Dice", color = foreground, fontSize = 20.sp)
            }
        }
        if (onViewers != null) {
            IconButton(onClick = onViewers) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Visibility, "Invite viewers", tint = foreground, modifier = Modifier.size(if (LocalInterfaceLayout.current.isTablet) 26.dp else 20.dp))
                    if (viewerCount > 0) Text("$viewerCount", color = foreground, fontSize = 11.uiSp)
                }
            }
        }
        if (canRedo) IconButton(onClick = onRedo) { Icon(Icons.AutoMirrored.Filled.Redo, "Redo last undo", tint = foreground) }
        IconButton(onClick = onUndo, enabled = undoEnabled) { Icon(Icons.AutoMirrored.Filled.Undo, "Undo last turn", tint = foreground.copy(alpha = if (undoEnabled) 1f else 0.4f)) }
    }
}
