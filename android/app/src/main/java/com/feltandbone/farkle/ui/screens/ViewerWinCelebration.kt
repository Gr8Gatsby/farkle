package com.feltandbone.farkle.ui.screens

import com.feltandbone.farkle.ui.theme.uiSp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.Avatar
import com.feltandbone.farkle.ui.components.firstName
import com.feltandbone.farkle.ui.components.grouped
import com.feltandbone.farkle.ui.theme.Gold
import com.feltandbone.farkle.ui.theme.Gold2
import com.feltandbone.farkle.ui.theme.InstrumentSerif
import com.feltandbone.farkle.ui.theme.JetBrainsMono
import com.feltandbone.farkle.ui.theme.Paper
import com.feltandbone.farkle.ui.theme.PlexSans
import com.feltandbone.farkle.ui.theme.Walnut

@Composable
internal fun WinCelebration(game: Game, onClose: () -> Unit) {
    val winner = game.winner
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(40.dp))
        Text("FARKLE", color = Gold, fontFamily = PlexSans, fontWeight = FontWeight.Bold, fontSize = 14.uiSp, letterSpacing = 4.sp)
        Spacer(Modifier.height(24.dp))
        if (winner != null) {
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(200.dp).clip(RoundedCornerShape(50)).background(Gold.copy(alpha = 0.18f)))
                Avatar(winner, size = 140.dp, highlighted = true)
                Box(
                    Modifier.align(Alignment.BottomEnd).clip(RoundedCornerShape(50)).background(Gold).padding(10.dp),
                ) { Icon(Icons.Filled.EmojiEvents, null, tint = Walnut, modifier = Modifier.size(22.dp)) }
            }
            Spacer(Modifier.height(16.dp))
            Text("${firstName(winner.name)} wins.", color = Paper, fontFamily = InstrumentSerif, fontStyle = FontStyle.Italic, fontSize = 48.uiSp, textAlign = TextAlign.Center)
            Text(winner.bankedScore.grouped(), color = Gold2, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 32.uiSp)
        }
        Spacer(Modifier.weight(1f))
        Text(
            "Done",
            color = Paper, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.10f)).clickable(onClick = onClose).padding(vertical = 14.dp),
        )
    }
}
