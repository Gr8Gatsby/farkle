package com.feltandbone.farkle.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.WinCard
import com.feltandbone.farkle.ui.components.*

/** Android share destinations vary; keep gallery saving inside the Share action. */
@Composable
fun ShareWinSheet(game: Game, onDone: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Eyebrow("Share the win")
        PrimaryButton("Share image") { WinCard.share(context, game); onDone() }
        SecondaryButton("Save image") {
            val saved = WinCard.save(context, game)
            Toast.makeText(context, if (saved) "Saved to gallery" else "Couldn't save image", Toast.LENGTH_SHORT).show()
            onDone()
        }
    }
}
