package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.components.*
import com.feltandbone.farkle.ui.theme.*

/** The result stays visible; only an unusually long standings list needs to scroll. */
@Composable
internal fun WinHero(game: Game, compact: Boolean, modifier: Modifier = Modifier) {
    val winner = game.winner
    Column(modifier.testTag("win-result"), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
        Box(Modifier.size(if (compact) 64.dp else 112.dp).clip(CircleShape).background(Gold.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.EmojiEvents, null, Modifier.size(if (compact) 26.dp else 36.dp), tint = Gold)
                winner?.let { Avatar(it, size = if (compact) 36.dp else 52.dp, highlighted = true) }
            }
        }
        Text(game.name.uppercase(), color = Walnut, fontFamily = JetBrainsMono, fontSize = if (compact) 12.sp else 16.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        Text("${firstName(winner?.name ?: "")} wins.", color = Walnut, fontFamily = InstrumentSerif,
            fontStyle = FontStyle.Italic, fontSize = if (compact) 36.sp else 44.sp, maxLines = 2, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
        CountingNumber(winner?.bankedScore ?: 0, if (compact) 44.sp else 56.sp, Ink,
            Modifier.fillMaxWidth().testTag("winning-score"), countFromZeroOnAppear = true, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun WinStandings(game: Game, modifier: Modifier = Modifier) {
    val tablet = LocalInterfaceLayout.current.isTablet
    Column(modifier.fillMaxWidth().testTag("win-standings").clip(RoundedCornerShape(16.dp)).background(PaperSurface)
        .verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp)) {
        game.orderedPlayers.sortedByDescending { it.bankedScore }.forEachIndexed { index, player ->
            Row(Modifier.fillMaxWidth().heightIn(min = if (tablet) 64.dp else 52.dp)
                .clearAndSetSemantics { contentDescription = "Place ${index + 1}, ${player.name}, ${player.bankedScore} points" },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${index + 1}", Modifier.width(24.dp), color = if (index == 0) Gold else Ink3,
                    fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = if (tablet) 20.sp else 16.sp)
                Avatar(player, size = if (tablet) 36.dp else 28.dp)
                Text(player.name, Modifier.weight(1f), fontFamily = PlexSans, color = Ink,
                    fontSize = if (tablet) 20.sp else 16.sp, fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                FittingScoreText(player.bankedScore.grouped(), if (tablet) 22.sp else 18.sp, Ink, Modifier.width(if (tablet) 105.dp else 85.dp),
                    textAlign = TextAlign.End)
            }
        }
    }
}
