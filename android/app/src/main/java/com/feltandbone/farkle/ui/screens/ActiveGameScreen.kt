package com.feltandbone.farkle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.feltandbone.farkle.ui.theme.LocalInterfaceLayout
import com.feltandbone.farkle.model.ActionLogEntry
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.model.Game
import com.feltandbone.farkle.ui.AppViewModel
import com.feltandbone.farkle.ui.components.grouped
import com.feltandbone.farkle.ui.layout.ScorebookLayout
import com.feltandbone.farkle.ui.layout.LocalWindowFolds
import com.feltandbone.farkle.ui.layout.rememberWindowFolds
import com.feltandbone.farkle.ui.theme.Paper

@Composable
fun ActiveGameScreen(vm: AppViewModel) {
    val game = vm.activeGame ?: return
    androidx.compose.runtime.LaunchedEffect(game.id) { vm.startHostingIfNeeded() }
    var referenceVisible by rememberSaveable(game.id) { mutableStateOf(true) }
    // One subscription survives the switch to the final round, keeping its first
    // frame on the correct side of the hinge too.
    val folds = rememberWindowFolds()
    CompositionLocalProvider(LocalWindowFolds provides folds) {
        when {
            game.endedAt != null -> GameOverScreen(vm)
            game.isInFinalRound -> FinalRoundScreen(vm, referenceVisible) { referenceVisible = !referenceVisible }
            else -> NormalActiveGame(vm, game, referenceVisible) { referenceVisible = !referenceVisible }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalActiveGame(vm: AppViewModel, game: Game, referenceVisible: Boolean, onToggleReference: () -> Unit) {
    val layout = LocalInterfaceLayout.current
    var editedAction by remember { mutableStateOf<ActionLogEntry?>(null) }
    var sheet by remember { mutableStateOf<ActiveSheet?>(null) }
    var confirmLeave by remember { mutableStateOf(false) }

    val active = game.activePlayer
    val pending = game.pendingTurnScore

    ScorebookLayout(board = { separated ->
        Column(Modifier.fillMaxSize().background(Paper)) {
        TopBar(
            centerLabel = "${active?.name ?: "Farkle"}\n" + if (layout.isTablet && !separated) "ROUND ${game.currentRound} · TARGET ${game.targetScore.grouped()}" else "R${game.currentRound} · ${game.targetScore.grouped()}",
            roomCode = vm.roomCode,
            viewerCount = vm.viewerCount,
            undoEnabled = game.actions.isNotEmpty(),
            dark = false,
            onBack = { confirmLeave = true },
            onUndo = { vm.undoLast() },
            canRedo = vm.canRedo, onRedo = { vm.redoLast() },
            onViewers = { vm.startHostingIfNeeded(); sheet = ActiveSheet.Viewers },
            referenceVisible = referenceVisible, onToggleReference = if (layout.wide && !separated) onToggleReference else null,
        )

        if (layout.spacious && !separated) {
            TabletGameWorkspace(game, referenceVisible, onToggleReference,
                onEditPlayers = { sheet = ActiveSheet.EditPlayers },
                onEditAction = { editedAction = it; sheet = ActiveSheet.EditAction },
                onAdd = { points, hot -> vm.addToPending(points); if (hot) vm.markPendingHotDice() },
                onGuide = { sheet = ActiveSheet.Helper }, modifier = Modifier.weight(1f))
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp).padding(top = 8.dp)) {
                StandingsLadder(game, onEdit = { sheet = ActiveSheet.EditPlayers })
                Spacer(Modifier.height(12.dp))
                RecentActionsLog(game, onEdit = { editedAction = it; sheet = ActiveSheet.EditAction }, spacious = separated)
            }
        }

        }
    }, tray = { separated ->
        PendingTurnCard(
            game = game,
            onQuickAdd = { vm.addToPending(it) },
            onClear = { vm.clearPending() },
            onFarkle = { sheet = ActiveSheet.Farkle },
            onGuide = { sheet = ActiveSheet.Helper },
            onBank = { if ((active?.bankedScore ?: 0) + pending >= game.targetScore) sheet = ActiveSheet.BankConfirm else vm.bank() },
            separatePane = separated,
        )
    })

    // --- Sheets ---
    when (sheet) {
        ActiveSheet.EditAction -> editedAction?.let { action ->
            Sheet(onDismiss = { sheet = null }) {
                EditActionSheet(game, action,
                    onSave = { vm.setActionAmount(action.id, it); sheet = null },
                    onUndo = { vm.undo(action.id); sheet = null }, onCancel = { sheet = null })
            }
        }
        ActiveSheet.Viewers -> Sheet(onDismiss = { sheet = null }) {
            InviteViewersSheet(vm.roomCode ?: "", vm.viewerCount, onDone = { sheet = null }, onStop = { vm.stopHosting(); sheet = null })
        }
        ActiveSheet.Helper -> Sheet(onDismiss = { sheet = null }) {
            ScoreHelperSheet(rules = game.rules) { total, hot ->
                vm.addToPending(total)
                if (hot) vm.markPendingHotDice()
                sheet = null
            }
        }
        ActiveSheet.BankConfirm -> Sheet(onDismiss = { sheet = null }) {
            BankConfirmSheet(game, onCancel = { sheet = null }) {
                vm.bank(); sheet = null
            }
        }
        ActiveSheet.Farkle -> Sheet(onDismiss = { sheet = null }) {
            FarkleConfirmSheet(game, onCancel = { sheet = null }) { vm.bust(); sheet = null }
        }
        ActiveSheet.EditPlayers -> Sheet(onDismiss = { sheet = null }) {
            EditPlayersSheet(
                game = game,
                onRename = { id, name -> vm.renamePlayer(id, name) },
                onAdd = { vm.addPlayer(it) },
                onReorder = { vm.reorderPlayers(it) },
                onClose = { sheet = null },
            )
        }
        null -> Unit
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Leave this game?") },
            text = { Text("Your game is saved — you can resume it from Home.") },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false; vm.leaveGame() }) { Text("Leave") }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text("Keep playing") } },
        )
    }
}

enum class ActiveSheet { Helper, BankConfirm, Farkle, EditPlayers, EditAction, Viewers }

// MARK: - Shared chrome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Paper, sheetMaxWidth = if (LocalInterfaceLayout.current.isTablet) 840.dp else 640.dp) {
        Column(Modifier.imePadding()) { content() }
    }
}

fun ordinal(n: Int): String {
    val suffix = if ((n / 10) % 10 == 1) "th" else when (n % 10) {
        1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th"
    }
    return "$n$suffix"
}
